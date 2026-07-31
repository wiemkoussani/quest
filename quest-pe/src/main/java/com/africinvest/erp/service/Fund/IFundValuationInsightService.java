package com.africinvest.erp.service.Fund;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;

public interface IFundValuationInsightService {

  String generateFundValuationInsight(Long fundId, Principal principal) throws JsonProcessingException;

}
