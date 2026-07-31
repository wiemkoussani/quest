package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessArtifactInstanceVersionDto {

  private List<ProcessDocumentDto> documents;

  private String uploader;

  private Date uploadDate;

  private String comment;

  public ProcessArtifactInstanceVersionDto() {
    this.documents = new ArrayList<>();
  }
}
