package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.exception.IllegalStatementException;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.PageRequest;

public interface IFundPortfolioService {

  ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getFilteredDealPortfolio(int page,
      Date calculationDate, DealPortfolioFilterDto filter, int lfcy, int itemsPerPage)
      throws IllegalStatementException;

  ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getDealPortfolioPage(
      DealPortfolioFilterDto filter,
      PageRequest page, SpecificationConfig specificationConfig, int fcy, Date calculationDate,
      String displayedFollowOn, String portfolioType) throws IllegalStatementException;


  ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> calculateDealPortfolio(
      List<Deal> deals, int fcy, Date date, Function<Deal, DealPortfolioWithPerformanceSimulationDto> mapper)
      throws IllegalStatementException;

}
