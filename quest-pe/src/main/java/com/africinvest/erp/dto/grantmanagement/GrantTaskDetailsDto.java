package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantProcessStepNameEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class GrantTaskDetailsDto {

  private Date taskCreationDate;
  private String projectBenefitGrantDecisionNumber;
  private int requestStatus;
  private GrantProcessStepNameEnum stepName;
  private int team;
  private SpecificTaskTypeEnum type;
  private List<DocumentDto> documents;
  private GrantTaskDto grantTask;
  private Long idStep;
  private UnlockRequestHistoryDto unlockRequestHistory;
  private Long grantId;
  private GrantTypeEnum benefitName;
  private String benificiaryName;
  private String rib;
  private Double amount;
  private Double firstSliceAmount;
  private Double secondSliceAmount;
  private String doa;
}
