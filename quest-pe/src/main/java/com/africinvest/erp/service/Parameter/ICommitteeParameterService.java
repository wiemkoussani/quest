package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.committee.CommitteeMeetingParameters;
import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;

import java.util.List;

public interface ICommitteeParameterService {
  public CommitteeMeetingParameters getParameters();

  List<ParameterDto> getCommitteeStatusParameter();

  public CommitteeMeetingParameters getCommitteeMeetingParametersByMemberTypeId(Long id);

  List<CommitteeDecisionParameterDto> getCommitteeDecisionParameter();

}
