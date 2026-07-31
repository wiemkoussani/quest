package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FundRaisingRepositoryCustom {

  public ResultListWrapper<FundRaising> findFundRaisingCustomFilter(List<String> names,
                                                                    List<String> nextActions,
                                                                    List<String> investors, List<String> probabilityOfClosing, List<String> status,
                                                                    List<String> sources,
                                                                    Pageable pageable);

  public ResultListWrapper<FundRaising> findFundRaisingCustom(List<Long> funds,
                                                              List<Parameter> status,
                                                              List<Long> investors, List<Parameter> temperature, Pageable pageable, boolean isPageable);

  public Page getRemovedFundRaisings(int page, int itemPerPage);

  List<FundRaising> findInvestorFundRaisingPageAtSpecificRevision(Long investorId,
                                                                  Integer revisionId, PageRequest pageRequest);

  List<FundRaising> findInvestorVehicleFundRaisingPageAtSpecificRevision(Long investorVehicleId,
                                                                         Integer revisionId, PageRequest pageRequest);

  Long countInvestorFundRaisingAtSpecificRevision(
      Long investorId, Integer revisionId);

  List<FundRaising> findFundRaisingPageAtSpecificRevision(Long fundId,
                                                          Integer revisionId, PageRequest pageRequest);

  Long countFundRaisingAtSpecificRevision(
      Long fundId, Integer revisionId);

}
