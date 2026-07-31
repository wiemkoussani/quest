package com.africinvest.migration.partitions.bloc59;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundMeeting;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundMeetingRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_303_0__migrateFundMeetingToActivity extends BaseJavaMigration {

  private final FundMeetingRepository fundMeetingRepository = SpringUtility.getBean(
      FundMeetingRepository.class);
  private final AIUserRepository userRepository = SpringUtility.getBean(
      AIUserRepository.class);
  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class);
  private final ActivityRepository activityRepository = SpringUtility.getBean(
      ActivityRepository.class);
  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    migrateAllFundMeetingToActivity();
    migrateFundMeetingParameterToActivityParameter();
  }

  private void migrateFundMeetingParameterToActivityParameter() {
    List<Parameter> parameters = parameterRepository.findByType(ParameterTypeEnum.FUND_MEETING_TYPE);
    if (parameters != null) {
      for (Parameter parameter : parameters) {
        parameter.setType(ParameterTypeEnum.ACTIVITY_TYPE);
        parameterRepository.save(parameter);
      }
    }
  }

  public void migrateAllFundMeetingToActivity() {
    List<FundMeeting> fundMeetings = fundMeetingRepository.findAll();
    for (FundMeeting fundMeeting : fundMeetings) {
      Activity activity = migrateFundMeetingToActivity(fundMeeting);
      activityRepository.save(activity);
    }
  }

  public Activity migrateFundMeetingToActivity(FundMeeting fundMeeting) {
    Activity activity = new Activity();
    Fund fund = fundMeeting.getFund();
    if (fund != null) {
      AfricinvestEntitySummary summary = fund.getSummary();
      if (summary != null) {
        activity.getRelatedTo().add(summary);
      }
    }
    activity.setType(fundMeeting.getType());
    activity.setCreationDate(fundMeeting.getCreationDate());
    activity.setIntroducedDate(fundMeeting.getMeetingDate());
    activity.setDocuments(fundMeeting.getDocuments());
    activity.setNotes(fundMeeting.getDescription());
    activity.setSendInvitation(fundMeeting.isSendInvitation());
    for (AfricinvestEntity africinvestEntity : fundMeeting.getRelatedTo()) {
      if (africinvestEntity.getSummary() != null) {
        activity.getRelatedTo().add(africinvestEntity.getSummary());
      }
    }
    for (AfricinvestEntitySummary participant : fundMeeting.getParticipants()) {
      if (participant.getType() == AfricinvestEntityEnumType.USER) {
        AIUser user = userRepository.findById(participant.getId()).orElse(null);
        if (user != null) {
          activity.getIntParticipants().add(user);
        }
      } else if (participant.getType() == AfricinvestEntityEnumType.CONTACT) {
        Contact contact = contactRepository.findById(participant.getId()).orElse(null);
        if (contact != null) {
          activity.getExtParticipants().add(contact);
        }
      }
    }
    return activity;
  }

}
