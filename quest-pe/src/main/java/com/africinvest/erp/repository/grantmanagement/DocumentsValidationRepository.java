package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.DocumentValidation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentsValidationRepository extends JpaRepository<DocumentValidation, Long> {
}
