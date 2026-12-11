package com.jubhub.exception;

import com.jubhub.common.ApiResponse;
import com.jubhub.controller.AuthController;
import com.jubhub.controller.CandidateApplicationNotificationController;
import com.jubhub.controller.CandidateJobApplicationController;
import com.jubhub.controller.CompanyRecruiterAdminController;
import com.jubhub.controller.CompanyController;
import com.jubhub.controller.RecruiterCompanyController;
import com.jubhub.controller.RecruiterCompanyProfileController;
import com.jubhub.controller.RecruiterCompanyTeamController;
import com.jubhub.controller.RecruiterJobApplicationController;
import com.jubhub.controller.RecruiterJobPublishingController;
import com.jubhub.controller.admin.CompanyReviewAdminController;
import com.jubhub.controller.admin.JobReviewAdminController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

@RestControllerAdvice(assignableTypes = {
        AuthController.class,
        CandidateJobApplicationController.class,
        CandidateApplicationNotificationController.class,
        RecruiterJobApplicationController.class,
        CompanyRecruiterAdminController.class,
        CompanyController.class,
        RecruiterCompanyController.class,
        RecruiterCompanyProfileController.class,
        RecruiterCompanyTeamController.class,
        RecruiterJobPublishingController.class,
        CompanyReviewAdminController.class,
        JobReviewAdminController.class
})
public class RequestFormatExceptionHandler {
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> invalidBody() {
        return badRequest("JSON không hợp lệ. Vui lòng kiểm tra định dạng các trường trong yêu cầu");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> invalidParameter(MethodArgumentTypeMismatchException error) {
        return badRequest("Tham số " + error.getName() + " không đúng định dạng");
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiResponse<Void>> missingPart(MissingServletRequestPartException error) {
        return badRequest("Vui lòng gửi trường " + error.getRequestPartName());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> invalidParameters() {
        return badRequest("Một hoặc nhiều tham số không hợp lệ");
    }

    private ResponseEntity<ApiResponse<Void>> badRequest(String message) {
        return ResponseEntity.badRequest().body(ApiResponse.<Void>builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message(message)
                .build());
    }
}
