package com.africinvest.erp.service.dealAndCompanyOpportunity;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.task.TaskOpportunityFactoryWrapper;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.service.impl.Commons.TaskFactory;

import java.util.List;

public interface ICompanyAndDealOpportunityService {
  void saveCompanyAndDealOpportunity(DealDetailsDto dealDetailsDto);

  <T> List<T> createTasksAndNotifications(DealOpportunity dealOpportunity, TaskFactory<TaskOpportunityFactoryWrapper> taskFactory, List<AIUser> users, SpecificTaskTypeEnum taskType, String notificationMessage, List<Notification> notifications);
}
