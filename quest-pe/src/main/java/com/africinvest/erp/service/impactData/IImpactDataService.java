package com.africinvest.erp.service.impactData;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.impactData.ImpactAnalysisResultDto;
import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.dto.impactData.ImpactFilter;
import com.africinvest.erp.dto.impactData.ImpactParameters;
import java.util.List;

public interface IImpactDataService {

  public ResultListWrapper<ImpactDataDto> getImpactDataPage(int pageNumber, int itemPerPage);

  public ImpactDataDto getImpactDataById(Long id);

  public ImpactParameters getImpactParameters();

  public ResultListWrapper<ImpactDataDto> getFiltredImpact(ImpactFilter filter, int page,
      int itemsPerPage);


  public ResultListWrapper<ImpactDataDto> getImpactData(int pageNumber, int itemPerPage,
      String sortParam);

  public List<ImpactAnalysisResultDto> getImpactAnalysis(FinancialAnalysis analysis);

}
