package com.africinvest.erp.dto.deliverables;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter
public class DeliverableTaskInstanceValidationStatusHistoryDto {
    private Long id;

    private String status;

    private String comment;

    private Date changeDate;
}
