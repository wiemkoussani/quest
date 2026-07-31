package com.africinvest.erp.service.Crm;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.investor.ActivityInvestorModelDTO;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityColumnFilter;
import com.africinvest.erp.dto.crm.ActivityDto;
import java.util.List;

public interface IActivitySearchService {

  public List<String> getActivitySubject();

  public List<String> getActivityNotes();

  public List<String> getActivityTypes();

  public ResultListWrapper<ActivityDto> getFilteredActivity(ActivityColumnFilter filter, int page,
      int itemsPerPage);

  List<ActivityDto> findActivitiesByExtParticipants(Long extParticipants,
      Integer revisionId);

  List<ActivityModelDTO> getActivitiesByExtParticipantForModel(Long extParticipantId);

  long getLastActivityDate(long contact, Integer revisionId);

  long getFirstActivityDate(long contact, Integer revisionId);

  public String getMostActivityType(long contact, Integer revisionId);

  List<ActivityDto> getActivityRelatedToCompany(Long id);

  List<ActivityDto> getActivitiesByMissionId(Long id);

  List<int[]> findActivitiesByExtParticipantsAndType(Long extParticipants, String type, String... filter);

  String getMostActivityTypeByMission(long missionId);

  long getLastActivityDateByMission(long missionId);
  List<ActivityInvestorModelDTO> getInvestorActivitiesForModel(Long investorEntityId);
}
