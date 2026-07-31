package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyExitStarted;
import org.springframework.data.domain.PageRequest;

public interface ICompanyExitStartedService {

  public ResultListWrapper<CompanyExitStarted> getExitStartedPage(PageRequest pageRequest,
                                                                  SpecificationConfig specificationConfig);


}
