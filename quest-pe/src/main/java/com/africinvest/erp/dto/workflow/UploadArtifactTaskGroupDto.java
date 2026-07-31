package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadArtifactTaskGroupDto {

  private Long dealId;

  private Long processInstanceId;

  private Long teamMemberInstanceId;

  private String dealName;

  private String processName;

  private String processDescription;

  private String stepName;

  private String stepDescription;

  private int currentStepRank;

  private int totalProcessStep;

  private List<UploadArtifactTaskBodyDto> artifactToUploadList;

  private Long companyId;

  private List<Long>  fundsIds = new ArrayList<>();

  public UploadArtifactTaskGroupDto() {
    this.artifactToUploadList = new ArrayList<>();
  }
  
  public void addArtifactToUpload(UploadArtifactTaskBodyDto artifactToUpload) {
    this.artifactToUploadList.add(artifactToUpload);
  }
}
