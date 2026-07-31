package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.grantmanagement.SustainableDevelopmentMapper;
import com.africinvest.erp.domain.grantManagement.SustainableDevelopment;
import com.africinvest.erp.dto.grantmanagement.SustainableDevelopmentDto;
import com.africinvest.erp.repository.grantmanagement.SustainableDevelopmentRepository;
import com.africinvest.erp.service.grantmanagement.ISustainableDevelopmentService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class SustainableDevelopmentServiceImpl implements ISustainableDevelopmentService {

  private final SustainableDevelopmentRepository sustainableDevelopmentRepository;
  private final SustainableDevelopmentMapper sustainableDevelopmentMapper;

  @Override
  public SustainableDevelopmentDto getSustainableDevelopment(Long id) {
    SustainableDevelopment sustainableDevelopment = findById(id);
    return sustainableDevelopmentMapper.sustainableDevelopmenttoSustainableDevelopmentDto(sustainableDevelopment);
  }

  public SustainableDevelopment findById(Long id) {
    return sustainableDevelopmentRepository.findById(id).orElse(null);
  }
}