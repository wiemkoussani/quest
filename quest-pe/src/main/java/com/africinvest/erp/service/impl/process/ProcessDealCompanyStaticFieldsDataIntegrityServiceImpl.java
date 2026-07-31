package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.task.TaskFormFieldsDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.service.process.IProcessDealCompanyStaticFieldsDataIntegrityService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProcessDealCompanyStaticFieldsDataIntegrityServiceImpl implements IProcessDealCompanyStaticFieldsDataIntegrityService {

  @Override
  public List<MandatoryFieldsEnum> getNotFilledMandatoryFields(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal) {
    List<MandatoryFieldsEnum> mandatoryFieldsEnumList = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getMandatoryFields().stream()
        .toList();
    List<MandatoryFieldsEnum> unfilledKeyList = new ArrayList<>();
    DealDetailsDto dealDetailsDto = null;
    CompanyDetailsDto companyDetailsDto = null;
    if (taskFormFields != null) {
      dealDetailsDto = taskFormFields.getDealDetails();
      companyDetailsDto = taskFormFields.getCompanyDetails();
    }

    for (MandatoryFieldsEnum mandatoryFieldsEnum : mandatoryFieldsEnumList) {
      if (isMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto, companyDetailsDto)) {
        unfilledKeyList.add(mandatoryFieldsEnum);
      }
    }
    return unfilledKeyList;
  }


  public boolean isMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum, DealDetailsDto dealDetailsDto,
      CompanyDetailsDto companyDetailsDto) {

    return isRegionMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, companyDetailsDto)
        || isMainInformationMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, companyDetailsDto)
        || isShareholdingMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, companyDetailsDto)
        || isDatesMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, companyDetailsDto)
        || isActivityMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, companyDetailsDto)
        || isOtherInformationMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto, companyDetailsDto)
        || isMainFinancialsMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, companyDetailsDto);
  }

  public boolean isMainInformationMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutCompany_name -> ((companyDetailsDto != null && (companyDetailsDto.getName() == null
          || companyDetailsDto.getName().isEmpty())) || (deal != null && (
          deal.getCompany().getName() == null || deal.getCompany().getName().isEmpty())));
      case AboutCompany_shortName -> ((companyDetailsDto != null && (companyDetailsDto.getShortName() == null
          || companyDetailsDto.getShortName().isEmpty())) || (deal != null && (
          deal.getCompany().getShortName() == null
              || deal.getCompany().getShortName().isEmpty())));
      case AboutCompany_alias -> ((companyDetailsDto != null && (companyDetailsDto.getAlias() == null
          || companyDetailsDto.getAlias().isEmpty())) || (deal != null && (
          deal.getCompany().getAlias() == null
              || deal.getCompany().getAlias().isEmpty())));
      case AboutCompany_anticipatedOwnership -> ((companyDetailsDto != null && (companyDetailsDto.getAnticipatedOwnership() == null
          || companyDetailsDto.getAnticipatedOwnership().isEmpty())) || (deal != null && (
          deal.getCompany().getAnticipatedOwnership() == null
              || deal.getCompany().getAnticipatedOwnership().isEmpty())));
      case AboutCompany_parentGroup -> ((companyDetailsDto != null && companyDetailsDto.getParentGroup() == null) || (
          deal != null && deal.getCompany().getParentGroup() == null));
      case AboutCompany_monitoringCategory -> ((companyDetailsDto != null && companyDetailsDto.getMonitoringCategory() == null) || (
          deal != null && deal.getCompany().getMonitoringCategory() == null));
      case AboutCompany_logo -> ((companyDetailsDto != null && companyDetailsDto.getCompanyLogo() == null) || (
          deal != null && deal.getCompany().getCompanyLogo() == null));
      case AboutCompany_tags -> ((companyDetailsDto != null && (companyDetailsDto.getTags() == null
          || companyDetailsDto.getTags().isEmpty())) || (
          deal != null && (deal.getCompany().getTags() == null || deal.getCompany().getTags()
              .isEmpty())));
      case AboutCompany_companyCurrency -> ((companyDetailsDto != null && companyDetailsDto.getCurrency() == null) || (
          deal != null && deal.getCompany().getCurrency() == null));
      case AboutCompany_phone -> ((companyDetailsDto != null && (companyDetailsDto.getPhone() == null
          || companyDetailsDto.getPhone().isEmpty())) || (deal != null && (
          deal.getCompany().getPhone() == null
              || deal.getCompany().getPhone().isEmpty())));
      case AboutCompany_uniqueIdentifier -> ((companyDetailsDto != null && (companyDetailsDto.getUniqueIdentifier() == null
          || companyDetailsDto.getUniqueIdentifier().isEmpty())) || (deal != null && (
          deal.getCompany().getUniqueIdentifier() == null
              || deal.getCompany().getUniqueIdentifier().isEmpty())));
      case AboutCompany_rib -> ((companyDetailsDto != null && (companyDetailsDto.getRib() == null
          || companyDetailsDto.getRib().isEmpty())) || (deal != null && (
          deal.getCompany().getRib() == null
              || deal.getCompany().getRib().isEmpty())));
      default -> false;
    };
  }

  public boolean isRegionMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutCompany_office -> ((companyDetailsDto != null && companyDetailsDto.getOffice() == null) || (deal != null
          && deal.getCompany().getOffice() == null));
      case AboutCompany_country -> ((companyDetailsDto != null && (companyDetailsDto.getFullAddress() == null
          || companyDetailsDto.getFullAddress().getCountry() == null)) || (deal != null && (
          deal.getCompany().getFullAddress() == null
              || deal.getCompany().getFullAddress().getCountry() == null)));
      case AboutCompany_address -> ((companyDetailsDto != null && (companyDetailsDto.getFullAddress() == null
          || companyDetailsDto.getFullAddress().getAddress() == null)) || (deal != null && (
          deal.getCompany().getFullAddress() == null
              || deal.getCompany().getFullAddress().getAddress() == null)));
      case AboutCompany_city -> ((companyDetailsDto != null && (companyDetailsDto.getFullAddress() == null
          || companyDetailsDto.getFullAddress().getCity() == null)) || (deal != null && (
          deal.getCompany().getFullAddress() == null
              || deal.getCompany().getFullAddress().getCity() == null)));
      case AboutCompany_state -> ((companyDetailsDto != null && (companyDetailsDto.getFullAddress() == null
          || companyDetailsDto.getFullAddress().getState() == null)) || (deal != null && (
          deal.getCompany().getFullAddress() == null
              || deal.getCompany().getFullAddress().getState() == null)));
      case AboutCompany_zipcode -> ((companyDetailsDto != null && (companyDetailsDto.getFullAddress() == null
          || (companyDetailsDto.getFullAddress().getZip() == null || companyDetailsDto.getFullAddress().getZip().isEmpty()))) || (
          deal != null && (
              deal.getCompany().getFullAddress() == null
                  || (deal.getCompany().getFullAddress().getZip() == null || deal.getCompany().getFullAddress().getZip().isEmpty()))));
      case AboutDeal_countriesOfOperations -> ((companyDetailsDto != null && (companyDetailsDto.getCountriesOfOperations()
          .stream().map(LocationParticipationDto::getLocationDto)
          .toList() == null
          || companyDetailsDto.getCountriesOfOperations()
          .stream().map(LocationParticipationDto::getLocationDto)
          .toList().isEmpty())) || (deal != null && (
          deal.getCompany().getCountriesParticipationOfOperations() == null || deal.getCompany()
              .getCountriesParticipationOfOperations().isEmpty())));
      case AboutCompany_governorate -> ((companyDetailsDto != null && (companyDetailsDto.getFullAddress() == null
          || (companyDetailsDto.getFullAddress().getGovernorate() == null))) || (
          deal != null && (
              deal.getCompany().getFullAddress() == null
                  || (deal.getCompany().getFullAddress().getGovernorate() == null))));
      case AboutCompany_delegation -> ((companyDetailsDto != null && (companyDetailsDto.getFullAddress() == null
          || (companyDetailsDto.getFullAddress().getDelegation() == null))) || (
          deal != null && (
              deal.getCompany().getFullAddress() == null
                  || (deal.getCompany().getFullAddress().getDelegation() == null))));
      default -> false;
    };
  }

  public boolean isOtherInformationMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      DealDetailsDto dealDetailsDto,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutCompany_website -> ((companyDetailsDto != null && (companyDetailsDto.getWebsite() == null
          || companyDetailsDto.getWebsite().isEmpty())) || (deal != null && (
          deal.getCompany().getWebsite() == null
              || deal.getCompany().getWebsite().isEmpty())));
      case AboutCompany_auditors -> ((companyDetailsDto != null && companyDetailsDto.getAuditors() == null) || (
          deal != null && deal.getCompany().getAuditors() == null));
      case AboutCompany_eAndgCategory -> ((companyDetailsDto != null && companyDetailsDto.getEAndgCategory() == null) || (
          deal != null && deal.getCompany().getEAndgCategory() == null));
      case AboutCompany_legalFiles -> ((companyDetailsDto != null && (companyDetailsDto.getLegalFiles() == null
          || companyDetailsDto.getLegalFiles().isEmpty())) || (deal != null && (
          deal.getCompany().getLegalFiles() == null || deal.getCompany().getLegalFiles()
              .isEmpty())));
      case AboutCompany_legalForm -> ((companyDetailsDto != null && companyDetailsDto.getLegalForm() == null) || (
          deal != null && deal.getCompany().getLegalForm() == null));
      case AboutDeal_investmentRange -> ((dealDetailsDto != null && dealDetailsDto.getInvestmentRange() == null) || (
          deal != null && deal.getInvestmentRange() == null));
      case AboutDeal_allocationCriteria -> ((dealDetailsDto != null && (dealDetailsDto.getAllocationCriteria() == null
          || dealDetailsDto.getAllocationCriteria().isEmpty())) || (deal != null && (
          deal.getAllctCrit() == null || deal.getAllctCrit().isEmpty())));
      case AboutDeal_singleInvestment -> ((dealDetailsDto != null && dealDetailsDto.getSingleCountryInvest() == null) || (
          deal != null && deal.getSingleCountryInvest() == null));
      case AboutCompany_mainContacts -> ((companyDetailsDto != null && (companyDetailsDto.getContacts() == null
          || companyDetailsDto.getContacts().isEmpty())) || (deal != null && (
          deal.getCompany().getContacts() == null || deal.getCompany().getContacts()
              .isEmpty())));
      case AboutCompany_businessModelType -> ((companyDetailsDto != null && companyDetailsDto.getBusinessModelType() == null) || (
          deal != null && deal.getCompany().getBusinessModelType() == null));
      case AboutCompany_description -> ((companyDetailsDto != null && (companyDetailsDto.getCompanyDescription() == null
          || companyDetailsDto.getCompanyDescription().isEmpty())) || (deal != null && (
          deal.getCompany().getDescription() == null
              || deal.getCompany().getDescription().isEmpty())));
      case AboutCompany_stakeholders -> ((companyDetailsDto != null && (companyDetailsDto.getKeyStakeholders() == null
          || companyDetailsDto.getKeyStakeholders().length() == 0)) || (deal != null && (
          deal.getCompany().getKeyStakeholders() == null
              || deal.getCompany().getKeyStakeholders().length() == 0)));
      default -> false;
    };
  }

  public boolean isActivityMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutCompany_dropDownSectors -> ((companyDetailsDto != null && (
          (companyDetailsDto.getCompanySector() == null || companyDetailsDto.getCompanySector()
              .isEmpty()) &&
              (companyDetailsDto.getGroupIndustry() == null
                  || companyDetailsDto.getGroupIndustry().isEmpty())))
          ||
          (deal != null && (
              (deal.getCompany().getCompanySector() == null || deal.getCompany()
                  .getCompanySector().isEmpty())
                  && (deal.getCompany().getCompanyGroupIndustry() == null
                  || deal.getCompany().getCompanyGroupIndustry().isEmpty())
          )));
      case AboutCompany_treeSectors -> ((companyDetailsDto != null && (companyDetailsDto.getSectors().isEmpty()))
          ||
          (deal != null && (deal.getCompany().getSectors() == null
              || deal.getCompany().getSectors().isEmpty())));
      case AboutCompany_financialESGSector -> ((companyDetailsDto != null && companyDetailsDto.getFinancialESGSector() == null) || (
          deal != null && deal.getCompany().getFinancialESGSector() == null));
      case AboutCompany_africinvestSector -> ((companyDetailsDto != null && companyDetailsDto.getAfricinvestSector() == null) || (
          deal != null && deal.getCompany().getAfricinvestSector() == null));
      case AboutCompany_businessDescription -> ((companyDetailsDto != null && (companyDetailsDto.getBusinessDescription() == null
          || companyDetailsDto.getBusinessDescription().isEmpty())) || (deal != null && (
          deal.getCompany().getBusinessDescription() == null
              || deal.getCompany().getBusinessDescription().isEmpty())));
      default -> false;
    };
  }

  public boolean isMainFinancialsMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutCompany_asOfYear -> ((companyDetailsDto != null && companyDetailsDto.getAsOfYear() == null) || (
          deal != null && deal.getCompany().getAsOfYear() == null));
      case AboutCompany_turnover -> ((companyDetailsDto != null && companyDetailsDto.getTurnover() == null) || (
          deal != null && deal.getCompany().getTurnover() == null));
      case AboutCompany_numberOfEmployees -> ((companyDetailsDto != null && companyDetailsDto.getNumberOfEmployees() == null) || (
          deal != null && deal.getCompany().getNumberOfEmployees() == null));
      case AboutCompany_totalAssets -> ((companyDetailsDto != null && companyDetailsDto.getTotalAssets() == null) || (
          deal != null && deal.getCompany().getTotalAssets() == null));
      case AboutCompany_ebitda -> ((companyDetailsDto != null && companyDetailsDto.getEbitda() == null) && (deal != null
          && deal.getCompany().getEbitda() == null));
      case AboutCompany_netIncome -> ((companyDetailsDto != null && companyDetailsDto.getNetIncome() == null) || (
          deal != null && deal.getCompany().getNetIncome() == null));
      case AboutCompany_netDebt -> ((companyDetailsDto != null && companyDetailsDto.getNetDebt() == null) || (deal != null
          && deal.getCompany().getNetDebt() == null));
      case AboutCompany_equity -> ((companyDetailsDto != null && companyDetailsDto.getEquity() == null) || (deal != null
          && deal.getCompany().getEquity() == null));
      default -> false;
    };
  }

  public boolean isShareholdingMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      CompanyDetailsDto companyDetailsDto) {
    if (Objects.requireNonNull(mandatoryFieldsEnum) == MandatoryFieldsEnum.AboutCompany_shareholdingText) {
      return ((companyDetailsDto != null && (companyDetailsDto.getShareholdingText() == null
          || companyDetailsDto.getShareholdingText().isEmpty())) || (deal != null && (
          deal.getCompany().getShareholdingText() == null
              || deal.getCompany().getShareholdingText().isEmpty())));
    }
    return false;
  }

  public boolean isDatesMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutCompany_identificationYear -> ((companyDetailsDto != null && companyDetailsDto.getIdentificationYear() == null) || (
          deal != null && deal.getCompany().getIdentificationYear() == null));
      case AboutCompany_dateOfStartOfActivity -> (companyDetailsDto != null && companyDetailsDto.getDateOfStartOfActivity() == null || (
          deal != null && deal.getCompany().getDateOfStartOfActivity() == null));
      case AboutCompany_incorporationDate -> ((companyDetailsDto != null && companyDetailsDto.getIncorporationDate() == null) || (
          deal != null && deal.getCompany().getIncorporationDate() == null));
      case AboutCompany_closingDate -> ((companyDetailsDto != null && companyDetailsDto.getClosingDate() == null) ||
          (deal != null && deal.getCompany().getClosingDate() == null));
      default -> false;
    };
  }


}
