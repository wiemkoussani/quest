package com.africinvest.erp.service.impl.mailing;

import com.africinvest.erp.converters.mappers.mailing.MailingMergeTagsMapper;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.dto.mailing.MailingMergeTagsDto;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import com.africinvest.erp.repository.mailing.MailingMergeTagsRepository;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.utils.constants.RegexConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailingMergeTagsImpl implements IMailingMergeTagsService {

  private final MailingMergeTagsRepository mergeTagsRepository;
  private final MailingMergeTagsMapper mailingMergeTagsMapper;
  private Map<String, MailingMergeTags> mergeTagsMap = new HashMap<>();
  private Map<String, MailingMergeTags> mergeTagsNotRelatedEntityMap = new HashMap<>();


  @Override
  public <T extends MergeMailingTagReplacement> String addMergeTags(String mailBody, T entity) {
    return processMailBody(mailBody, entity, null);
  }

  @Override
  public <T extends MergeMailingTagReplacement> String addMergeTagsWithExtraParams(String mailBody, T entity,
      Map<String, String> extraParams) {
    return processMailBody(mailBody, entity, extraParams);
  }


  private <T extends MergeMailingTagReplacement> String processMailBody(String mailBody, T entity, Map<String, String> extraParams) {
    mergeTagsMap = new HashMap<>();
    mergeTagsNotRelatedEntityMap = new HashMap<>();

    if (entity != null) {
      getMergeTagsByType(extractClassName(entity.getClass().getName()));
    }
    getMergeTagsNotRelatedEntity();

    Pattern pattern = Pattern.compile(RegexConstants.TEMPLATE_VARIABLE_PATTERN);
    Matcher matcher = pattern.matcher(mailBody);

    StringBuilder result = new StringBuilder();
    int lastIndex = 0;

    while (matcher.find()) {
      result.append(mailBody, lastIndex, matcher.start());

      String tagValue = matcher.group(1);
      MailingMergeTags mergeTag = mergeTagsMap.get(tagValue);
      MailingMergeTags mergeTagNotEntityRelated = mergeTagsNotRelatedEntityMap.get(tagValue);

      if (mergeTag != null) {
        result.append(getReplacementByTag(mergeTag, entity));
      } else if (mergeTagNotEntityRelated != null) {
        if (extraParams != null && extraParams.get(tagValue) != null) {
          result.append(extraParams.get(tagValue));
        }
      } else {
        result.append("{{" + tagValue + "}}");
      }

      lastIndex = matcher.end();
    }

    result.append(mailBody.substring(lastIndex));
    return result.toString();
  }

  private String extractClassName(String name) {
    return name.substring(name.lastIndexOf(".") + 1);
  }

  private Map<String, MailingMergeTags> createMergeTagsMap(List<MailingMergeTags> mergeTags) {
    return mergeTags.stream().collect(Collectors.toMap(MailingMergeTags::getTagValue, tag -> tag));
  }

  private void getMergeTagsByType(String className) {
    MailingTagsTypeEnum type = MailingTagsTypeEnum.valueOf(className);
    List<MailingMergeTags> mergeTags = mergeTagsRepository.findByType(type);
    mergeTagsMap = createMergeTagsMap(mergeTags);
  }

  private void getMergeTagsNotRelatedEntity() {
    List<MailingMergeTags> mergeTags = mergeTagsRepository.findByTypeIsNull();
    mergeTagsNotRelatedEntityMap = createMergeTagsMap(mergeTags);
  }

  @Override
  public List<MailingMergeTagsDto> getAllMergeTagsDto() {
    List<MailingMergeTags> mergeTags = mergeTagsRepository.findAll();
    List<MailingMergeTagsDto> mergeTagsDto = new ArrayList<>();
    for (MailingMergeTags mergeTag : mergeTags) {
      MailingMergeTagsDto mergeTagDto = mailingMergeTagsMapper.mailingMergeTagsToMailingMergeTagsDto(mergeTag);
      mergeTagsDto.add(mergeTagDto);
    }
    return mergeTagsDto;
  }

  public <T extends MergeMailingTagReplacement> String getReplacementByTag(MailingMergeTags mergeTag, T entity) {
    return entity.replaceTag(mergeTag);
  }

}
