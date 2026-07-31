package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public interface CommitteeMeetingRepositoryCustom {

  public ResultListWrapper<CommitteeMeeting> findCommitteeCustom(Long dealId, List<Long> types,
      Date date, List<Long> locations, List<Long> userIds, Pageable pageable, boolean isPageable);

  List<CommitteeMeeting> findCompanyCommitteAtSpecificRevision(
      Long companyId, Integer revisionId, PageRequest pageRequest);

  Page<Object[]> findMemberShipByMemberTypeIdAtSpecificRevision(Long memberTypeId, int page,
      int itemPerPage);


  Page<CommitteeFollowUp> findCommitteFollowUpByCommitteeIdAtSpecificRevision(Long id,
      Integer revisionId, PageRequest pageRequest);

  Page getRemovedCommittees(int page, int itemPerPage);
}
