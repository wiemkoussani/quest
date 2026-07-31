package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PipelineStatusGroupedByWorkflowDto {

  Long workflowId;
  String workflowVersion;
  List<StatusDto> pipeline;

  public PipelineStatusGroupedByWorkflowDto() {
    this.pipeline = new ArrayList<>();
  }

  public PipelineStatusGroupedByWorkflowDto(Long workflowId, String workflowVersion,
      List<StatusDto> pipeline) {
    this.workflowId = workflowId;
    this.workflowVersion = workflowVersion;
    this.pipeline = pipeline;
  }
}
