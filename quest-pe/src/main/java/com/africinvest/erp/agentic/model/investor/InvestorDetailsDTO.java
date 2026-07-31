package com.africinvest.erp.agentic.model.investor;

import com.africinvest.erp.enumerations.InvestorStatusEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter

public class InvestorDetailsDTO {
    private String name;
    private InvestorStatusEnum status;
    private String category;
    private List<String> countries;
    private String about;
}
