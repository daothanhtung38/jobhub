package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.LoginRequest;
import com.jubhub.model.dto.request.RecruiterEmailOtpRequest;
import com.jubhub.model.entity.EmailVerification;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.RoleType;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.respository.EmailVerificationRepository;
import com.jubhub.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RecruiterEmailVerificationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Duration LIFETIME = Duration.ofMinutes(10);
    private static final Duration RESEND_DELAY = Duration.ofMinutes(1);
    private static final int MAX_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final EmailVerificationRepository verificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectProvider<JavaMailSender> mailSender;

    @Value("${jobhub.mail.from}")
    private String senderAddress;

    // Giao dịch đăng ký giữ nguyên tài khoản và OTP cùng một lần lưu.
    void issue(User user) {
        Instant now = Instant.now();
        verificationRepository.findFirstByUser_IdOrderByCreatedAtDesc(user.getId())
                .filter(last -> last.getCreatedAt().plus(RESEND_DELAY).isAfter(now))
                .ifPresent(last -> {
                    throw new DuplicateResourceException("Vui lòng đợi 60 giây trước khi yêu cầu mã mới",
                            HttpStatus.TOO_MANY_REQUESTS);
                });
        String otp = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        verificationRepository.saveAndFlush(EmailVerification.builder()
                .user(user)
                .token(passwordEncoder.encode(otp))
                .expiresAt(now.plus(LIFETIME))
                .build());
        send(user.getEmail(), otp);
    }

    @Transactional
    public void resend(LoginRequest request) {
        User user = userRepository.findForUpdateByEmail(normalize(request.getEmail()))
                .filter(account -> account.hasRole(RoleType.ROLE_RECRUITER))
                .filter(account -> passwordEncoder.matches(request.getPassword(), account.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Email hoặc mật khẩu không chính xác"));
        if (user.getStatus() != UserStatus.ACTIVE || !user.requiresRecruiterEmailVerification()) {
            throw new DuplicateResourceException("Tài khoản không ở trạng thái chờ xác minh email", HttpStatus.CONFLICT);
        }
        issue(user);
    }

    @Transactional
    public boolean verify(RecruiterEmailOtpRequest request) {
        User user = userRepository.findForUpdateByEmail(normalize(request.email()))
                .filter(account -> account.getStatus() == UserStatus.ACTIVE)
                .filter(User::requiresRecruiterEmailVerification)
                .orElse(null);
        if (user == null) {
            return false;
        }
        Instant now = Instant.now();
        EmailVerification verification = verificationRepository.findFirstByUser_IdOrderByCreatedAtDesc(user.getId())
                .filter(code -> code.getVerifiedAt() == null && code.getExpiresAt().isAfter(now))
                .filter(code -> code.getFailedAttempts() < MAX_ATTEMPTS)
                .orElse(null);
        if (verification == null) {
            return false;
        }
        if (!passwordEncoder.matches(request.otp(), verification.getToken())) {
            verification.setFailedAttempts(verification.getFailedAttempts() + 1);
            return false;
        }
        verification.setVerifiedAt(now);
        user.setEmailVerified(true);
        return true;
    }

    private void send(String recipient, String otp) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null || !StringUtils.hasText(senderAddress)) {
            throw mailUnavailable();
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(recipient);
        message.setSubject("Mã xác minh email JobHub");
        message.setText("Mã xác minh email nhà tuyển dụng của bạn là " + otp + ". Mã hết hạn sau 10 phút.");
        try {
            sender.send(message);
        } catch (MailException ex) {
            throw mailUnavailable();
        }
    }

    private DuplicateResourceException mailUnavailable() {
        return new DuplicateResourceException("Hệ thống gửi email xác minh tạm thời chưa sẵn sàng",
                HttpStatus.SERVICE_UNAVAILABLE);
    }

    private String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
