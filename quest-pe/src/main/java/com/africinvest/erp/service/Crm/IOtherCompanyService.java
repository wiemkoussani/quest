package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.OtherCompanyDto;
import com.africinvest.erp.dto.crm.OtherCompanyParametersDto;
import com.africinvest.erp.exception.OtherCompanyNotFoundException;
import org.springframework.data.domain.PageRequest;

public interface IOtherCompanyService {

  public ResultListWrapper<OtherCompanyDto> getOtherCompanyPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig);

  public OtherCompanyDto saveOtherCompany(OtherCompanyDto company);

  public OtherCompanyParametersDto getOtherCompanyParameters();

  public OtherCompanyDto getOtherCompany(Long id) throws OtherCompanyNotFoundException;

  public void deleteOtherCompany(Long id) throws OtherCompanyNotFoundException;

  public ResultListWrapper<OtherCompanyDto> getOtherCompanyList(int page, int itemsPerPage);

  Boolean checkNameExistence(String name);
}
