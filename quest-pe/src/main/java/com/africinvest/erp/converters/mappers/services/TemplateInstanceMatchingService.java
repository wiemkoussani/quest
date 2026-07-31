package com.africinvest.erp.converters.mappers.services;

import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.dto.deliverables.TemplateInstanceDto;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TemplateInstanceMatchingService {

  @Autowired
  private TemplateInstanceRepository templateInstanceRepository;

  @Named("templateInstanceDtoToTemplateInstance")
  public TemplateInstance templateInstanceDtoToTemplateInstance(TemplateInstanceDto templateInstanceDto) {
    return templateInstanceDto != null ? templateInstanceRepository.findById(templateInstanceDto.getId())
        .orElse(null) : null;
  }
}
