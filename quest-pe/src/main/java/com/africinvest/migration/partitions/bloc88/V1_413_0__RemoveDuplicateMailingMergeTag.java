package com.africinvest.migration.partitions.bloc88;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import com.africinvest.erp.repository.mailing.MailingMergeTagsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_413_0__RemoveDuplicateMailingMergeTag extends BaseJavaMigration {

  private final MailingMergeTagsRepository mergeTagsRepository =
      SpringUtility.getBean(MailingMergeTagsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<MailingMergeTags> mergeTags = mergeTagsRepository.findByTypeAndTagValue(MailingTagsTypeEnum.DynamicValidationRequest, "applicant");

    if (mergeTags.size() > 1) {
      MailingMergeTags keepTag = mergeTags.get(0);

      mergeTags.stream()
          .filter(tag -> !tag.equals(keepTag))
          .forEach(tag -> mergeTagsRepository.delete(tag));

    }

  }

}