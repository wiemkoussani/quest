package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.service.Commons.ITagService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements ITagService {

  private final TagRepository tagRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  public static void saveTags(List<Tag> tagList, TagRepository tagRepository,
      AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository) {
    Iterable<Tag> savedTags = tagRepository.saveAll(tagList);
    List<AfricinvestEntitySummary> tagSummaryList = new ArrayList<>();
    AfricinvestEntitySummary tagSummary;
    for (Tag tag : savedTags) {
      tagSummary =
          new AfricinvestEntitySummary(
              tag.getId(), tag.getValue(), AfricinvestEntityEnumType.TAG, "TAG");
      tagSummary.setAfricinvestEntity(tag);
      tagSummaryList.add(tagSummary);
    }
    tagSummaryList =
        (List<AfricinvestEntitySummary>)
            africinvestEntitySummaryRepository.saveAll(tagSummaryList);
  }

  @Transactional
  @Override
  public List<AfricinvestEntitySummary> saveTags(List<Tag> tagList) {
    saveTags(tagList, tagRepository, africinvestEntitySummaryRepository);
    Iterable<Tag> savedTags = tagRepository.saveAll(tagList);
    List<AfricinvestEntitySummary> tagSummaryList = new ArrayList<>();
    AfricinvestEntitySummary tagSummary;
    for (Tag tag : savedTags) {
      tagSummary =
          new AfricinvestEntitySummary(
              tag.getId(), tag.getValue(), AfricinvestEntityEnumType.TAG, "TAG");
      tagSummary.setAfricinvestEntity(tag);
      tagSummaryList.add(tagSummary);
    }
    tagSummaryList =
        (List<AfricinvestEntitySummary>)
            africinvestEntitySummaryRepository.saveAll(tagSummaryList);
    return tagSummaryList;
  }


}
