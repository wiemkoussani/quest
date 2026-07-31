package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.specification.CompanySpecification;
import com.africinvest.erp.service.grantmanagement.IGrantCompanyService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@AllArgsConstructor
public class GrantCompanyServiceImpl implements IGrantCompanyService {

  private final List<String> searchFields = new ArrayList<>(
      Arrays.asList("name", "uniqueIdentifier", "legalForm.value", "address"));

  private final CompanyRepository companyRepository;
  private final CompanyMapper companyMapper;
  private final SessionBean sessionBean;

  @Override
  public List<CompanyDto> getGrantsCompanies() {
    List<Company> companies = companyRepository.findCompaniesByHasGrantIsTrue();
    return companyMapper.companyListToCompanyDtoList(companies);
  }

  @Override
  public List<CompanyDto> getGrantsCompaniesByPromoter(Long promoterId) {
    List<Company> companies = companyRepository.findByPromoterId(promoterId);
    return companyMapper.companyListToCompanyDtoList(companies);
  }

  @Override
  public ResultListWrapper<CompanyDto> getGrantsCompanyPage(CompanyFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<Company> specification = Specification.where(
        new EntitySpecification<>(getCompanySpecificationByHasGrant(true),
            specificationConfig));
    List<Company> companies = companyRepository.findAll(specification, pageRequest).getContent();
    Long count = companyRepository.count(specification);
    List<CompanyDto> companyDtoList = companyMapper.companyListToCompanyDtoList(companies);
    return new ResultListWrapper<>(count, companyDtoList);

  }

  @Override
  public ResultListWrapper<CompanyDto> getGrantsCompanyPageByPromoter(CompanyFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig, Long promoterId) {
    Long count = (long) getGrantsCompaniesByPromoter(promoterId).size();
    return new ResultListWrapper<>(count, getGrantsCompaniesByPromoter(promoterId));
  }

  private CompanySpecification getCompanySpecificationByHasGrant(boolean hasGrant) {
    AIUser currentUser = sessionBean.getUser();
    return new CompanySpecification(currentUser, hasGrant);
  }
}
