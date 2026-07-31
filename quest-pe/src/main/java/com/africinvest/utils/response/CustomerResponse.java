package com.africinvest.utils.response;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

public class CustomerResponse<T> extends ResponseEntity<ApiResponse> {


    public CustomerResponse(T body, HttpStatus status) {
        super( createBody(status, body),status);
    }

    public CustomerResponse(T body , HttpHeaders headers, HttpStatus status) {
        super( createBody(status, body), headers, status);
    }

    private static  ApiResponse createBody(HttpStatus status, Object body) {
        return ApiResponse.builder()
                .data(body)
                .timestamp(LocalDateTime.now())
                .message("success")
                .status(status.value())
                .build();
    }

}