package com.africinvest.erp.service.DynamicLink;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.fund.FundDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import java.util.Set;

public interface IFundDynamicLinkService {


  void saveDynamicLinksForContactsAndFund(FundDto fundDto, Fund fund);

  Set<DynamicLinkDto> getFundLinks(Long fundId);
}
