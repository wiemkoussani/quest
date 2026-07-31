package com.africinvest.erp.service.committee;

import com.africinvest.erp.domain.committee.CommitteeMembership;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.committee.CommitteeMeetingDto;
import com.africinvest.erp.dto.committee.CommitteeMeetingParameters;
import com.africinvest.erp.dto.committee.CommitteeUserMembershipDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ICommitteeMembershipService {

  public ResultListWrapper<CommitteeUserMembershipDto> getMembershipConfigurationByType(
      String committeeType);

  List<CommitteeUserMembershipDto> getMembershipConfigByType(String committeeType);


  public void saveCommitteeMembership(List<CommitteeUserMembershipDto> committeeMembershipsList,
                                      String committeeType);

  List<CommitteeUserMembershipDto> getMembershipConfigById(Long membershipId, String committeeType);

  public List<AIUserDto> getCommiteeUserMembership(Long commiteeMeeting_id, Boolean permanent);

  public CommitteeMeetingDto getCommitteeMeetingRevisionById(Long entityId, Integer revisionNumber);

  @Transactional
  CommitteeMembership saveCommitteeMembership(AIUser user, Parameter parameter);

  void getLastMembershipConfig(Long memberTypeId, CommitteeMeetingParameters parameters);
}
