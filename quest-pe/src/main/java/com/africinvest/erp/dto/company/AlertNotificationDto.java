package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.task.TaskRelatedEntityDto;
import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.enumerations.AlertStatusEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import com.africinvest.erp.enumerations.SpecificAlertTypeEnum;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertNotificationDto {

  private Long id;

  private String subject;

  private String description;

  private Date creationDate;

  private SpecificAlertTypeEnum alertType;

  private AlertStatusEnum status;

  private AlertStateEnum state;

  private Date dueDate;

  private List<TaskRelatedEntityDto> relatedTo;

  private GenericAlertTypeEnum genericType;

  private String title;

  public AlertNotificationDto() {

  }
}
