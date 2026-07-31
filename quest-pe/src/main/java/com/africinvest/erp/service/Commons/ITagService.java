package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Tag;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface ITagService {

  @Transactional
  List<AfricinvestEntitySummary> saveTags(List<Tag> tagList);
}
