package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IGrantCompanyService {
  List<CompanyDto> getGrantsCompanies();

  List<CompanyDto> getGrantsCompaniesByPromoter(Long promoterId);

  ResultListWrapper<CompanyDto> getGrantsCompanyPage(CompanyFilterDto filter, PageRequest pageRequest,
                                                     SpecificationConfig specificationConfig);

  ResultListWrapper<CompanyDto> getGrantsCompanyPageByPromoter(CompanyFilterDto filter, PageRequest pageRequest,
                                                               SpecificationConfig specificationConfig, Long promoterId);
}
