package com.africinvest.erp.service.Fund;

import com.africinvest.erp.exception.FundNotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;

public interface ICapitalCallInsightService {

  String analyseCapitalCallAndDistributionsUsingGpt(Long fundId, Principal principal)
      throws JsonProcessingException, FundNotFoundException;
}
