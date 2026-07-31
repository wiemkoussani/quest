package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.dto.grantmanagement.GrantTaskDetailsDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantTeamRoleEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;

import java.util.List;
import java.util.Map;

public interface IGrantTaskService {

  List<GrantTask> createCheckListTasks(FtiGrant ftiGrant);

  List<GrantTask> createValidationTasks(FtiGrant ftiGrant, GrantTeamRoleEnum role);

  List<GrantTask> createOrderGenerationTasks(FtiGrant ftiGrant);

  GrantTaskDetailsDto getGrantTaskDetails(Long id);

  FtiGrant getGrantFromMap(Map<FtiGrant, GrantTypeEnum> map);

  List<GrantTask> createUploadDocumentTasks(FtiGrant ftiGrant);
}
