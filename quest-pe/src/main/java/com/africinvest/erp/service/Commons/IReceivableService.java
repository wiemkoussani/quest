package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import com.africinvest.erp.dto.receivable.ReceivableParametersDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IReceivableService {

  @Transactional
  ReceivableDto getReceivable(Long receivableId, Integer revisionNumber)
      throws FundRaisingNotFoundException;

  public ResultListWrapper<ReceivableDto> getFiltredReceivables(
      ReceivableFilterDto receivableFilter, int pageNumber,
      int itemsPerPage);

  public ReceivableParametersDto getReceivableFilterParameter();

  public ResultListWrapper<ReceivableDto> getReceivables(int pageNumber, int itemPerPage,
      String sortParam,
      String displayReceivablesparam);

  public ReceivableParametersDto getReceivableParameters(Long fundId);

  public ReceivableDto saveReceivableAndNotifyDealTeam(Long dealId, ReceivableDto receivable)
      throws DealNotFoundException;

  public ReceivableDto savePortfolioReceivableAndNotifyDealTeam(ReceivableDto receivable)
      throws DealNotFoundException;

  @Transactional
  ReceivableDto saveInvestorsReceivables(ReceivableDto receivable)
          throws DealNotFoundException;

  ReceivableDto convertAmountToFundCcyAmount(ReceivableDto receivable);

  public ResultListWrapper<ReceivableDto> getDealReceivables(Long dealId, int pageNumber,
                                                             int itemPerPage,
                                                             String displayReceivablesParam) throws DealNotFoundException;

  public void deleteReceivable(Long id, Loan loan);

  ResultListWrapper<ReceivableDto> getCompanyReceivables(Long companyId, int pageNumber,
      int itemPerPage,
      String displayReceivablesParam);

  ResultListWrapper<ReceivableDto> getReceivablesPage(ReceivableFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig, String receivableType, Integer revisionId);

  List<ReceivableDto> getAllReceivables(
      ReceivableFilterDto filter, SpecificationConfig specificationConfig, String receivableType);

  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate);
}
