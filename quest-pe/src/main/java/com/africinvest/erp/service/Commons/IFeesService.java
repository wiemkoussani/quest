package com.africinvest.erp.service.Commons;

import com.africinvest.erp.agentic.model.deal.FeesModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.*;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FeesNotFoundException;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface IFeesService {

  public FeesDto saveFees(Long dealId, FeesDto fees) throws DealNotFoundException;

  public ResultListWrapper<FeesDto> getDealFeesPage(Long dealId, int page, int itemsPerPage)
      throws DealNotFoundException;

  public FeesParameters getFeesParameters();

  public FeesDto getFeeById(Long feesId) throws FeesNotFoundException;

  public ResultListWrapper<FeesDto> getFeesPage(int page, int itemPerPage);

  FeesTotalIndicators getFeesTotalIndicators(
      FeesFilterDto filter,
      SpecificationConfig specificationConfig
  );

  public FeesDto savePortfolioFees(FeesDto fees) throws DealNotFoundException;

  public ResultListWrapper<FeesDto> getFilteredFees(FeesFilterDto filter, int page,
      int itemsPerPage);

  public void deleteFees(Long id);

  ResultListWrapper<FeesDto> getFeesPage(FeesFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig, Integer revisionId);

  ResultListWrapper<FeesModelDTO> getFeesPageModel(FeesFilterDto filter, PageRequest page,
                                                   SpecificationConfig specificationConfig, Integer revisionId);

  List<DealNameDto> getAllDealsWithSpecifiedFund();
}
