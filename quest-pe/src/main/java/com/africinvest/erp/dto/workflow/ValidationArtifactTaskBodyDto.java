package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationArtifactTaskBodyDto {

  private Long id;
  private Long processInstanceId;

  private String asigneeName;

  private Long reachedStepId;
  private String dealName;
  private String processName;
  private String processDescription;
  private String stepName;
  private int currentStepRank;
  private int totalProcessStep;
  private String stepDescription;
  private String artifactName;
  private boolean requiredArtifact;
  private List<ProcessDocumentDto> documentList;
  private String comment;
  
  public ValidationArtifactTaskBodyDto() {
    this.documentList = new ArrayList<>();
  }

}
