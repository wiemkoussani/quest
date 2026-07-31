package com.africinvest.migration.partitions.bloc88;

import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.mailing.MailingMergeTagsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_414_0__AddDynamicRejectionRequetMailingMergeTag extends BaseJavaMigration {


  private final MailingMergeTagsRepository mergeTagsRepository =
      SpringUtility.getBean(MailingMergeTagsRepository.class);

  private final MailTemplateRepository mailTemplateRepository =
      SpringUtility.getBean(MailTemplateRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<MailingMergeTags> mergeTags = mergeTagsRepository.findByTypeAndTagValue(MailingTagsTypeEnum.DynamicValidationRequest, "reasonOfRejection");

    if (mergeTags.isEmpty()) {
      MailingMergeTags mergeTag = new MailingMergeTags();
      mergeTag.setTagValue("reasonOfRejection");
      mergeTag.setTagName("reasonOfRejection");
      mergeTag.setType(MailingTagsTypeEnum.DynamicValidationRequest);
      MailingMergeTags savedMergeTag = mergeTagsRepository.save(mergeTag);
      MailTemplate relatedMailTemplate = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.REQUEST_REJECTION);
      relatedMailTemplate.getMergeTags().add(savedMergeTag);
    }
  }
}
