package com.africinvest.erp.service.impl.committee;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeMembership;
import com.africinvest.erp.domain.committee.CommitteeUserMembership;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.committee.CommitteeMeetingDto;
import com.africinvest.erp.dto.committee.CommitteeMeetingParameters;
import com.africinvest.erp.dto.committee.CommitteeParticipantDto;
import com.africinvest.erp.dto.committee.CommitteeUserMembershipDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.committee.CommitteeMembershipRepository;
import com.africinvest.erp.repository.committee.CommitteeUserMembershipRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.committee.ICommitteeMembershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommitteeMembershipServiceImpl implements ICommitteeMembershipService {

  private final AIUserRepository aiuserRepository;

  private final CommitteeUserMembershipRepository committeeUserMembershipRepository;

  private final CommitteeMembershipRepository committeeMembershipRepository;

  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final ParameterRepository parameterRepository;

  private final AIUserMapper aiUserMapper;

  private final CommitteeMapper committeeMapper;

  @Override
  public ResultListWrapper<CommitteeUserMembershipDto> getMembershipConfigurationByType(
      String committeeType) {
    List<CommitteeUserMembershipDto> membershipConfig = new ArrayList<>();
    CommitteeMembership lastMembership = committeeMembershipRepository
        .findFirstByCommitteeMemberTypeValueOrderByIdDesc(committeeType);
    List<AIUser> users = aiuserRepository.findAllActive();
    if (lastMembership == null) {
      for (AIUser user : users) {
        membershipConfig.add(new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
      }
    } else {
      HashMap<Long, CommitteeUserMembership> usersByMembership = new HashMap<>();
      for (CommitteeUserMembership member : lastMembership.getMembers()) {
        usersByMembership.put(member.getUser().getId(), member);
      }
      for (AIUser user : users) {
        if (usersByMembership.get(user.getId()) != null) {
          membershipConfig
              .add(
                  committeeMapper.committeeUserMembershipToCommitteeUserMembershipDto(
                      usersByMembership.get(user.getId())));
        } else {
          membershipConfig.add(
              new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
        }
      }
    }
    Long count = aiuserRepository.countAllActive();
    return new ResultListWrapper<>(count, membershipConfig);
  }

  @Override
  public List<CommitteeUserMembershipDto> getMembershipConfigByType(String committeeType) {
    List<CommitteeUserMembershipDto> membershipConfig = new ArrayList<>();
    CommitteeMembership lastMembership = committeeMembershipRepository
        .findFirstByCommitteeMemberTypeValueOrderByIdDesc(committeeType);
    List<AIUser> users = aiuserRepository.findAllActive();
    if (lastMembership == null) {
      for (AIUser user : users) {
        membershipConfig.add(new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
      }
    } else {
      HashMap<Long, CommitteeUserMembership> usersByMembership = new HashMap<>();
      for (CommitteeUserMembership member : lastMembership.getMembers()) {
        usersByMembership.put(member.getUser().getId(), member);
      }
      for (AIUser user : users) {
        if (usersByMembership.get(user.getId()) != null) {
          membershipConfig
              .add(committeeMapper.committeeUserMembershipToCommitteeUserMembershipDto(
                  usersByMembership.get(user.getId())));
        } else {
          membershipConfig.add(
              new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
        }
      }
    }
    return membershipConfig;
  }

  @Override
  @Transactional
  public CommitteeMembership saveCommitteeMembership(AIUser user, Parameter parameter) {
    CommitteeUserMembership committeeUserMembership = new CommitteeUserMembership(user);
    committeeUserMembership.setPermanent(false);
    committeeUserMembership.setVoting(false);
    CommitteeMembership committeeMembership = new CommitteeMembership();
    committeeMembership.setCreationDate(new Date());
    committeeMembership = committeeMembershipRepository.save(committeeMembership);
    committeeUserMembership.setMembership(committeeMembership);
    CommitteeUserMembership savedCommitteeUserMembership = committeeUserMembershipRepository.save(
        committeeUserMembership);
    committeeMembership.getMembers().add(savedCommitteeUserMembership);
    committeeMembership.setCommitteeMemberType(parameter);
    committeeMembershipRepository.save(committeeMembership);

    return committeeMembership;
  }

  @Override
  @Transactional
  public void saveCommitteeMembership(List<CommitteeUserMembershipDto> committeeMembershipsList,
                                      String committeeType) {
    Parameter parameter = parameterRepository
        .findParameterByValueAndTypeAndActiveTrue(committeeType,
            ParameterTypeEnum.COMMITTEE_MEMBER_TYPE)
        .get(0);
    CommitteeMembership committeeMembership = new CommitteeMembership();
    committeeMembership.setCreationDate(new Date());
    List<CommitteeUserMembership> members = new ArrayList<>();
    committeeMembership = committeeMembershipRepository.save(committeeMembership);
    CommitteeUserMembership member = null;
    for (CommitteeUserMembershipDto committeeMeetingMembershipDto : committeeMembershipsList) {
      member = committeeMapper.committeeUserMembershipDtoToCommitteeUserMembership(
          committeeMeetingMembershipDto);
      member.setMembership(committeeMembership);
      members.add(member);
    }
    List<CommitteeUserMembership> savedMembers = (List<CommitteeUserMembership>) committeeUserMembershipRepository
        .saveAll(members);
    committeeMembership.setMembers(savedMembers);
    committeeMembership.setCommitteeMemberType(parameter);
    committeeMembership.setCreationDate(new Date());
    committeeMembershipRepository.save(committeeMembership);
  }

  @Override
  public List<AIUserDto> getCommiteeUserMembership(Long commiteeMeetingTypeId, Boolean permanent) {
    List<AIUserDto> dtos = new ArrayList<>();
    CommitteeMembership lastCommitteeMembership = committeeMembershipRepository.findFirstByCommitteeMemberType_IdOrderByCreationDateDesc(
        commiteeMeetingTypeId);
    Parameter committeeType = parameterRepository.findById(commiteeMeetingTypeId).orElse(null);
    if (!permanent) {
      List<Long> usersIds = lastCommitteeMembership.getMembers().stream()
          .map(committeeUserMembership -> committeeUserMembership.getUser().getId()).collect(
              Collectors.toList());
      List<AIUser> newUsers = aiuserRepository.findAll().stream()
          .filter(user -> !usersIds.contains(user.getId()) && !user.isDisabled() && user.isEnabled()).collect(
              Collectors.toList());
      newUsers.forEach(newUser -> {
        dtos.add(aiUserMapper.aiUsertoAIUserDto(newUser));
      });

    }
    lastCommitteeMembership.getMembers().stream().forEach(
        committeeUserMembership -> {
          if (permanent.equals(committeeUserMembership.isPermanent())) {
            dtos.add(aiUserMapper.aiUsertoAIUserDto(committeeUserMembership.getUser()));
          }
        });
    return dtos;
  }

  @Override
  public CommitteeMeetingDto getCommitteeMeetingRevisionById(Long entityId,
                                                             Integer revisionNumber) {
    CommitteeMeeting entity;
    if (revisionNumber == null) {
      entity = committeeMeetingRepository.findById(entityId).orElse(null);
    } else {
      entity = committeeMeetingRepository.findRevision(entityId, revisionNumber).orElse(null)
          .getEntity();
    }
    return committeeMapper.committeeMeetingToCommitteeMeetingDto(entity);
  }

  @Override
  public void getLastMembershipConfig(Long memberTypeId, CommitteeMeetingParameters parameters) {
    CommitteeMembership lastCommitteeMembership = committeeMembershipRepository.findFirstByCommitteeMemberType_IdOrderByCreationDateDesc(
        memberTypeId);
    List<Long> usersIds = lastCommitteeMembership.getMembers().stream()
        .map(committeeUserMembership -> committeeUserMembership.getUser().getId()).collect(
            Collectors.toList());
    List<AIUser> newUsers = aiuserRepository.findAll().stream()
        .filter(user -> !usersIds.contains(user.getId()) && !user.isDisabled() && user.isEnabled()).collect(
            Collectors.toList());
    newUsers.forEach(newUser -> {
      parameters.getLastCommitteeMembershipConfigUsers()
          .add(new CommitteeParticipantDto(aiUserMapper.aiUserToSimpleAIUserDto(newUser), false));
    });
    lastCommitteeMembership.getMembers().stream().forEach(
        committeeUserMembership -> {
          AIUserDto participant = aiUserMapper.aiUsertoAIUserDto(committeeUserMembership.getUser());
          parameters.getLastCommitteeMembershipConfigUsers()
              .add(new CommitteeParticipantDto(participant, committeeUserMembership.isPermanent()));
        }

    );
  }

  @Override
  public List<CommitteeUserMembershipDto> getMembershipConfigById(Long membershipId,
                                                                  String committeeType) {
    List<CommitteeUserMembershipDto> membershipConfig = new ArrayList<>();
    CommitteeMembership lastMembership = committeeMembershipRepository.findById(membershipId).get();
    List<AIUser> users = aiuserRepository.findAllActive();
    if (lastMembership == null) {
      for (AIUser user : users) {
        membershipConfig.add(new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
      }
    } else {
      HashMap<Long, CommitteeUserMembership> usersByMembership = new HashMap<>();
      for (CommitteeUserMembership member : lastMembership.getMembers()) {
        usersByMembership.put(member.getUser().getId(), member);
      }
      for (AIUser user : users) {
        if (usersByMembership.get(user.getId()) != null) {
          membershipConfig
              .add(
                  committeeMapper.committeeUserMembershipToCommitteeUserMembershipDto(
                      usersByMembership.get(user.getId())));
        } else {
          membershipConfig.add(
              new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
        }
      }
    }
    return membershipConfig;
  }
}
