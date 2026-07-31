package com.africinvest.erp.dto.commons;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.GenericTaskTypeEnum;
import com.africinvest.erp.service.Commons.IGlobalTaskService;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskRetrievalDependencies {

  private GenericTaskTypeEnum genericType;

  private IGlobalTaskService globalTaskService;

  private AIUser currentUser;

  private Date startDate;

  private Date endDate;

  public TaskRetrievalDependencies(GenericTaskTypeEnum genericType,
      IGlobalTaskService globalTaskService, AIUser currentUser) {
    this.genericType = genericType;
    this.globalTaskService = globalTaskService;
    this.currentUser = currentUser;
  }

  public TaskRetrievalDependencies(GenericTaskTypeEnum genericType,
      IGlobalTaskService globalTaskService, AIUser currentUser, Date startDate, Date endDate) {
    this.genericType = genericType;
    this.globalTaskService = globalTaskService;
    this.currentUser = currentUser;
    this.startDate = startDate;
    this.endDate = endDate;
  }
}
