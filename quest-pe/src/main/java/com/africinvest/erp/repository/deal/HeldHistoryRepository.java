package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.HeldHistory;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HeldHistoryRepository extends GenericDeleteRepository<HeldHistory, Long> {

  List<HeldHistory> findByDealId(Long dealId);

  List<HeldHistory> findAll();
}
