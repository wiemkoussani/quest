package com.africinvest.erp.repository.mailing;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MailingMergeTagsRepository extends JpaRepository<MailingMergeTags, Long> {

  List<MailingMergeTags> findByType(MailingTagsTypeEnum type);

  List<MailingMergeTags> findByTypeIsNull();

  @Query(value = "select tag from MailingMergeTags tag  where  tag.type is null  and tag.tagValue in ?1")
  List<MailingMergeTags> findByTypeIsNullAndTagValueIn(List<String> tagValues);

  List<MailingMergeTags> findByTypeAndTagValue(MailingTagsTypeEnum mailingTagsTypeEnum, String applicant);
}
