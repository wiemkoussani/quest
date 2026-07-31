package com.africinvest.erp.service.committee;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.committee.CommitteeTopicDto;
import com.africinvest.erp.dto.committee.CommitteeTopicFilterDto;
import com.africinvest.erp.dto.committee.CommitteeTopicGridDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;

public interface ICommitteeTopicService {

  ResultListWrapper<CommitteeTopicGridDto> getAllCommitteesTopicGrid(int page, int itemPerPage,
      Long type);


  ResultListWrapper<CommitteeTopicGridDto> getCommitteesTopicGridPage(
      CommitteeTopicFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig);

  List<CommitteeTopicDto> saveCommitteeTopic(CommitteeTopicDto committeeTopicDto,
      Long committeeId);

  void saveCommitteeTopics(Set<CommitteeTopicDto> committeeTopicDtos,
      CommitteeMeeting committee);

  public List<CommitteeTopicDto> getAllTopics();

  List<CommitteeTopicDto> getTopicsByCommitteeId(Long committeeId);

  Boolean checkCommitteeTopicDealExistence(Long committeeId, Long dealId);

}
