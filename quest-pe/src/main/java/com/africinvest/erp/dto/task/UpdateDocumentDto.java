package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.task.UpdateTask;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.UpdateTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateDocumentDto extends TaskDto implements
    TaskBuilder<UpdateTask, UpdateDocumentDto> {


  private String description;
  private boolean active;
  private DocumentDto relatedDocument;
  private String relatedToName;
  private UpdateTaskTypeEnum typeOfRelatedTo;

}
