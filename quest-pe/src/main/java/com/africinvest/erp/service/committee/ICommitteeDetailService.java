package com.africinvest.erp.service.committee;

import com.africinvest.erp.dto.committee.CommitteeDetailDto;

public interface ICommitteeDetailService {

  public CommitteeDetailDto saveCommitteeDetail(CommitteeDetailDto committeeDetailDto);

  public CommitteeDetailDto getCommitteeDetailById(Long id, Integer revisionId);

}
