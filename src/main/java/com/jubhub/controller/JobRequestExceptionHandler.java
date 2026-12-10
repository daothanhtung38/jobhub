package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = {JobController.class, CompanyController.class, CandidateSavedJobController.class})
public class JobRequestExceptionHandler {
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.<Void>builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message("Tham số không hợp lệ: " + ex.getName())
                .build());
    }
}
