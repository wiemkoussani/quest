package com.africinvest.migration.partitions.bloc35;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.migration.SpringUtility;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_212_0__fixContactOwnerShortcut extends
    BaseJavaMigration {

  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class);

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    contactRepository.findAll().stream().forEach(
        contact -> contact.setContactOwnerShortcut(contact.getContactOwner().stream().map(
            AfricinvestEntity::getSummary).collect(Collectors.toList()))
    );
  }

}