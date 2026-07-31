package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadArtifactTaskBodyDto {

  private Long uploadArtifactTaskId;

  private String name;

  private boolean isRequired;

  private List<DocumentDto> documentDtoList;

  private String comment;

  private String reasonOfRejection;

  public UploadArtifactTaskBodyDto() {
    this.documentDtoList = new ArrayList<>();
  }
}
