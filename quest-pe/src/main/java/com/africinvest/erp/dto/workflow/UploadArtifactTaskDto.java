package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadArtifactTaskDto {

  private Long uploadArtifactTaskId;
  private List<Long> documentIdList;
  private String comment;
  private Long uploaderId;
  private Long dealId;
  private boolean skipped = false;

  public UploadArtifactTaskDto() {
    this.documentIdList = new ArrayList<>();
  }
}
