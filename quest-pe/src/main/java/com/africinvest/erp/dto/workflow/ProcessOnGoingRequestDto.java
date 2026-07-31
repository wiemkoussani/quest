package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.process.UpdateDocumentTaskDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class ProcessOnGoingRequestDto {

  private Set<ProcessTaskResponseDto> uploaders;

  private Set<ProcessTaskResponseDto> validators;

  private Set<UpdateDocumentTaskDto> updateTasks;
}

