package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.notice.DrawdownSubTypeRecord;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface DrawdownSubTypeRecordRepository extends
        GenericDeleteRepository<DrawdownSubTypeRecord, Long>,
    RevisionRepository<DrawdownSubTypeRecord, Long, Integer> {

  @Query(value = "from DrawdownSubTypeRecord as r where r.fundCashflow.id =?1")
  public DrawdownSubTypeRecord findByCapitalCall(Long capitalCallId);

  @Query(value =
      "select sum(r.amount) from DrawdownSubTypeRecord as r where r.drawdownSubType.drawdown.notice.fund.id =?1 "
          +
          "and r.drawdownSubType.investorCashflowType.type=com.africinvest.erp.enumerations.InvestorCashflowTypeEnum.CAPITAL_CALL and r.drawdownSubType.drawdown.notice.dueDate <= ?2")
  public Optional<Double> SumOfContributionsByFundIdBeforeDate(Long fundId, Date date);

  @Query(value =
      "select sum(r.amount) from DrawdownSubTypeRecord as r where r.drawdownSubType.drawdown.notice.fund.id =?1 "
          +
          "and r.drawdownSubType.investorCashflowType.type IN (com.africinvest.erp.enumerations.InvestorCashflowTypeEnum.DISTRIBUTION,"
          +
          " com.africinvest.erp.enumerations.InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS) "
          +
          "and r.drawdownSubType.drawdown.notice.dueDate <= ?2")
  public Optional<Double> SumOfDistributionsByFundIdBeforeDate(Long fundId, Date date);

  @Query(value = "from DrawdownSubTypeRecord as r where r.drawdownSubType.drawdown.notice.fund.id =?1 and r.drawdownSubType.drawdown.notice.dueDate <= ?2")
  public List<DrawdownSubTypeRecord> findByFundIdBeforeDate(Long fundId, Date date);

  void deleteByDrawdownSubType_IdIn(List<Long> id);

}
