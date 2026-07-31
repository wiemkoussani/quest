package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ActivityMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.FundRaisingMapper;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.fund.Event;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.company.MeetingRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.fund.EventReposiroty;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.service.Commons.ITaskService;
import com.africinvest.erp.service.calendar.ICalendarService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CalendarServiceImpl implements ICalendarService {

  private final EventReposiroty eventRepo;

  private final FundRaisingMapper fundRaisingMapper;

  private final AlertRepository alertRepository;

  private final ReceivableRepository receivableRepository;

  private final FundRepository fundRepository;

  private final MeetingRepository meetingRepository;

  private final SessionBean sessionBean;

  private final ActivityRepository activityRepository;

  private final ActivityMapper activityMapper;

  private final ITaskService taskService;

  private final CompanyMapper companyMapper;

  @Override
  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate) {
    AIUser currentUser = sessionBean.getUser();
    List<Event> events = eventRepo.findUserEventsBetweenDates(currentUser.getId(), startDate,
        endDate);
    List<EventCalendarDto> eventsDto = new ArrayList<>();
    for (Event event : events) {
      eventsDto.add(fundRaisingMapper.eventToEventCalendarDto(event));
    }
    List<Alert> alerts = alertRepository.findUserAlertBetweenDates(currentUser, startDate, endDate);
    for (Alert alert : alerts) {
      eventsDto.addAll(companyMapper.alertToEventCalendarDto(alert));
    }
    List<Receivable> receivables = receivableRepository.findUserReceivableBetweenDates(currentUser,
        startDate, endDate);
    for (Receivable receivable : receivables) {
      eventsDto.add(companyMapper.receivableToEventCalendarDto(receivable));
    }
    List<Fund> funds = fundRepository.findUserFundDatesBetweenDates(currentUser, startDate,
        endDate);
    for (Fund fund : funds) {
      eventsDto.addAll(companyMapper.fundToEventCalendarDto(fund));
    }
    List<Meeting> meetings = meetingRepository.findUserMeetingsBetweenDates(
        sessionBean.getUserId(), startDate, endDate);
    for (Meeting meeting : meetings) {
      eventsDto.add(companyMapper.meetingToEventCalendarDto((meeting)));
    }
    List<Activity> activities = activityRepository.findUserActivitiesBetweenDates(currentUser,
        startDate, endDate);
    eventsDto.addAll(
        activities.stream().map(activity -> activityMapper.activityToEventCalendarDto((activity)))
            .collect(Collectors.toList()));
    eventsDto.addAll(taskService.getTasksBetweenDates(startDate, endDate));
    return eventsDto;
  }
}
