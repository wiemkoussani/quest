package com.africinvest.erp.repository.complianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceEntityFieldRepository extends
    JpaRepository<ComplianceEntityField, Long> {

  List<ComplianceEntityField> findByFieldOwnerIdAndShowFieldTrue(Long entityId);

  List<ComplianceEntityField> findByFieldOwnerIdAndAlertRoleFieldTrueAndShowFieldTrue(Long id);
}