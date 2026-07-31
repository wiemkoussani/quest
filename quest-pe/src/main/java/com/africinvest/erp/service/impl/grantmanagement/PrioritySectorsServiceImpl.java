package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.grantmanagement.PrioritySectorsMapper;
import com.africinvest.erp.domain.grantManagement.PrioritySectors;
import com.africinvest.erp.dto.grantmanagement.PrioritySectorsDto;
import com.africinvest.erp.repository.grantmanagement.PrioritySectorsRepository;
import com.africinvest.erp.service.grantmanagement.IPrioritySectorsService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class PrioritySectorsServiceImpl implements IPrioritySectorsService {

  private final PrioritySectorsRepository prioritySectorsRepository;
  private final PrioritySectorsMapper prioritySectorsMapper;

  @Override
  public PrioritySectorsDto getPrioritySectors(Long id) {
    PrioritySectors prioritySectors = findById(id);
    return prioritySectorsMapper.prioritySectortoPrioritySectorDto(prioritySectors);
  }

  public PrioritySectors findById(Long id) {
    return prioritySectorsRepository.findById(id).orElse(null);
  }
}