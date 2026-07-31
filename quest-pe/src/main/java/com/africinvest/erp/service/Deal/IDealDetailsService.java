package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.DealDetailsDto;

import java.security.Principal;

public interface IDealDetailsService {
    DealDetailsDto getDealDetails(Long id, Principal principal);

    DealDetailsDto saveDealDetails(DealDetailsDto deal);

}
