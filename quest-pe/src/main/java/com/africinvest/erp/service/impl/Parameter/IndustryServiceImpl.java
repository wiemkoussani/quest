package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.IndustryMapper;
import com.africinvest.erp.domain.parameter.Industry;
import com.africinvest.erp.domain.parameter.SubIndustry;
import com.africinvest.erp.dto.parameter.IndustryDto;
import com.africinvest.erp.repository.parameter.IndustryRepository;
import com.africinvest.erp.repository.parameter.SubIndustryRepository;
import com.africinvest.erp.service.Parameter.IIndustryService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IndustryServiceImpl implements IIndustryService {

  private final IndustryRepository industryRepo;

  private final SubIndustryRepository subRepo;

  private final IndustryMapper industryMapper;

  @Override
  public void deleteIndustries(List<Long> list) {
    List<Industry> indust = CollectionUtils.toList(industryRepo.findAllById(list));
    List<Long> subIndustries = new ArrayList<>();
    for (Industry element : indust) {
      if (!element.getSubIdustries().isEmpty()) {
        for (SubIndustry sub : element.getSubIdustries()) {
          subIndustries.add(sub.getId());
        }
        subRepo.deleteSubIndustries(subIndustries);
      }
    }
    industryRepo.deleteIndustries(list);
  }

  @Override
  public List<IndustryDto> getIndustriesBySubIndustries(List<Long> subIndustriesId) {
    List<SubIndustry> subIndustries = CollectionUtils.toList(subRepo.findAllById(subIndustriesId));

    List<IndustryDto> rslt = new ArrayList<>();
    for (SubIndustry element : subIndustries) {
      if (element.getIndustry() != null) {
        rslt.add(industryMapper.industryToIndustryDto(element.getIndustry()));
      }
    }
    return rslt;
  }

}
