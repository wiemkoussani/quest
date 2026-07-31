package com.africinvest.erp.service.impl.document;

import com.africinvest.erp.repository.document.DocumentCleanUpRepository;
import jakarta.transaction.Transactional;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

public class DocumentClearJob implements Job {

  @Autowired
  private DocumentCleanUpRepository documentCleanUpRepository;

  @Override
  @Transactional
  public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
    System.out.println("DocumentClearJob working");
    documentCleanUpRepository.updateReferencedDocumentsStaging();
//    documentCleanUpRepository.deleteAllByStagingTrue();
//    documentCleanUpRepository.deleteChildReferencesForOrphanDocuments();
//    documentCleanUpRepository.deleteOrphanDocuments();
  }
}