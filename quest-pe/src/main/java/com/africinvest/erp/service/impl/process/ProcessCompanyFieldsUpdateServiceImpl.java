package com.africinvest.erp.service.impl.process;

import static com.africinvest.erp.enumerations.MandatoryFieldsEnum.*;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.process.IProcessCompanyFieldsUpdateService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProcessCompanyFieldsUpdateServiceImpl implements IProcessCompanyFieldsUpdateService {

  private final GICSMapper gicsMapper;
  private final LocationMapper locationMapper;
  private final ParameterMapper parameterMapper;
  private final ICompanyUpdateService companyUpdateService;
  private final CompanyRepository companyRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final CurrencyMapper currencyMapper;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final DocumentMapper documentMapper;
  private final AddressMapper addressMapper;


  @Override
  public void updateCompanyFields(
      ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinition,
      CompanyDetailsDto companyDetails,
      Company company) {
    List<Long> dynamicCompanyKeyDatesMandatoryFields = processMandatoryFieldsDefinition.getDynamicCompanyKeyDatesMandatoryFields()
        .stream().map(CompanyKeyDateParameter::getId).toList();
    Set<MandatoryFieldsEnum> mandatoryFields = processMandatoryFieldsDefinition.getMandatoryFields();

    updateBasicCompanyInfo(company, companyDetails, mandatoryFields);
    updateCompanyFinancials(company, companyDetails, mandatoryFields);
    updateCompanyRelationships(company, companyDetails, mandatoryFields);
    updateCompanyBusinessInfo(company, companyDetails, mandatoryFields);
    updateCompanyOtherInfo(companyDetails, company, mandatoryFields, dynamicCompanyKeyDatesMandatoryFields);
    companyRepository.save(company);
  }

  public void updateCompanyOtherInfo(CompanyDetailsDto companyDetails, Company company, Set<MandatoryFieldsEnum> mandatoryFields,
      List<Long> dynamicCompanyKeyDatesMandatoryFields) {
    if (companyDetails.getIdentificationYear() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_identificationYear)) {
      company.setIdentificationYear(companyDetails.getIdentificationYear());
    }
    if (companyDetails.getAuditors() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_auditors)) {
      company.setAuditors(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(companyDetails.getAuditors()));
    }

    if (companyDetails.getUniqueIdentifier() != null && mandatoryFields.contains(AboutCompany_uniqueIdentifier)) {
      company.setUniqueIdentifier(companyDetails.getUniqueIdentifier());
      company.setName(companyDetails.getName());
      company.setShortName(companyDetails.getShortName());
    }

    if (companyDetails.getTags() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_tags)) {
      companyUpdateService.updateCompanyTags(company, companyDetails.getTags());

    }

    if (companyDetails.getLegalFiles() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_legalFiles)) {
      companyUpdateService.updateCompanyLegalFiles(company, companyDetails.getLegalFiles());
    }
    setContacts(companyDetails, company, mandatoryFields);
    companyUpdateService.updateCompanyKeyDates(company, companyDetails.getCompanyKeys().stream()
        .filter(keyDateDto -> dynamicCompanyKeyDatesMandatoryFields.contains(keyDateDto.getCompanyKeyParameter().getId())).toList());

    if (companyDetails.getShareholdingText() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_shareholdingText)) {
      company.setShareholdingText(companyDetails.getShareholdingText());
    }

    if (companyDetails.getLegalForm() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_legalForm)) {
      company.setLegalForm(parameterMapper.parameterDtoToParameter(companyDetails.getLegalForm()));
    }
    if (companyDetails.getAsOfYear() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_asOfYear)) {
      company.setAsOfYear(companyDetails.getAsOfYear());
    }

    if (companyDetails.getNumberOfEmployees() != null && (mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_numberOfEmployees)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_numberOfEmployees))) {
      company.setNumberOfEmployees(Long.valueOf(companyDetails.getNumberOfEmployees()));
    }
    if (companyDetails.getTurnover() != null && (mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_turnover)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_turnover))) {
      company.setTurnover(companyDetails.getTurnover());
    }

    setCountriesParticipationOfOperations(companyDetails, company, mandatoryFields);

    if (companyDetails.getSalaries() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_salaries)) {
      company.setSalaries(companyDetails.getSalaries());
    }
    if (companyDetails.getClosingDate() != null && mandatoryFields.contains(AboutCompany_closingDate)) {
      company.setClosingDate(companyDetails.getClosingDate());
    }
  }

  public void updateBasicCompanyInfo(Company company, CompanyDetailsDto companyDetails, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (companyDetails.getName() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_name)) {
      company.setName(companyDetails.getName());
      if (companyDetails.getUniqueIdentifier() != null) {
        company.setUniqueIdentifier(companyDetails.getUniqueIdentifier());
      }
    }

    if (companyDetails.getShortName() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_shortName)) {
      company.setShortName(companyDetails.getShortName());
      if (companyDetails.getUniqueIdentifier() != null) {
        company.setUniqueIdentifier(companyDetails.getUniqueIdentifier());
      }
    }

    if (companyDetails.getAlias() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_alias)) {
      company.setAlias(companyDetails.getAlias());
    }

    if (companyDetails.getYouthLed() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_youthLed)) {
      company.setYouthLed(companyDetails.getYouthLed());
    }

    if (companyDetails.getFemaleLed() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_femaleLed)) {
      company.setFemaleLed(companyDetails.getFemaleLed());
    }

    if (companyDetails.getAnticipatedOwnership() != null && mandatoryFields.contains(
        MandatoryFieldsEnum.AboutCompany_anticipatedOwnership)) {
      company.setAnticipatedOwnership(companyDetails.getAnticipatedOwnership());
    }
    if (companyDetails.getPhone() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_phone)) {
      company.setPhone(companyDetails.getPhone());
    }
    if (companyDetails.getAddress() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_address)) {
      company.setAddress(companyDetails.getAddress());
    }
    if (companyDetails.getOffice() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_office)) {
      company.setOffice(dealCompanyParametersMapper.officeDtoToOffice(companyDetails.getOffice()));
    }
    if (companyDetails.getCompanyLogo() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_logo)) {
      company.setCompanyLogo(documentMapper.documentDtoToDocument(companyDetails.getCompanyLogo()));
    }
    if (companyDetails.getRib() != null && mandatoryFields.contains(AboutCompany_rib)) {
      company.setRib(companyDetails.getRib());
    }
    if (companyDetails.getCompanyDescription() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_description)) {
      company.setDescription(companyDetails.getCompanyDescription());
    }

    setFullAddress(companyDetails, company, mandatoryFields);
  }

  public void updateCompanyBusinessInfo(Company company, CompanyDetailsDto companyDetails, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (companyDetails.getBusinessDescription() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_businessDescription)) {
      company.setBusinessDescription(companyDetails.getBusinessDescription());
    }
    if (companyDetails.getFinancialESGSector() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_financialESGSector)) {
      company.setFinancialESGSector(parameterMapper.parameterDtoToParameter(companyDetails.getFinancialESGSector()));
    }
    if (companyDetails.getIncorporationDate() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_incorporationDate)) {
      company.setIncorporationDate(new Date(companyDetails.getIncorporationDate()));
    }
    if (companyDetails.getDateOfStartOfActivity() != null && mandatoryFields.contains(
        MandatoryFieldsEnum.AboutCompany_dateOfStartOfActivity)) {
      company.setDateOfStartOfActivity(new Date(companyDetails.getDateOfStartOfActivity()));
    }
    if (companyDetails.getEAndgCategory() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_eAndgCategory)) {
      company.setEAndgCategory(parameterMapper.parameterDtoToParameter(companyDetails.getEAndgCategory()));
    }
    if (companyDetails.getMonitoringCategory() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_monitoringCategory)) {
      company.setMonitoringCategory(parameterMapper.parameterDtoToParameter(companyDetails.getMonitoringCategory()));
    }

    if (companyDetails.getBusinessModelType() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_businessModelType)) {
      company.setBusinessModelType(parameterMapper.parameterDtoToParameter(companyDetails.getBusinessModelType()));
    }
    if (companyDetails.getAfricinvestSector() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_africinvestSector)) {
      company.setAfricinvestSector(parameterMapper.parameterDtoToParameter(companyDetails.getAfricinvestSector()));
    }

    setCompanyGroupIndustry(companyDetails, company, mandatoryFields);

    if (companyDetails.getSectors() != null && mandatoryFields.contains(AboutCompany_treeSectors)) {
      companyUpdateService.updateCompanySectorParticipation(company, companyDetails.getSectors());

    }


  }


  public void updateCompanyFinancials(Company company, CompanyDetailsDto companyDetails, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (companyDetails.getFinancialsCurrency() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_financialsCurrency)) {
      company.setFinancialsCurrency(currencyMapper.currencyDtoToCurrency(companyDetails.getFinancialsCurrency()));
    }

    if (companyDetails.getEquity() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_equity)) {
      company.setEquity(companyDetails.getEquity());
    }

    if (companyDetails.getNetEquity() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_netEquity)) {
      company.setNetEquity(companyDetails.getNetEquity());
    }
    if (companyDetails.getCurrency() != null && mandatoryFields.contains(AboutCompany_companyCurrency)) {
      company.setCurrency(currencyMapper.currencyDtoToCurrency(companyDetails.getCurrency()));
    }
    if (companyDetails.getEbitda() != null && (mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_ebitda) || mandatoryFields.contains(
        MandatoryFieldsEnum.AboutCompany_ebitda))) {
      company.setEbitda(companyDetails.getEbitda());
    }
    if (companyDetails.getNetIncome() != null && (mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_netIncome)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_netIncome))) {
      company.setNetIncome(companyDetails.getNetIncome());
    }
    if (companyDetails.getTotalAssets() != null && (mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_totalAssets)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_totalAssets))) {
      company.setTotalAssets(companyDetails.getTotalAssets());
    }
    if (companyDetails.getNetDebt() != null && (mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_netDebt) || mandatoryFields.contains(
        MandatoryFieldsEnum.AboutCompany_netDebt))) {
      company.setNetDebt(companyDetails.getNetDebt());
    }
    if (companyDetails.getRevenue() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_revenue)) {
      company.setRevenue(companyDetails.getRevenue());
    }
    if (companyDetails.getKeyStakeholders() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_stakeholders)) {
      company.setKeyStakeholders(companyDetails.getKeyStakeholders());
    }


  }

  public void updateCompanyRelationships(Company company, CompanyDetailsDto companyDetails, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (companyDetails.getParentGroup() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_parentGroup)) {
      company.setParentGroup(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(companyDetails.getParentGroup()));
    }

    if (companyDetails.getDropboxLink() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_dropboxLink)) {
      company.setDropboxLink(companyDetails.getDropboxLink());
    }

    if (companyDetails.getWebsite() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_website)) {
      company.setWebsite(companyDetails.getWebsite());
    }
  }


  public void setCompanyGroupIndustry(CompanyDetailsDto companyDetails, Company company, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (companyDetails.getCompanySector() != null && mandatoryFields.contains(AboutCompany_dropDownSectors)) {
      company.setCompanySector(companyDetails.getCompanySector().stream().map(gicsMapper::gicsDtoToGICS).collect(Collectors.toList()));
      if (companyDetails.getGroupIndustry() != null) {
        company.setCompanyGroupIndustry(
            companyDetails.getGroupIndustry().stream().map(gicsMapper::gicsDtoToGICS).collect(Collectors.toList()));
      }
    }
  }

  public void setContacts(CompanyDetailsDto companyDetails, Company company, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (companyDetails.getContacts() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_mainContacts)) {
      Set<AfricinvestEntity> africinvestEntities = new HashSet<>();
      companyDetails.getContacts()
          .forEach(c -> africinvestEntities.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(c)));
      company.setContacts(africinvestEntities);
    }
  }

  public void setCountriesParticipationOfOperations(CompanyDetailsDto companyDetails, Company company,
      Set<MandatoryFieldsEnum> mandatoryFields) {
    if (!org.apache.commons.collections4.CollectionUtils.isEmpty(companyDetails.getCountriesOfOperations()) && mandatoryFields.contains(
        MandatoryFieldsEnum.AboutDeal_countriesOfOperations)) {
      company.setCountriesParticipationOfOperations(new ArrayList<>());
      for (LocationParticipationDto locationParticipationDto : companyDetails.getCountriesOfOperations()) {
        company.getCountriesParticipationOfOperations()
            .add(locationMapper.locationParticipationDtoToLocationParticipation(locationParticipationDto));
      }
    }
  }

  public void setFullAddress(CompanyDetailsDto companyDetails, Company company, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (companyDetails.getFullAddress() != null &&
        (mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_address))
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_zipcode)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_country)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_state)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_city)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_governorate)
        || mandatoryFields.contains(MandatoryFieldsEnum.AboutCompany_delegation)) {
      company.setFullAddress(addressMapper.addressDtoToAddress(companyDetails.getFullAddress()));
    }
  }

}
