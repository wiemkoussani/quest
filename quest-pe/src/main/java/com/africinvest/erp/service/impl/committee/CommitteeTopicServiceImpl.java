package com.africinvest.erp.service.impl.committee;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.committee.*;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.committee.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.repository.committee.*;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.specification.CommitteeTopicSpecification;
import com.africinvest.erp.service.committee.ICommitteeTopicService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommitteeTopicServiceImpl implements ICommitteeTopicService {


  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final CommitteeFollowUpRepository followUpRepository;

  private final CommitteeTopicRepository committeeTopicRepository;

  private final CommitteeMapper committeeMapper;

  private final ParameterMapper parameterMapper;

  private final DealRepository dealRepository;

  private final ActionFollowUpRepository actionFollowUpRepository;

  private final ConditionFollowUpRepository conditionFollowUpRepository;

  @Transactional
  @Override
  public ResultListWrapper<CommitteeTopicGridDto> getAllCommitteesTopicGrid(int page,
      int itemPerPage, Long typeId) {
    List<CommitteeMeeting> committees = committeeMeetingRepository
        .findByCommitteeMemberType_IdOrderByDate(typeId, PageRequest.of(page - 1, itemPerPage))
        .getContent();
    List<CommitteeTopicGridDto> committeesTopicDto = new ArrayList<>();
    for (CommitteeMeeting committeeMeeting : committees) {
      committeesTopicDto.add(
          committeeMapper.committeeMeetingToCommitteeTopicGridDto(committeeMeeting));
    }
    Long count = committeeMeetingRepository.countByCommitteeMemberType_Id(typeId);
    return new ResultListWrapper<>(count, committeesTopicDto);
  }

  @Override
  public ResultListWrapper<CommitteeTopicGridDto> getCommitteesTopicGridPage(
      CommitteeTopicFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig) {
    ResultListWrapper<CommitteeMeeting> result = getCommitteeTopicsFromSpecification(filter, page,
        specificationConfig);
    List<CommitteeMeeting> committeeMeetings = (List) result.getResults();
    List<CommitteeTopicGridDto> committeeTopicGridDtos;
    committeeTopicGridDtos = committeeMeetings.stream()
        .map(committeeMapper::committeeMeetingToCommitteeTopicGridDto).collect(Collectors.toList());
    return new ResultListWrapper<>(result.getCount(), committeeTopicGridDtos);
  }

  @Override
  public List<CommitteeTopicDto> saveCommitteeTopic(CommitteeTopicDto committeeTopicDto,
      Long committeeId) {
    List<CommitteeTopicDto> result;
    List<CommitteeFollowUp> committeeFollowUps = new ArrayList<>();
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    CommitteeTopic convertedTopic = saveTopic(committee, committeeFollowUps, committeeTopicDto);
    committee.getTopics().add(committeeTopicRepository.save(convertedTopic));
    followUpRepository.saveAll(committeeFollowUps);
    result = committee.getTopics().stream()
        .map(committeeMapper::committeeTopicToCommitteeTopicDto)
        .toList();
    this.updateCommitteeDeal(committee, convertedTopic);

    return result;
  }

  public void updateCommitteeDeal(CommitteeMeeting committee, CommitteeTopic convertedTopic) {
    committee.setDeal(convertedTopic.getDeal());
    committeeMeetingRepository.save(committee);
  }

  @Override
  public List<CommitteeTopicDto> getAllTopics() {
    List<CommitteeTopicDto> topics = new ArrayList<>();
    List<CommitteeTopic> committeeTopics = Lists.newArrayList(committeeTopicRepository.findAll());
    topics.addAll(
        committeeTopics.stream().map(committeeMapper::committeeTopicToCommitteeTopicDto)
            .collect(Collectors.toList()));
    return topics;
  }

  @Override
  public List<CommitteeTopicDto> getTopicsByCommitteeId(Long committeeId) {
    List<CommitteeTopicDto> topics = new ArrayList<>();
    CommitteeMeeting committeeMeeting = committeeMeetingRepository.findById(committeeId)
        .orElse(null);
    List<CommitteeTopic> committeeTopics = Lists.newArrayList(committeeMeeting.getTopics());
    topics.addAll(
        committeeTopics.stream().map(committeeMapper::committeeTopicToCommitteeTopicDto)
            .collect(Collectors.toList()));
    return topics;
  }

  @Override
  public Boolean checkCommitteeTopicDealExistence(Long committeeId, Long dealId) {
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    if (committee != null && committee.getTopics().stream()
        .anyMatch(committeeTopic -> committeeTopic.getDeal().getId().equals(dealId))) {
      return true;
    }
    return false;
  }


  @Transactional
  public ResultListWrapper<CommitteeMeeting> getCommitteeTopicsFromSpecification(
      CommitteeTopicFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("date", "topics.topic", "committeeMemberType.value"));
    Specification<CommitteeMeeting> specification = Specification
        .where(new EntitySpecification<CommitteeMeeting>(getCommitteeTopicSpecification(filter),
            specificationConfig));
    List<CommitteeMeeting> committeeMeetings = committeeMeetingRepository.findAll(specification,
        page).getContent();
    Long count = committeeMeetingRepository.count(specification);
    return new ResultListWrapper<>(count, committeeMeetings);
  }

  private CommitteeTopicSpecification getCommitteeTopicSpecification(
      CommitteeTopicFilterDto filter) {
    List<Parameter> typeFilter = new ArrayList<Parameter>();
    for (ParameterDto param : filter.getCommitteeType()) {
      typeFilter.add(parameterMapper.parameterDtoToParameter(param));
    }
    return new CommitteeTopicSpecification(typeFilter, filter.getStartDate(), filter.getEndDate());
  }

  @Override
  public void saveCommitteeTopics(Set<CommitteeTopicDto> committeeTopicDtos,
      CommitteeMeeting committee) {
    List<CommitteeTopic> topics = new ArrayList<>();
    committee.getTopics().clear();
    if (committeeTopicDtos != null) {
      List<CommitteeFollowUp> committeeFollowUps = new ArrayList<>();
      for (CommitteeTopicDto topicDto : committeeTopicDtos) {
        CommitteeTopic convertedTopic = saveTopic(committee, committeeFollowUps, topicDto);
        topics.add(convertedTopic);
      }
      committee.setTopics(Sets.newHashSet(committeeTopicRepository.saveAll(topics)));
      followUpRepository.saveAll(committeeFollowUps);
    }

  }

  private CommitteeTopic saveTopic(CommitteeMeeting committee,
      List<CommitteeFollowUp> committeeFollowUps, CommitteeTopicDto topicDto) {
    CommitteeTopic convertedTopic = committeeMapper.committeeTopicDtoToCommitteeTopic(topicDto);
    if (topicDto.getDeal() != null) {
      Deal topicDeal = dealRepository.findById(topicDto.getDeal().getId()).orElse(null);
      convertedTopic.setDeal(topicDeal);
    }
    convertedTopic.getCommitteeMeetings().add(committee);
    if (topicDto.getId() == null) {// new topic
      convertedTopic = committeeTopicRepository.save(convertedTopic);
      committeeFollowUps.add(new CommitteeFollowUp(committee, convertedTopic));
    } else { // select an old topic
      if (followUpRepository.findByCommitteTopic_IdAndCommittee_Id(convertedTopic.getId(),
          committee.getId()).isEmpty()) {
        committeeFollowUps.add(new CommitteeFollowUp(committee, convertedTopic));
      }
    }
    convertedTopic.getActionsFollowUp().clear();
    List<ActionFollowUp> actions = new ArrayList<>();
    for (ActionFollowUpDto action : topicDto.getActionsFollowUp()) {
      ActionFollowUp convertedAction = committeeMapper.actionFollowUpDtoToActionFollowUp(action);
      convertedAction.setCommitteeTopic(convertedTopic);
      actions.add(convertedAction);
    }
    convertedTopic.setActionsFollowUp(
        Lists.newArrayList(actionFollowUpRepository.saveAll(actions)));

    convertedTopic.getConditionsFollowUp().clear();
    List<ConditionFollowUp> conditionFollowUps = new ArrayList<>();
    for (ConditionFollowUpDto condition : topicDto.getConditionsFollowUp()) {
      ConditionFollowUp convertedCondition = committeeMapper.conditionFollowUpDtoToConditionFollowUp(
          condition);
      convertedCondition.setCommitteeTopic(convertedTopic);
      conditionFollowUps.add(convertedCondition);
    }
    convertedTopic.setConditionsFollowUp(
        Lists.newArrayList(conditionFollowUpRepository.saveAll(conditionFollowUps)));
    return convertedTopic;
  }
}
