package com.africinvest.erp.repository.complianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceEntityCustomField;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceEntityCustomFieldRepository extends
    JpaRepository<ComplianceEntityCustomField, Long> {

  List<ComplianceEntityCustomField> findByCustomFieldIdIn(Collection<Long> ids);

}