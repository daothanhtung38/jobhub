package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdfparser.PDFParser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
@Slf4j
class CandidateCvPdfValidator {
    private static final String PDF_SIGNATURE = "%PDF-";
    private static final int PDF_HEADER_SCAN_LIMIT = 1024;
    private final int maxFileBytes;

    CandidateCvPdfValidator(@Value("${spring.servlet.multipart.max-file-size}") String maxFileSize) {
        long maxBytes = DataSize.parse(maxFileSize).toBytes();
        if (maxBytes <= 0 || maxBytes >= Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Giới hạn dung lượng CV PDF phải là số dương nhỏ hơn 2 GB");
        }
        this.maxFileBytes = (int) maxBytes;
    }

    PdfUpload validate(MultipartFile file) {
        return validate(file, "CV");
    }

    PdfUpload validate(MultipartFile file, String label) {
        if (file.isEmpty()) {
            throw new DuplicateResourceException("Tệp " + label + " không được để trống", HttpStatus.BAD_REQUEST);
        }
        if (file.getSize() > maxFileBytes) {
            throw fileTooLarge(label);
        }
        String fileName = validateFileName(file.getOriginalFilename(), label);

        byte[] pdf;
        try (InputStream input = file.getInputStream()) {
            pdf = input.readNBytes(maxFileBytes + 1);
        } catch (IOException ex) {
            log.warn("Không thể đọc tệp {} từ yêu cầu multipart", label, ex);
            throw new DuplicateResourceException("Không thể đọc tệp " + label, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        if (pdf.length > maxFileBytes) {
            throw fileTooLarge(label);
        }
        if (!hasPdfSignature(pdf)) {
            throw new DuplicateResourceException("Tệp tải lên phải có định dạng PDF", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }

        try (RandomAccessReadBuffer source = new RandomAccessReadBuffer(pdf);
             PDDocument document = new PDFParser(source).parse(false)) {
            if (document.isEncrypted()) {
                throw passwordProtected(label);
            }
            if (document.getNumberOfPages() < 1) {
                throw new DuplicateResourceException(label + " PDF phải có ít nhất một trang", HttpStatus.UNPROCESSABLE_CONTENT);
            }
        } catch (InvalidPasswordException ex) {
            throw passwordProtected(label);
        } catch (IOException ex) {
            throw new DuplicateResourceException("Tệp " + label + " PDF bị lỗi hoặc không đọc được", HttpStatus.UNPROCESSABLE_CONTENT);
        }

        return new PdfUpload(fileName, pdf);
    }

    private boolean hasPdfSignature(byte[] pdf) {
        int limit = Math.min(pdf.length, PDF_HEADER_SCAN_LIMIT);
        int offset = 0;
        while (offset < limit && isPdfWhitespace(pdf[offset])) {
            offset++;
        }

        return offset < limit && pdf.length - offset >= PDF_SIGNATURE.length()
                && PDF_SIGNATURE.equals(new String(pdf, offset, PDF_SIGNATURE.length(), StandardCharsets.US_ASCII));
    }

    private boolean isPdfWhitespace(byte value) {
        return switch (value) {
            case 0, '\t', '\n', '\f', '\r', ' ' -> true;
            default -> false;
        };
    }

    private String validateFileName(String originalFileName, String label) {
        String fileName = originalFileName == null ? ""
                : StringUtils.getFilename(originalFileName.replace('\\', '/')).strip();
        if (fileName.isBlank() || fileName.length() > 255 || fileName.codePoints().anyMatch(Character::isISOControl)) {
            throw new DuplicateResourceException("Tên tệp " + label + " không hợp lệ", HttpStatus.BAD_REQUEST);
        }
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new DuplicateResourceException("Tệp " + label + " phải có đuôi .pdf", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }
        return fileName;
    }

    private DuplicateResourceException fileTooLarge(String label) {
        return new DuplicateResourceException("Tệp " + label + " vượt quá dung lượng cho phép", HttpStatus.CONTENT_TOO_LARGE);
    }

    private DuplicateResourceException passwordProtected(String label) {
        return new DuplicateResourceException("Tệp " + label + " PDF đang được mã hóa hoặc có mật khẩu",
                HttpStatus.UNPROCESSABLE_CONTENT);
    }

    record PdfUpload(String fileName, byte[] bytes) {
    }
}
