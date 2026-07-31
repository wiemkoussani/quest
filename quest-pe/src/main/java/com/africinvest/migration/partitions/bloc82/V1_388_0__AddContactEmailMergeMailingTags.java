package com.africinvest.migration.partitions.bloc82;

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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class V1_388_0__AddContactEmailMergeMailingTags extends BaseJavaMigration {

  private final MailTemplateRepository mailTemplateRepository = SpringUtility.getBean(MailTemplateRepository.class);
  private final MailingMergeTagsRepository mailingMergeTagsRepository = SpringUtility.getBean(MailingMergeTagsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<MailingMergeTags> existingTags = mailingMergeTagsRepository.findAll();
    List<MailingMergeTags> createdTags = this.createTagsToSave();
    List<MailingMergeTags> tagsToSave = getTagsToSave(existingTags, createdTags);
    List<MailingMergeTags> savedTags = mailingMergeTagsRepository.saveAll(tagsToSave);
    MailTemplate contactEmailTemplate = this.getContactEmailTemplate();
    contactEmailTemplate.setMergeTags(savedTags);
    mailTemplateRepository.save(contactEmailTemplate);

  }

  private MailTemplate getContactEmailTemplate() {
    return mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.CONTACT_EMAIL);
  }

  public List<MailingMergeTags> createTagsToSave() {
    List<MailingMergeTags> mergeTagsToSave = new ArrayList<>();
    mergeTagsToSave.add(new MailingMergeTags("subject", "subject", MailingTagsTypeEnum.ContactEmail));
    mergeTagsToSave.add(new MailingMergeTags("body", "body", MailingTagsTypeEnum.ContactEmail));
    return mergeTagsToSave;
  }


  private List<MailingMergeTags> getTagsToSave(List<MailingMergeTags> existingTags, List<MailingMergeTags> createdTags) {
    return existingTags.isEmpty()
        ? createdTags
        : createdTags.stream()
        .filter(createdTag -> existingTags.stream()
            .noneMatch(existingTag ->
                existingTag.getTagValue().equals(createdTag.getTagValue()) &&
                    (existingTag.getType() == null ? createdTag.getType() == null : existingTag.getType().equals(createdTag.getType()))
            )
        )
        .collect(Collectors.toList());
  }

}
