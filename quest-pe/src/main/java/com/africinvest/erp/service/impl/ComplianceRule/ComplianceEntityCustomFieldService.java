package com.africinvest.erp.service.impl.ComplianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceEntityCustomField;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityCustomFieldRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceRuleOperandRepository;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ComplianceEntityCustomFieldService {


  private final ComplianceEntityCustomFieldRepository complianceEntityCustomFieldRepository;

  private final ComplianceRuleOperandRepository complianceRuleOperandRepository;

  private final ComplianceRuleInitializationService ruleInitializationService;

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void deleteComplianceEntityCustomFieldsByCustomFieldId(Collection<Long> ids) {
    List<ComplianceEntityCustomField> fields = complianceEntityCustomFieldRepository.findByCustomFieldIdIn(
        ids);
    complianceRuleOperandRepository.deleteByFieldIdIn(
        fields.stream().map(field -> field.getId()).collect(
            Collectors.toSet()));
    complianceEntityCustomFieldRepository.deleteAll(fields);
  }

  @Transactional
  @Async
  public void saveCustomFormAsComplianceEntityCustomFields(CustomForm customForm) {
    ruleInitializationService.customFormToComplianceEntityCustomFields(customForm);
  }

}
