package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
@Getter
@Setter

public class InvestorDocumentModelDTO {
    private String documentName;
    private List<String> relatedTo;
    private List<String> categories;
    private Integer year;
    private String description;
}
