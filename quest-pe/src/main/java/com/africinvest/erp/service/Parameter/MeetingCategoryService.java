package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import java.util.List;

public interface MeetingCategoryService {

  public List<MeetingCategoryDto> getAllActiveCategories();

  public void saveCategory(MeetingCategoryDto element);

  public void deleteMeetingCategory(Long id);

}
