package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.task.UpdateTask;
import com.africinvest.erp.dto.document.DocumentDto;
import java.util.Date;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateTaskDto extends TaskDto {

  private boolean active;
  private boolean seen;
  private Date validationDate;
  private boolean validated;
  private DocumentDto relatedDocument;

  @Deprecated
  public UpdateTaskDto toUpdateTaskDto(UpdateTask updateTask) {
    UpdateTaskDto updateTaskDto = new UpdateTaskDto();
    updateTaskDto.setActive(updateTask.isActive());
    updateTaskDto.setSeen(updateTask.isSeen());
    updateTaskDto.setValidated(updateTask.isValidated());
    updateTaskDto.setValidationDate(updateTask.getValidationDate());
    updateTaskDto.setRelatedDocument(updateTask.getRelatedDocument().toDocumentDto());
    return updateTaskDto;

  }


}
