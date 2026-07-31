package com.africinvest.erp.service.Company;

import com.africinvest.erp.agentic.model.deal.MeetingModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface ICompanyMeetingService {

  public List<MeetingDto> getCompanyMeetings(Long id)
      throws DealNotFoundException, CompanyNotFoundException;

  public List<MeetingModelDTO> getCompanyMeetingsModel(Long id)
          throws DealNotFoundException, CompanyNotFoundException;
  MeetingDto saveMeetingByEntity(Long entityId, MeetingDto meetingDto, AIUser user,
                                 boolean... throughDeal) throws DealNotFoundException, CompanyNotFoundException;

  List<MeetingDto> getMeetingsByEntityAndCategory(Long entityId, Long categoryId,
                                                  Integer revisionId, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException;

  public void deleteMeetings(Long id);

  MeetingDto getMeetingById(Long id, Integer revisionNumber);

  List<MeetingCategoryDto> getCompanyActiveMeetingCategories();

  public ResultListWrapper<MeetingDto> getMeetingsByPage(PageRequest pageRequest, SpecificationConfig specificationConfig);

}
