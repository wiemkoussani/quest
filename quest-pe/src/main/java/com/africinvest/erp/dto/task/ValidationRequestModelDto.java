package com.africinvest.erp.dto.task;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationRequestModelDto {
    private String validator;
    private String requestedStatus;
    private Boolean validated;
}
