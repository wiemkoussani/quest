package com.africinvest.migration.partitions.bloc76;

import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_365_0__AddActivityToDocument extends BaseJavaMigration {


  private final ActivityRepository activityRepository = SpringUtility.getBean(ActivityRepository.class);
  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Activity> actitivies = activityRepository.findAll();
    actitivies.forEach(activity -> {
      List<Document> documents = activity.getDocuments();
      documents.forEach(document -> {
        document.setActivity(activity);
      });
      documentRepository.saveAll(documents);
    });
  }
}
