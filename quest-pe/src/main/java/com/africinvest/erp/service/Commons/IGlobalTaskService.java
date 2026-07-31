package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.exception.TaskNotFoundException;
import java.util.Date;
import java.util.List;

public interface IGlobalTaskService {

  public List<TaskDto> getAllTasks();

  public List<Task> getAllTasksByTypeAndUser(SpecificTaskTypeEnum specificType, AIUser user);

  public TaskDto archiveTaskByUser(Long taskId, SpecificTaskTypeEnum taskType,
      Boolean changeToCurrentTasks) throws TaskNotFoundException;

  public TaskDto getTaskDetails(Long taskId, SpecificTaskTypeEnum taskType);
  
  List<Task> getAllTasksByTypeAndUserBetweenDates(SpecificTaskTypeEnum specificType,
      AIUser currentUser, Date startDate, Date endDate);

  EventCalendarDto toEventCalendarDto(Task task);

  public void changeUpdateTaskActive(Long taskId);

}
