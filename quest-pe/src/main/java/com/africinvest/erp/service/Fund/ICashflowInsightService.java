package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.ai.AiInsightDTO;

import java.security.Principal;

public interface ICashflowInsightService {

  AiInsightDTO analyseCashflowUsingAi(Long dealId, Long fundId, Principal principal);
}
