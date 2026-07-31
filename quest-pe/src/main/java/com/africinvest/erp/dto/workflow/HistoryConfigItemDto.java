package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HistoryConfigItemDto {

  private Long id;
  private WorkflowModificationEnum workflowModification;
  private Date workflowModificationDate;
  private String version;
  private Boolean obsolete = false;
}
