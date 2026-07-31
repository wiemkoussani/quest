package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import com.africinvest.erp.dto.parameter.configurationTree.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
public class ConfigurationTreeDto {

  public GeneralParametersDto generalParameters;
  public RelationTreeDto relationTree;
  public ContactTreeDto contactTreeDto;
  public StatusTreeDto statusTreeDto;
  public CashflowTreeDto cashflowTreeDto;
  public PositionTreeDto positionTreeDto;
  public DealStructureTreeDto dealStructureTreeDto;
  public CompanyTreeDto companyTreeDto;
  public ESGTreeDto esgTreeDto;
  public InvestorTreeDto investorTreeDto;
  public FundTreeDto fundTreeDto;
  public DealTreeDto dealTreeDto;
  public CurrencyTreeDto currencyTreeDto;
  public DocumentTreeDto documentTreeDto;
  public WorkTreeDto workTreeDto;
  public UserTreeDto userTreeDto;
  public MetricsTreeDto metricsTreeDto;
  public CommitteeTreeDto committeeTreeDto;
  public MissionTreeDto missionTreeDto;
  public ProjectTreeDto projectTreeDto;
  public GrantTreeDto grantTreeDto;
  private ArrayList<Long> deletedParameters;
  private ArrayList<Long> deletedRegions;
  private ArrayList<Long> deletedCountries;
  private ArrayList<Long> deletedGovernorates;
  private ArrayList<Long> deletedDelegations;
  private ArrayList<Long> deletedSectors;
  private ArrayList<Long> deletedGroupIndustries;
  private ArrayList<Long> deletedIndustries;
  private ArrayList<Long> deletedSubIndustries;
  private ArrayList<Long> deletedCurrencies;
  private ArrayList<Long> deletedForex;
  private ArrayList<Long> deletedSubRegions;
  private ArrayList<Long> deletedOffices;
  private ArrayList<Long> deletedFinancialTypes;
  private ArrayList<Long> deletedCompanyKey;
  private ArrayList<Long> deletedCompanyProfileParams;
  private ArrayList<Long> deletedDealInfoParams;
  private ArrayList<Long> deletedInvestementCashflowType;
  private ArrayList<Long> deletedInvestorCashflowType;
    private ArrayList<Long> deletedCashflowField;
  private ArrayList<Long> deletedPositionField;
  private ArrayList<Long> deletedCommitteeMeetingParameters;
  private ArrayList<Long> deletedAccidentIndicator;
  private ArrayList<Long> deletedDocumentCategories;
  private ArrayList<Long> deletedUnits;
  private ArrayList<Long> deletedWorkCategories;
  private ArrayList<Long> deletedMeetingTypes;
  private ArrayList<Long> deletedIcApprovalInstrumentType;
  private ArrayList<Long> deletedDynamicMainTerms;
  private ArrayList<Long> deletedFundStatusParameter;
  private ArrayList<FieldsConfigurationDto> fieldsConfigurations;
  private ArrayList<DefaultParameterConfigurationDto> defaultParameterConfigurations;
  private ArrayList<Long> deletedBenefitNameParameters;

  public ConfigurationTreeDto() {
    this.generalParameters = new GeneralParametersDto();
    this.relationTree = new RelationTreeDto();
    this.contactTreeDto = new ContactTreeDto();
    this.statusTreeDto = new StatusTreeDto();
    this.cashflowTreeDto = new CashflowTreeDto();
    this.positionTreeDto = new PositionTreeDto();
    this.dealStructureTreeDto = new DealStructureTreeDto();
    this.companyTreeDto = new CompanyTreeDto();
    this.esgTreeDto = new ESGTreeDto();
    this.investorTreeDto = new InvestorTreeDto();
    this.fundTreeDto = new FundTreeDto();
    this.dealTreeDto = new DealTreeDto();
    this.currencyTreeDto = new CurrencyTreeDto();
    this.documentTreeDto = new DocumentTreeDto();
    this.workTreeDto = new WorkTreeDto();
    this.userTreeDto = new UserTreeDto();
    this.metricsTreeDto = new MetricsTreeDto();
    this.committeeTreeDto = new CommitteeTreeDto();
    this.missionTreeDto = new MissionTreeDto();
    this.fieldsConfigurations = new ArrayList<>();
    this.defaultParameterConfigurations = new ArrayList<>();
    this.projectTreeDto = new ProjectTreeDto();
    this.grantTreeDto = new GrantTreeDto();

    this.deletedParameters = new ArrayList<Long>();
    this.deletedRegions = new ArrayList<Long>();
    this.deletedCountries = new ArrayList<Long>();
    this.deletedSectors = new ArrayList<Long>();
    this.deletedGroupIndustries = new ArrayList<Long>();
    this.deletedIndustries = new ArrayList<Long>();
    this.deletedSubIndustries = new ArrayList<Long>();
    this.deletedCurrencies = new ArrayList<Long>();
    this.deletedForex = new ArrayList<Long>();
    this.deletedSubRegions = new ArrayList<Long>();
    this.deletedOffices = new ArrayList<Long>();
    this.deletedFinancialTypes = new ArrayList<Long>();
    this.deletedCompanyKey = new ArrayList<Long>();
    this.deletedCompanyProfileParams = new ArrayList<Long>();
    this.deletedDealInfoParams = new ArrayList<Long>();
    this.deletedInvestementCashflowType = new ArrayList<Long>();
    this.deletedInvestorCashflowType = new ArrayList<Long>();
    this.deletedUnits = new ArrayList<Long>();
    this.deletedMeetingTypes = new ArrayList<Long>();
    this.deletedIcApprovalInstrumentType = new ArrayList<Long>();
    this.deletedAccidentIndicator = new ArrayList<Long>();
    this.deletedCommitteeMeetingParameters = new ArrayList<>();
    this.deletedDynamicMainTerms = new ArrayList<>();
    this.deletedFundStatusParameter = new ArrayList<>();

    this.deletedBenefitNameParameters = new ArrayList<>();

  }

}
