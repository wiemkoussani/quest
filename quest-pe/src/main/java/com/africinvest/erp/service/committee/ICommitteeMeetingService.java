package com.africinvest.erp.service.committee;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.committee.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface ICommitteeMeetingService {

  CommitteeMeetingDto saveCommitteeMeeting(CommitteeMeetingDto committeeMeetingDto);

  @Transactional
  void createInitialSignaturesAndPresenceForms(CommitteeMeeting committee);

  ResultListWrapper<CommitteeMeetingDto> getAllCommittees(int page, int itemPerPage);


  @Transactional
  ResultListWrapper<CommitteeMeetingGridDto> getCommitteePage(
      CommitteeFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig,
      Long ruleId, boolean getCommitteePage);

  List<CommitteeMeeting> getCommitteeForModel(CommitteeFilterDto filter);

  @Transactional
  List<CommitteeMeetingGridDto> getAllCommitteeFromSpecification(
      CommitteeFilterDto filter, SpecificationConfig specificationConfig);

  ResultListWrapper<CommitteeMeetingDto> getAllCommitteesByCompany(Long companyId,
      Integer revisionId, int page,
      int itemPerPage);

  CommitteeMeeting findCommitteeFromRepository(Long id, Integer revisionId);

  CommitteeSummaryDto getCommitteeSummaryById(Long id);


  void deleteCommittee(Long committeeId);


  ResultListWrapper<CommitteeMeetingDto> getFilteredCommittees(CommitteeFilterDto filter,
      int page,
      int itemsPerPage);

  CommitteeFollowUpDto getCommitteeFollowUpRevisionById(Long entityId,
      Integer revisionNumber);

  SignatureDto getCommitteeSignatureRevisionById(Long entityId, Integer revisionNumber);

  PresenceFormDto getCommitteePresenceFormMeetingRevisionByI(Long entityId,
      Integer revisionNumber);

  List<CommitteeUserMembershipDto> getCommitteeMembershipRevisionById(Long entityId,
      Integer revisionNumber);


  Page findAllMembership(Long id, Pageable pageable);

    List<CommitteeMeetingGridDto> getCommitteesByDealId(Long fundId,Long companyId);
}
