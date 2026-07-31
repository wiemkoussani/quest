package com.africinvest.erp.repository.complianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceOperator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplianceOperatorRepository extends JpaRepository<ComplianceOperator, Long> {

    List<ComplianceOperator> findByNameIn(List<String> names);
}