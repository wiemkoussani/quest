package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Setter
@Getter
public class SubFundDto {
    private Long id;

    private Integer releaseYear;

    private Double releasedAmount;

    private Double reimbursedAmount;

    private Date usageEndDate;

    private Date repaymentStartDate;

    private boolean active = true;

    private String regulatoryMinEmploymentRatio;
    private BigDecimal regulatoryMinEmploymentAmount;
    private BigDecimal regulatoryEffectiveEmploymentAmount;
    private BigDecimal regulatoryEffectiveEmploymentRatio;
    private BigDecimal regulatoryRemainingToInvestAmount;


    private String fiscalMinEmploymentRatio;
    private BigDecimal fiscalMinEmploymentAmount;
    private BigDecimal fiscalEffectiveEmploymentAmount;
    private BigDecimal fiscalEffectiveEmploymentRatio;
    private BigDecimal fiscalRemainingToInvestAmount;


    private String offCatalogMaxEmploymentRatio;
    private BigDecimal offCatalogMaxEmploymentAmount;
    private BigDecimal offCatalogEffectiveEmploymentAmount;
    private BigDecimal offCatalogEffectiveEmploymentRatio;
    private BigDecimal offCatalogRemainingAvailableAmount;


    private String freeMaxEmploymentRatio;
    private BigDecimal freeMaxEmploymentAmount;
    private BigDecimal freeEffectiveEmploymentAmount;
    private BigDecimal freeEffectiveEmploymentRatio;
    private BigDecimal freeRemainingAvailableAmount;


    private String ocaMaxEmploymentRatio;
    private BigDecimal ocaMaxEmploymentAmount;
    private BigDecimal ocaEffectiveEmploymentAmount;
    private BigDecimal ocaEffectiveEmploymentRatio;
    private BigDecimal ocaRemainingAvailableAmount;


    private String ocaCatalogMaxEmploymentRatio;
    private BigDecimal ocaCatalogMaxEmploymentAmount;
    private BigDecimal ocaCatalogEffectiveEmploymentAmount;
    private BigDecimal ocaCatalogEffectiveEmploymentRatio;
    private BigDecimal ocaCatalogRemainingAvailableAmount;

    private FundLiberationDto fund;

}
