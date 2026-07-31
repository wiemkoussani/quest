package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class OverviewCompanyProfileModelDTO {

    private String name;
    private String shortName;
    private String alias;
    private String website;
    private String companyDescription;
    private String address;
    private String country;
    private String legalForm;
    private String financialESGSector;
    private List<String> sectors;
    private List<String> tags;
    private Boolean femaleLed;
    private Boolean youthLed;
}