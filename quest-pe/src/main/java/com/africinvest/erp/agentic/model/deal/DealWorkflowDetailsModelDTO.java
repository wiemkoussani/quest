package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.dto.task.ValidationRequestModelDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
@Getter
@Setter

public class DealWorkflowDetailsModelDTO {
    private String applicant;
    private String currentStatus;
    private String requestedStatus;
    private Date date;
    private List<ValidationRequestModelDto> validationRequests;
}
