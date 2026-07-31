package com.africinvest.erp.service.committee;

import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.committee.CommitteeFollowUpDto;
import com.africinvest.erp.dto.committee.FollowUpFilter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ICommitteeFollowUpService {

  @Transactional
  ResultListWrapper<CommitteeFollowUpDto> getFollowUpsPageFromSpecification(FollowUpFilter filter,
                                                                            PageRequest page,
                                                                            SpecificationConfig specificationConfig, Integer revisionId);

  public void saveCommitteeFollowUp(Long committeeId, CommitteeFollowUpDto followUpDto);

  public ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUps(Long committeeId,
                                                                       Integer revisionId);

  public void deleteFollowUp(Long followUpId);

  ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUpByDealId(Long dealId);

  ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUpByFundId(Long fundId);

  ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUpByCompanyId(Long companyId);

  List<CommitteeFollowUp> getCommitteeFollowUpByCommitteeId(Long committeeId);

  public void sendAlertToOwner(Long followUpId);


}
