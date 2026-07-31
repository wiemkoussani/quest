package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.SubsidiaryParmeter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface SubsidiaryParametersRepository extends
        JpaRepository<SubsidiaryParmeter, Long>,
        RevisionRepository<SubsidiaryParmeter, Long, Integer>{
    List<SubsidiaryParmeter> findByActiveTrueOrderBySortRankAsc();
}
