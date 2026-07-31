package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.ManagementFeesConfigurationPerYear;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface ManagementFeesConfigurationPerYearRepository
        extends GenericDeleteRepository<ManagementFeesConfigurationPerYear, Long> {

  public List<ManagementFeesConfigurationPerYear> findByFundId(Long fundId);

  @Query("select config from ManagementFeesConfigurationPerYear as config where config.fund.id=?1 AND config.year IN ?2")
  public List<ManagementFeesConfigurationPerYear> findByFundIdAndYearIN(Long fundId,
      List<Integer> years);

  public void deleteByFund(Fund fund);

}
