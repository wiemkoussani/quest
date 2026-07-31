package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FundShareholdingRepositoryCustom {

  public ResultListWrapper<FundShareholding> findFundShareholdingCustom(List<Long> funds,
                                                                        List<Long> investors,
                                                                        Pageable pageable, boolean isPageable);

  List<FundShareholding> findFundFundShareholdingAtSpecificRevisionPage(Long fundId,
                                                                        Integer revisionNumber);


}
