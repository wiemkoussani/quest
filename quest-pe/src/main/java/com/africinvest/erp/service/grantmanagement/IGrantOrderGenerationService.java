package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;

public interface IGrantOrderGenerationService {
  GrantTaskDto saveGrantOrderGeneration(GrantTaskDto grantTaskDto, Long stepId);
}
