package com.africinvest.erp.service.FollowUp;

import com.africinvest.erp.agentic.model.followUp.FollowUpModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IFollowUpService {

  ResultListWrapper<FollowUpDto> getFollowUpPage(Long relatedToId, Long activityId, SpecificationConfig specificationConfig,
                                                 PageRequest page);

  List<FollowUpModelDTO> getFollowUpsForModel(Long relatedToId);

  FollowUpDto saveFollowUp(FollowUpDto followUpDto);

  void deleteFollowUp(Long followUpId);

  List<com.africinvest.erp.agentic.model.investor.FollowUpModelDTO> getFollowUpPageModel(Long id) ;

  void deleteFollowUpByActivityId(Long activityId);
}
