package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.esg.ESGActionPlanParametersDto;
import com.africinvest.erp.dto.esg.FicheESGParametersDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface IESGParameterService {

  public ESGActionPlanParametersDto getESGActionPlanParameters();

  public FicheESGParametersDto getESGPortalFicheParameters(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException;

  public FicheESGParametersDto getFicheParameters(Long dealId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException;

  FicheESGParametersDto getCompanyFicheParameters(Long companyId) throws CompanyNotFoundException;

}
