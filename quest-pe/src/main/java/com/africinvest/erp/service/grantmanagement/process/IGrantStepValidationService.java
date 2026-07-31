package com.africinvest.erp.service.grantmanagement.process;

import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;

import java.util.List;

public interface IGrantStepValidationService {

  GrantTaskDto saveGrantStepValidation(GrantTaskDto grantTaskDto, Long stepId, String comment, String rejectionReason);

  GrantTaskDto validateUploadDocumentTask(String requestStatus, Long grantId, Long taskId, Long stepId, List<Long> documentId);

}
