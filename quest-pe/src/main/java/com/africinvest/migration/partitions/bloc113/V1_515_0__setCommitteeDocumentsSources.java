package com.africinvest.migration.partitions.bloc113;

import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_515_0__setCommitteeDocumentsSources extends BaseJavaMigration {

  public static final String COMMITTEE = "COMMITTEE";
  public static final String COMMITEE_DETAILS = "COMMITTEE.DETAILS";
  public static final String COMMITEE_FOLLOW_UP = "COMMITTEE.FOLLOW_UP";

  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);
  private final CommitteeMeetingRepository committeeMeetingRepository = SpringUtility.getBean(CommitteeMeetingRepository.class);
  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    DocumentSource committeeDetailsDocSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(COMMITTEE,
        COMMITEE_DETAILS);
    DocumentSource committeeFollowUpDocSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(COMMITTEE,
        COMMITEE_FOLLOW_UP);
    if (committeeDetailsDocSource == null || committeeFollowUpDocSource == null) {
      return;
    }

    List<CommitteeMeeting> committeeMeetings = committeeMeetingRepository.findAll();

    List<CommitteeFollowUp> followUps = committeeMeetings.stream()
        .filter(cm -> cm.getFollowUps() != null)
        .flatMap(cm -> cm.getFollowUps().stream())
        .distinct()
        .collect(Collectors.toList());

    List<Document> committeeDetailsDocs = committeeMeetings.stream()
        .filter(cm -> cm.getDocuments() != null)
        .flatMap(cm -> cm.getDocuments().stream())
        .distinct()
        .collect(Collectors.toList());

    committeeDetailsDocs.forEach(committeeDetailsDoc -> {
      committeeDetailsDoc.setDocumentSource(committeeDetailsDocSource);
    });

    List<Document> committeeFollowUpsDocs = followUps.stream()
        .filter(cm -> cm.getAttachement() != null)
        .flatMap(cm -> cm.getAttachement().stream())
        .distinct()
        .collect(Collectors.toList());

    committeeFollowUpsDocs.forEach(committeeDetailsDoc -> {
      committeeDetailsDoc.setDocumentSource(committeeFollowUpDocSource);
    });

    documentRepository.saveAll(committeeDetailsDocs);
    documentRepository.saveAll(committeeFollowUpsDocs);
  }
}
