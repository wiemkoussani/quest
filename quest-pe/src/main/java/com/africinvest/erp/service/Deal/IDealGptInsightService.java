package com.africinvest.erp.service.Deal;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;

public interface IDealGptInsightService {

  String analyseDealUsingGpt(Long dealId, Principal principal) throws JsonProcessingException;
}
