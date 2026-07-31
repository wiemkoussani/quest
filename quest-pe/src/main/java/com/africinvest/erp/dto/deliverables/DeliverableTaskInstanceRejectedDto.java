package com.africinvest.erp.dto.deliverables;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTaskInstanceRejectedDto {

    private Long id;

    private Boolean isReSend;

    private String comment;
}
