package com.africinvest.erp.agentic.model.deal;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.enumerations.DealTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealDetailsModelDTO {
    private String name;
    private String company;
    private String fund;
    private String operationType;
    private String investmentType;
    private Double totalDealSize;
    private String currency;
    private String dealStatus;
    private String office;
    private boolean dead;
    private boolean onHold;
}
