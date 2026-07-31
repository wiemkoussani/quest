package com.africinvest.erp.service.impl.committee;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeParticipant;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.committee.CommitteeDetailDto;
import com.africinvest.erp.dto.committee.CommitteeParticipantDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.committee.CommitteeParticipantRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.committee.ICommitteeDetailService;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.committee.ICommitteeMembershipService;
import com.africinvest.erp.service.committee.ICommitteeTopicService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommitteeDetailsServiceImpl implements ICommitteeDetailService {

  private final CommitteeMapper committeeMapper;

  private final ICommitteeMeetingService committeeMeetingService;

  private final ICommitteeTopicService committeeTopicService;

  private final AuditUtils auditUtils;

  private final CompanyRepository companyRepository;

  private final ParameterRepository parameterRepository;

  private final ParameterMapper parameterMapper;

  private final DocumentMapper documentMapper;

  private final CommitteeParticipantRepository committeeParticipantRepository;

  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final ICommitteeMembershipService committeeMembershipService;

  private final AIUserMapper aiUserMapper;

  private final IDocumentService documentService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  @Override
  public CommitteeDetailDto getCommitteeDetailById(Long id, Integer revisionId) {
    CommitteeMeeting committee = committeeMeetingService.findCommitteeFromRepository(id, revisionId);
    return committeeMapper.committeeMeetingToCommitteeDetailDto(committee);
  }

  @Override
  @Transactional
  public CommitteeDetailDto saveCommitteeDetail(CommitteeDetailDto committeeDetailDto) {
    CommitteeMeeting committee = committeeMapper.committeeDetailDtoToCommitteeMeeting(
        committeeDetailDto);
    if (committee.getCompany() != null) {
      Company company = companyRepository.findById(committee.getCompany().getId()).orElse(null);
      auditUtils.activateDealAudit(company);
    }

    if (committeeDetailDto.getCommitteeLocation() != null
        && committeeDetailDto.getCommitteeLocation().getId() == null) {
      committeeDetailDto.getCommitteeLocation().setType(ParameterTypeEnum.OTHER_COMMITTEE_LOCATION);
      committee.setCommitteeLocation(parameterRepository
          .save(
              parameterMapper.parameterDtoToParameter(committeeDetailDto.getCommitteeLocation())));
    }
    /** set CommitteeParticipation **/
    saveCommitteeParticipants(committeeDetailDto, committee);
    if (committeeDetailDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      for (DocumentDto document : committeeDetailDto.getDocuments()) {
        documents.add(documentMapper.documentDtoToDocument(document));
      }
      documentService.removeStagingTagFromDocuments(documents);
      committee.setDocuments(documents);
    }
    committeeTopicService.saveCommitteeTopics(committeeDetailDto.getCommitteeTopics(), committee);
    committee = committeeMeetingRepository.save(committee);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.COMMITTEE, committee.getId());
    committeeMeetingService.createInitialSignaturesAndPresenceForms(committee);
    return committeeMapper.committeeMeetingToCommitteeDetailDto(committee);
  }

  @Transactional
  public void saveCommitteeParticipants(CommitteeDetailDto committeeDetailDto, CommitteeMeeting committee) {
    committee.getCommitteeParticipants().clear();
    committee.getCommitteeParticipants().clear();
    List<CommitteeParticipant> committeeParticipants = new ArrayList<>();
    if (committeeDetailDto.getCommitteeParticipants() != null) {
      for (CommitteeParticipantDto committeeParticipant : committeeDetailDto.getCommitteeParticipants()) {

        CommitteeParticipant participant =
            committeeMapper.committeeParticipantDtoToCommitteeParticipant(committeeParticipant);
        participant.setCommittee(committee);
        committeeParticipants.add(participant);
      }
      committeeParticipants = (List<CommitteeParticipant>) committeeParticipantRepository.saveAll(
          committeeParticipants);
      committee.getCommitteeParticipants().addAll(committeeParticipants);
    }
  }


}
