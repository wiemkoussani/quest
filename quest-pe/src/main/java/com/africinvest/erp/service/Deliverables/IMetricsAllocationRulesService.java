package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import java.util.List;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;

public interface IMetricsAllocationRulesService {

  @Transactional
  @Async
  void applyTemplateAllocationRulesToAllCompanies(Parameter categoryParam, AIUser user);

  List<TemplateDto> applyTemplateAllocationRules(Company company, Parameter categoryParam);

  List<TemplateDto> applyTemplateAllocationRules(Company company);
}
