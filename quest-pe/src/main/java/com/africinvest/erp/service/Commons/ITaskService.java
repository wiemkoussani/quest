package com.africinvest.erp.service.Commons;

import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.task.DelegationTaskDto;
import com.africinvest.erp.dto.task.ExpenseTaskDto;
import com.africinvest.erp.dto.task.MissionTaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.exception.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public interface ITaskService {

  List<EventCalendarDto> getTasksBetweenDates(Date date, Date date1);

  @Transactional
  void forwardTask(DelegationTaskDto delegationTask)
      throws UserNotFoundException, ValidationRequestNotFoundException,
      MoreInformationRequestNotFoundException, ManualTaskNotFoundException, DeliverableTaskNotFoundException;

  MissionTaskDto submit(Long request_id, AIUserDto validator);

  MissionTaskDto submitMission(Long idMission, AIUserDto validatorDto);

  ExpenseTaskDto saveExpenseTask(Long expenseId, AIUserDto validator);

  Long getNewTasksCount();

  void markTasksAsSeen();

  void deleteMissionRequestTask(Long id);
}

