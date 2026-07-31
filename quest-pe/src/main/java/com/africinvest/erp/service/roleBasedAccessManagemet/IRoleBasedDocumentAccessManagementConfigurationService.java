package com.africinvest.erp.service.roleBasedAccessManagemet;

import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;

public interface IRoleBasedDocumentAccessManagementConfigurationService {

  FundDocumentAccessConfigDto saveFundDocumentAccessConfig(Long fundId,
      FundDocumentAccessConfigDto fundDocumentAccessConfigDto);

  FundDocumentAccessConfigDto getFundDocumentAccessConfig(Long fundId, Integer revisionId);

  FundDocumentAccessConfigDto saveDealDocumentAccessConfig(Long dealId,
      FundDocumentAccessConfigDto fundDocumentAccessConfigDto);

  FundDocumentAccessConfigDto getDealDocumentAccessConfig(Long dealId, Integer revisionId);

}
