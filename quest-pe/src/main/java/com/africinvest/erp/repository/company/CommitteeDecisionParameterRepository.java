package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.CommitteeDecisionParameter;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommitteeDecisionParameterRepository extends
    JpaRepository<CommitteeDecisionParameter, Long> {

  List<CommitteeDecisionParameter> findByActiveTrueOrderBySortRankAsc();

}
