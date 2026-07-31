package com.africinvest.erp.service.mailing;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.dto.mailing.ContactMassMailDto;
import com.africinvest.erp.dto.mailing.MailingMergeTagsDto;
import java.util.List;
import java.util.Map;

public interface IMailingMergeTagsService {

  <T extends MergeMailingTagReplacement> String addMergeTags(String mailBody, T entity);
  <T extends MergeMailingTagReplacement> String addMergeTagsWithExtraParams(String mailBody, T entity, Map<String, String> extraParams);

  List<MailingMergeTagsDto> getAllMergeTagsDto();


}
