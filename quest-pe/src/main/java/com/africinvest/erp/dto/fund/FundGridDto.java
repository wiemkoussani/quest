package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.domain.userManagement.OtherTeam;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.FundStatusParameterDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundGridDto {

  private ParameterDto fundStatus;

  private FundStatusParameterDto fundStatusParameter;

  private FundPerformanceSimulationDto fundPerformance;

  private Double grossIrr;

  private float grossMoic;

  private Double investedCapital;

  private Long id;

  private String name;

  private Double netIrr;

  private double realizedValue;

  private double totalValue;

  private double totalCommitment;

  private double unrealizedValue;

  private Double realizedPtfGL;

  private Double unrealizedPtfGL;

  private Double nav;

  private String Currency;

  private int year;

  private OtherTeam team;

  private List<LocationDto> fundRegion;

  private ParameterDto fundType;

  private Date inceptionDate;

  private Date constitutionDate;

  private Date afterConstitutionDate;

  private Date lastSubscriptionDate;

  private Date preLiquidationOpeningDate;

  private boolean preLiquidationOpeningDateFixed;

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


    private List<SubFundDto> subFunds = new ArrayList<>();

  public FundGridDto() {
    fundPerformance = new FundPerformanceSimulationDto();
  }
}
