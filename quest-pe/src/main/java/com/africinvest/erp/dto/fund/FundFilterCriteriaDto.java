package com.africinvest.erp.dto.fund;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Data
public class FundFilterCriteriaDto {
    private List<String> fundNames;
    private List<String> fundStatuses;
    private List<String> fundTypes;
    private List<String> currencies;
    private List<String> countries;


    public boolean hasAnyCriteria() {
        return (fundNames != null && !fundNames.isEmpty())
                ||(fundStatuses != null && !fundStatuses.isEmpty())
                || (fundTypes != null && !fundTypes.isEmpty())
                || (currencies != null && !currencies.isEmpty())
                || (countries != null && !countries.isEmpty());
    }
    public FundFilterCriteriaDto(){
        this.fundNames = new ArrayList<>();
        this.fundStatuses = new ArrayList<>();
        this.fundTypes = new ArrayList<>();
        this.currencies = new ArrayList<>();
        this.countries = new ArrayList<>();
    }
}