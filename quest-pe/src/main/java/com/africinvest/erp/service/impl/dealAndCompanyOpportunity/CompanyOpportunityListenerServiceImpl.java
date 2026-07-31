package com.africinvest.erp.service.impl.dealAndCompanyOpportunity;

import com.africinvest.erp.converters.mappers.CompanyOpportunityMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.GICSRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.CompanyOpportunityRepository;
import com.africinvest.erp.repository.formBuilder.SubmittedFormRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyOpportunityListenerService;
import com.africinvest.utils.CollectionUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
//@Transactional(propagation = Propagation.REQUIRES_NEW)
public class CompanyOpportunityListenerServiceImpl implements ICompanyOpportunityListenerService {

  private final CompanyOpportunityRepository companyOpportunityRepository;

  private final CompanyOpportunityMapper companyOpportunityMapper;

  private final OfficeRepository officeRepository;

  private final AfricinvestEntityRepository africinvestEntityRepository;

  private final ParameterRepository parameterRepository;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final AIUserRepository aiUserRepository;

  private final AddressRepository addressRepository;

  private final GICSRepository gicsRepository;

  private final CompanyKeyDateRepository companyKeyDateRepository;

  private final SubmittedFormRepository submittedFormRepository;


  @Override
  public void updateCompaniesOpportunityByCompany(Company company) {
    List<CompanyOpportunity> companyOpportunities = companyOpportunityRepository.findByValidateCompany(company);
    companyOpportunities.forEach(
        companyOpportunity -> updateOpportunity(companyOpportunity, company)
    );
  }

  void updateOpportunity(CompanyOpportunity opportunityToBeUpdated, Company company) {

    companyOpportunityMapper.companyToCompanyOpportunity(opportunityToBeUpdated, company);

    updateOppotunityMainInformation(opportunityToBeUpdated, company);

    updateOpportunityFinancials(opportunityToBeUpdated, company);

  }

  public void updateOppotunityMainInformation(CompanyOpportunity opportunityToBeUpdated, Company company) {
    if (company.getWebsite() != null) {
      opportunityToBeUpdated.setWebsite(company.getWebsite());
    }
    if (company.getAlias() != null) {
      opportunityToBeUpdated.setAlias(company.getAlias());
    }

    if (company.getFinancialsCurrency() != null) {
      opportunityToBeUpdated.setFinancialsCurrency(company.getFinancialsCurrency());
    }

    if (company.getBusinessDescription() != null) {
      opportunityToBeUpdated.setBusinessDescription(company.getBusinessDescription());
    }

    if (company.getAddress() != null) {
      opportunityToBeUpdated.setAddress(company.getAddress());
    }

    if (company.getDescription() != null) {
      opportunityToBeUpdated.setDescription(company.getDescription());
    }

    if (company.getAnticipatedOwnership() != null) {
      opportunityToBeUpdated.setAnticipatedOwnership(company.getAnticipatedOwnership());
    }

    if (company.getShareholdingText() != null) {
      opportunityToBeUpdated.setShareholdingText(company.getShareholdingText());
    }

    if (company.getPhone() != null) {
      opportunityToBeUpdated.setPhone(company.getPhone());
    }

    if (company.getParentGroup() != null) {
      opportunityToBeUpdated.setParentGroup(company.getParentGroup());
    }
    if (company.getOffice() != null) {
      opportunityToBeUpdated.setOffice(company.getOffice());
    }
    if (company.getLegalForm() != null) {
      opportunityToBeUpdated.setLegalForm(company.getLegalForm());
    }

    if (company.getContacts() != null && !company.getContacts().isEmpty()) {
      opportunityToBeUpdated.setContacts(company.getContacts());
    }

    if (company.getFullAddress() != null) {

      setCompanyOpprtunityFullAddress(opportunityToBeUpdated, company);
    }
    if (company.getTags() != null && !company.getTags().isEmpty()) {
      updateCompanyOpportunityTags(company, opportunityToBeUpdated);
    }

    if (company.getCompanyKeyDates() != null && !company.getCompanyKeyDates().isEmpty()) {
      setCompanyOpprtunityKeyDates(opportunityToBeUpdated, company);
    }
  }

