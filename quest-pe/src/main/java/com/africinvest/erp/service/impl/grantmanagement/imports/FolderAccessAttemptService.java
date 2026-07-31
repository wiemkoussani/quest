package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.FolderAccessAttempt;
import com.africinvest.erp.repository.grantmanagement.FolderAccessAttemptRepository;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class FolderAccessAttemptService {

  private final FolderAccessAttemptRepository folderAccessAttemptRepository;

  public FolderAccessAttempt getFolderAccessAttempts(String folderName) {
    FolderAccessAttempt folderAccessAttempt = this.createFolderAccessAttempt(folderName);
    if (folderAccessAttemptRepository.existsByFolderNameAndIsProcessedFalse(folderName)) {
      folderAccessAttempt = folderAccessAttemptRepository.findByFolderNameAndIsProcessedFalseOrderByFirstAccessDateDesc(folderName).get(0);
    }
    return folderAccessAttempt;
  }

  public FolderAccessAttempt createFolderAccessAttempt(String folderName) {
    return FolderAccessAttempt.builder()
        .folderName(folderName)
        .firstAccessDate(new Date())
        .numberOfAttempts(0)
        .isProcessed(Boolean.FALSE)
        .build();
  }

  public void addAccessAttempt(FolderAccessAttempt folderAccessAttempt) {
    folderAccessAttempt.setNumberOfAttempts(folderAccessAttempt.getNumberOfAttempts() + 1);
  }

  public void saveAccessAttempt(FolderAccessAttempt folderAccessAttempt) {
    folderAccessAttemptRepository.save(folderAccessAttempt);
  }
}
