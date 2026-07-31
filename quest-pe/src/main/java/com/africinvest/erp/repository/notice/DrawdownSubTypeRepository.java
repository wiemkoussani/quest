package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.notice.DrawdownSubType;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.Date;
import java.util.List;
import java.util.Set;

public interface DrawdownSubTypeRepository extends GenericDeleteRepository<DrawdownSubType, Long>,
    RevisionRepository<DrawdownSubType, Long, Integer> {

  public void deleteByDrawdown_Id(Long id);

  @Query("from DrawdownSubType as st where st.drawdown.notice.fund.id=?1 and st.drawdown.date >= ?2 and st.drawdown.date <= ?3 order by st.drawdown.date,st.drawdown.orderInNotice,st.orderInDrawdown ")
  public Set<DrawdownSubType> findByFundIdAndDateBetweenOrderByDrawdownDate(Long fundId,
                                                                            Date startDate,
                                                                            Date endDate);

  @Query("select d.id from DrawdownSubType d where d.company.id = ?1")
  List<Long> findByCompany_Id(Long id);

  void deleteByCompany_Id(Long id);


}
