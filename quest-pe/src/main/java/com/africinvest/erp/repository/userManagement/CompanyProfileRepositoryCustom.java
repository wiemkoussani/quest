package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;

public interface CompanyProfileRepositoryCustom {

  public ResultListWrapper<CompanyProfile> findProfileByCompany(List<Long> locations,
      List<Long> officesInCharge,
      List<Long> sectors, List<Long> funds);
}
