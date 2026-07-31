package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

public interface ISpreadsheetService {

  boolean addIdentifier(Long companyId, String category, Period identifier) throws CompanyNotFoundException;

  @Transactional
  void addTemplate(Long companyId, String categoryLabel, Template template);


  List<Period> getSpreadsheetIdentifiersByCompanyAndCategoryOpt(Long companyId, String category, QuestAppTypeEnum modeType);

  void updateIdentifier(Long companyId, String category, Period identifier, String oldIdentifier);

  Map<String, Set<String>> getDisabledIdentifiersByCompanyAndCategory(Long companyId, String categoryLabel);

  void enableDisableIdentifierByCompanyAndCategory(Long companyId, String categoryLabel, String identifier);

  boolean isDisabledIdentifier(String categoryLabel, Long company, String identifier);
}