  public void updateOpportunityFinancials(CompanyOpportunity opportunityToBeUpdated, Company company) {
    if (company.getEbitda() != null) {
      opportunityToBeUpdated.setEbitda(company.getEbitda());
    }

    if (company.getTurnover() != null) {
      opportunityToBeUpdated.setTurnover(company.getTurnover());
    }

    if (company.getTotalAssets() != null) {
      opportunityToBeUpdated.setTotalAssets(company.getTotalAssets());
    }

    if (company.getNetDebt() != null) {
      opportunityToBeUpdated.setNetDebt(company.getNetDebt());
    }

    if (company.getNetIncome() != null) {
      opportunityToBeUpdated.setNetEquity(company.getNetEquity());
    }

    if (company.getNumberOfEmployees() != null) {
      opportunityToBeUpdated.setNumberOfEmployees(company.getNumberOfEmployees());
    }

    if (company.getKeyStakeholders() != null) {
      opportunityToBeUpdated.setKeyStakeholders(company.getKeyStakeholders());
    }

    if (company.getSalaries() != null) {
      opportunityToBeUpdated.setSalaries(company.getSalaries());
    }

    if (company.getAsOfYear() != null) {
      opportunityToBeUpdated.setAsOfYear(company.getAsOfYear());
    }

    if (company.getRevenue() != null) {
      opportunityToBeUpdated.setRevenue(company.getRevenue());
    }
  }

  public void setCompanyOpprtunityKeyDates(CompanyOpportunity opportunityToBeUpdated, Company company) {
    opportunityToBeUpdated.getCompanyKeyDates().clear();
    List<CompanyKeyDate> companyKeyDates = new ArrayList<>(company.getCompanyKeyDates());
    company.getCompanyKeyDates().stream().forEach(companyDate -> {
      companyDate.setCompanyOpportunity(opportunityToBeUpdated);
      companyKeyDates.add(companyDate);
    });
    opportunityToBeUpdated.getCompanyKeyDates()
        .addAll(CollectionUtils.toList(companyKeyDateRepository.saveAll(companyKeyDates)));
  }

  public void setCompanyOpprtunityFullAddress(CompanyOpportunity opportunityToBeUpdated, Company company) {
    String address = company.getFullAddress().getAddress() != null ? company.getFullAddress().getAddress() : null;
    Parameter type = company.getFullAddress().getType() != null ? company.getFullAddress().getType() : null;
    String city = company.getFullAddress().getCity() != null ? company.getFullAddress().getCity() : null;
    Location country = company.getFullAddress().getCountry() != null ? company.getFullAddress().getCountry() : null;
    String state = company.getFullAddress().getState() != null ? company.getFullAddress().getState() : null;
    Long zipCode = company.getFullAddress().getZipCode() != null ? company.getFullAddress().getZipCode() : null;
    String zip = company.getFullAddress().getZip() != null ? company.getFullAddress().getZip() : null;
    Address fullAddress = opportunityToBeUpdated.getFullAddress();
    fullAddress.setAddress(address);
    fullAddress.setType(type);
    fullAddress.setCity(city);
    fullAddress.setCountry(country);
    fullAddress.setState(state);
    fullAddress.setZipCode(zipCode);
    fullAddress.setZip(zip);
    opportunityToBeUpdated.setFullAddress(fullAddress);
  }

  public void updateCompanyOpportunityTags(Company company, CompanyOpportunity companyOpportunity) {
    companyOpportunity.getTags().clear();
    Set<AfricinvestEntitySummary> tags = new HashSet<>(company.getTags());
    Set<AfricinvestEntitySummary> tagsTosave = new HashSet<>();
    tags.stream().forEach(tag -> {
          tagsTosave.add(tag);
        }
    );
    companyOpportunity.setTags(tags);
  }
}

