package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;

import java.security.Principal;

public interface IMainDealDetailsService {
  public BasicDealDetailsDto getMainDealDetails(Long dealId, Integer revisionId,
                                                Principal principal)
      throws DealNotFoundException, UserNotFoundException;
}
