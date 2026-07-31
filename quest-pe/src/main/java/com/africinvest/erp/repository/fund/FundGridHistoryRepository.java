package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.FundGridHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FundGridHistoryRepository extends JpaRepository<FundGridHistory, Long> {

}
