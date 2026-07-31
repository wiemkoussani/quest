package com.africinvest.utils.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ApiResponse {
    private final String message;
    private Object data;
    private final int status;
    private final LocalDateTime timestamp;

}