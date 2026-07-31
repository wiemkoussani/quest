package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.enumerations.DealStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusModelDTO {
    private String label;
    private Integer rank;
    private StatusDto originalStatus;
    private DealStatusEnum relatedConcreteStatus;

}
