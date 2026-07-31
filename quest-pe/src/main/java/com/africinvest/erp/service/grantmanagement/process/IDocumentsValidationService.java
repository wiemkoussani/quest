package com.africinvest.erp.service.grantmanagement.process;

import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;

public interface IDocumentsValidationService {
  GrantTaskDto saveDocumentsValidation(GrantTaskDto grantTaskDto, Long stepId, String comment, String rejectionReason);
}
