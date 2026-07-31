package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.FtiGrantDto;
import com.africinvest.erp.dto.grantmanagement.FtiGrantFilterDto;
import com.africinvest.erp.dto.grantmanagement.GrantDatesDto;
import com.africinvest.erp.dto.grantmanagement.UnlockRequestHistoryDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public interface IFtiGrantService {
  List<FtiGrantDto> getFtiGrants();

  List<FtiGrantDto> getFtiGrantsByPromoter(Long id);

  List<UnlockRequestHistoryDto> getFtiGrantsUnlockRequests(Long id);

  GrantDatesDto getFtiGrantsDates(Long id);

  ResultListWrapper<FtiGrantDto> getFtiGrantsPage(FtiGrantFilterDto filter, PageRequest pageRequest,
                                                  SpecificationConfig specificationConfig);

  ResultListWrapper<FtiGrantDto> getFtiGrantsPageByPromoter(FtiGrantFilterDto filter, PageRequest pageRequest,
                                                            SpecificationConfig specificationConfig, Long promoterId);

  List<FtiGrantDto> getFtiGrantsByProject(Long id);


  List<FtiGrantDto> getByStatus(GrantStatusEnum status);

  FtiGrantDto getByUnlockRequestHistory(Long id);

  ResultListWrapper<FtiGrantDto> getFtiGrantsPageByProject(FtiGrantFilterDto filter, PageRequest pageRequest,
                                                           SpecificationConfig specificationConfig, Long projectId);

  Optional<FtiGrant> getExistingGrantIfExist(String filePath, GrantStatusEnum status);


  FtiGrantDto getGrantById(Long id);

  GrantTypeEnum getBenefitName(String filePath, GrantStatusEnum status);

  GrantTypeEnum getGrantType(String filePath, GrantStatusEnum status);
}
