package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.TemplateInstanceMatchingMapper;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.deliverable.TemplateInstanceMatching;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateMatchingDto;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateMatchingRepository;
import com.africinvest.erp.service.Deliverables.ITemplateMatchingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TemplateMatchingServiceImpl implements ITemplateMatchingService {

  private final TemplateMatchingRepository templateMatchingRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final TemplateInstanceMatchingMapper templateInstanceMatchingMapper;

  @Override
  public ResultListWrapper<TemplateMatchingDto> getPage(int page, int itemsPerPage) {
    Page<TemplateInstanceMatching> templateInstanceMatchingPage = templateMatchingRepository
        .findAll(PageRequest.of(page - 1, itemsPerPage));
    List<TemplateInstanceMatching> templateInstanceMatchingList = templateInstanceMatchingPage.getContent();
    Long total = templateInstanceMatchingPage.getTotalElements();
    return new ResultListWrapper<>(total,
        templateInstanceMatchingMapper.templateInstanceMatchingListToTemplateMatchingDtoList(
            templateInstanceMatchingList));
  }

  @Override
  public TemplateMatchingDto save(TemplateMatchingDto templateMatchingDto) {
    TemplateInstanceMatching templateInstanceMatching = templateInstanceMatchingMapper.
        templateMatchingDtoToTemplateInstanceMatching(templateMatchingDto);
    return templateInstanceMatchingMapper.templateInstanceMatchingToTemplateMatchingDto(
        templateMatchingRepository.save(templateInstanceMatching));
  }

  @Override
  public Boolean checkExistence(Long firstTemplateInstanceId, Long secondTemplateInstanceId) {
    if (firstTemplateInstanceId.equals(secondTemplateInstanceId)) {
      return true;
    }
    TemplateInstance firstTemplateInstance = templateInstanceRepository.findById(
        firstTemplateInstanceId).orElse(null);
    TemplateInstance secondTemplateInstance = templateInstanceRepository.findById(
        secondTemplateInstanceId).orElse(null);
    TemplateInstanceMatching templateInstanceMatching = templateMatchingRepository
        .findTemplateInstanceMatchingByFirstTemplateAndSecondTemplate(firstTemplateInstance,
            secondTemplateInstance);
    if (templateInstanceMatching == null) {
      templateInstanceMatching = templateMatchingRepository
          .findTemplateInstanceMatchingByFirstTemplateAndSecondTemplate(secondTemplateInstance,
              firstTemplateInstance);
    }
    return templateInstanceMatching != null;
  }
}
