package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.task.TaskOpportunityNotification;
import com.africinvest.erp.dto.commons.NotificationDto;
import com.africinvest.erp.dto.task.TaskOpportunityNotificationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class})
public interface NotificationMapper {

  NotificationDto notificationToNotificationDto(Notification notification);

  Notification notificationDtoToNotification(NotificationDto notificationDto);

  TaskOpportunityNotification taskOpportunityNotificationDtoToTaskOpportunityNotification(TaskOpportunityNotificationDto taskOpportunityNotificationDto);

  TaskOpportunityNotificationDto taskOpportunityNotificationToTaskOpportunityNotificationDto(TaskOpportunityNotification taskOpportunityNotification);
}
