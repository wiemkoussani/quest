package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.ImportExceptionsHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportExceptionsHistoryRepository extends JpaRepository<ImportExceptionsHistory, Long> {
  Page<ImportExceptionsHistory> findAllByOrderByReceptionDateDesc(Pageable pageable);

}
