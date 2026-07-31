package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.GroupIndustryMapper;
import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Industry;
import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import com.africinvest.erp.repository.parameter.GroupIndustryRepository;
import com.africinvest.erp.repository.parameter.IndustryRepository;
import com.africinvest.erp.service.Parameter.IGroupIndustryService;
import com.africinvest.erp.service.Parameter.IIndustryService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupIndustryServiceImpl implements IGroupIndustryService {

  final GroupIndustryRepository groupRepo;

  final IndustryRepository industryRepository;

  final IIndustryService industryService;
  private final GroupIndustryMapper groupIndustryMapper;

  @Override
  public void deleteGroupIndustries(List<Long> list) {
    List<GroupIndustry> group = CollectionUtils.toList(groupRepo.findAllById(list));
    List<Long> industries = new ArrayList<>();
    for (GroupIndustry element : group) {
      if (!element.getIndustries().isEmpty()) {
        for (Industry indust : element.getIndustries()) {
          industries.add(indust.getId());
        }
        industryService.deleteIndustries(industries);
      }
    }
    groupRepo.deleteGroupIndustries(list);
  }

  @Override
  public List<GroupIndustryDto> getGroupIndustriesByIndustries(List<Long> industriesId) {
    List<Industry> industries = CollectionUtils.toList(
        industryRepository.findAllById(industriesId));

    List<GroupIndustryDto> rslt = new ArrayList<>();
    for (Industry element : industries) {
      if (element.getGroupIndustry() != null) {
        rslt.add(groupIndustryMapper.groupIndustryToGroupIndustryDto(element.getGroupIndustry()));
      }
    }
    return rslt;
  }

}
