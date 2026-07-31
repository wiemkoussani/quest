package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.grantmanagement.NationalInterestProjectMapper;
import com.africinvest.erp.domain.grantManagement.NationalInterestProject;
import com.africinvest.erp.dto.grantmanagement.NationalInterestProjectDto;
import com.africinvest.erp.repository.grantmanagement.NationalInterestProjectRepository;
import com.africinvest.erp.service.grantmanagement.INationalInterestProjectService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class NationalInterestProjectServiceImpl implements INationalInterestProjectService {

  private final NationalInterestProjectRepository nationalInterestProjectRepository;
  private final NationalInterestProjectMapper nationalInterestProjectMapper;

  @Override
  public NationalInterestProjectDto getNationalInterestProject(Long id) {
    NationalInterestProject nationalInterestProject = findById(id);
    return nationalInterestProjectMapper.nationalInterestProjecttoNationalInterestProjectDto(nationalInterestProject);
  }

  public NationalInterestProject findById(Long id) {
    return nationalInterestProjectRepository.findById(id).orElse(null);
  }
}
