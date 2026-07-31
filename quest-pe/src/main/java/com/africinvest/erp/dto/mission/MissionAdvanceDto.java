package com.africinvest.erp.dto.mission;

import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.MissionAdvanceStatusEnum;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class MissionAdvanceDto {
    private Long id;
    private String title;
    private Date receivedBefore;
    private Double amount;
    private Currency currency;
    private String description;
    private MissionAdvanceStatusEnum status;
    private List<DocumentDto> attachments;
    public MissionAdvanceDto() {
    }
}
