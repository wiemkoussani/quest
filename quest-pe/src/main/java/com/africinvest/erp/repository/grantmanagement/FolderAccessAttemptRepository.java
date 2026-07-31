package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.FolderAccessAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FolderAccessAttemptRepository extends JpaRepository<FolderAccessAttempt, Long> {

  boolean existsByFolderNameAndIsProcessedFalse(String folderName);

  List<FolderAccessAttempt> findByFolderNameAndIsProcessedFalseOrderByFirstAccessDateDesc(String folderName);
}
