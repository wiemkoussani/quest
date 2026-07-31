package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.OtherFund;
import java.util.Collection;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.CrudRepository;

public interface OtherFundRepository extends GenericDeleteRepository<OtherFund, Long> {

  public void deleteByFundOrPrincipalFund(Fund fund, Fund principalFund);


  public void deleteByPrincipalFundIdAndIdNotIn(Long id, Collection<Long> ids);

}
