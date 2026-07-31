package com.africinvest.erp.service.impactData;

import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import java.util.List;

public interface IImpactCompanyService {

  public ImpactDataDto saveImpacts(ImpactDataDto impacts) throws CompanyNotFoundException;

  public List<ImpactDataDto> getDealCompanyImpacts(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException;

  public void deleteImpact(Long id);

  List<ImpactDataDto> getCompanyImpacts(Long companyId) throws CompanyNotFoundException;
}
