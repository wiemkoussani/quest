package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.MeetingCategoryMapper;
import com.africinvest.erp.domain.parameter.MeetingCategory;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import com.africinvest.erp.repository.parameter.MeetingCategoryRepository;
import com.africinvest.erp.service.Parameter.MeetingCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MeetingCategoryServiceImpl implements MeetingCategoryService {

  private final MeetingCategoryRepository meetingCategoryRepository;

  private final MeetingCategoryMapper meetingCategoryMapper;

  @Override
  public List<MeetingCategoryDto> getAllActiveCategories() {
    List<MeetingCategoryDto> categoriesDto = new ArrayList<>();
    List<MeetingCategory> meetingCategories = meetingCategoryRepository.findByActiveTrueOrderBySortRankAsc();
    for (MeetingCategory meetingCategory : meetingCategories) {
      categoriesDto.add(meetingCategoryMapper.meetingCategoryToMeetingCategoryDto(meetingCategory));
    }
    return categoriesDto;
  }

  @Override
  public void saveCategory(MeetingCategoryDto element) {
    MeetingCategory category = meetingCategoryMapper.meetingCategoryDtoToMeetingCategory(element);
    meetingCategoryRepository.save(category);
  }

  @Override
  public void deleteMeetingCategory(Long id) {
    meetingCategoryRepository.setActiveFalse(id);

  }

}
