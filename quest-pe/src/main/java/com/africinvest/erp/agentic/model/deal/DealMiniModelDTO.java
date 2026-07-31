package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.views.GICSView;
import com.africinvest.erp.views.OfficeView;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@ToString
public class DealMiniModelDTO {
    private String name;
    private String company;
    private String fund;
    private String investmentType;
    private String dealStatus;
    private String country;
    private Set<String> sectors;
    private Double totalDealSize;
    private String currency;
    private String office;



    // office
}
