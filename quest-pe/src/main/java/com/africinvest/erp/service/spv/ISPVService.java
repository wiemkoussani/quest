package com.africinvest.erp.service.spv;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.spv.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface ISPVService {

  public SPVDetailsDto saveSPV(SPVDetailsDto spvDetails);

  public ResultListWrapper<SPVGridDto> getSPVPage(int pageNumber, int itemPerPage);

  public SPVParameterDto getSPVParameters();

  public SPVDetailsDto getSpvDetails(Long id);

  public List<SPVNameDto> getSpvList();

  public void deleteSpv(Long id);

  ResultListWrapper<SPVGridDto> getSpvPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig);

  public SPVDetailsDto getSpvRevisionDetails(Long id, Integer revisionNumber);

  public FinancialSPVDto getFinancialSpvRevisionDetails(Long id, Integer revisionNumber);

  public ShareholderDto getShareholdingSpvRevisionDetails(Long id, Integer revisionNumber);

  public ShareholdingSPVStatsDto getShareholdingStatsRevisionDetails(Long id,
      Integer revisionNumber);
}
