package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.dto.deal.HiddenIdentifierDto;
import com.africinvest.erp.dto.deal.HiddenIdentifiersDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.views.CompanyView;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;

public interface ICompanyMetricService {

  List<CompanyMetricResponsibleDto> getResponsiblesByCompanyId(Long companyId);

  @Transactional
  void saveResponsibles(List<CompanyMetricResponsibleDto> companyMetricResponsibleDtoList,
      Long companyId);

  @Transactional
  Boolean verifyExistIdentifier(Long companyId, String identifier, String category);

  List<Period> getAllIdentifiersByCompany(Long companyId, String category);

  HiddenIdentifiersDto getAllHiddenIdentifiersByCompanyAndCategory(Long companyId, String category);

  @Transactional
  Map<String, List<MetricValueDto>> getCompanyEntryMetricsByCompany(Long companyId, String category, MetricFilterDto filter,
      QuestAppTypeEnum modeType);

  List<TemplateDto> getAllTemplatesMetricsByCompanyAndCategory(Long companyId, String category);

  void hideSpreadsheetColumn(Long companyId, String category, MetricIdentifierDto identifierDto);

  @Transactional
  void unHideSpreadsheetColumn(Long companyId, String category, MetricIdentifierDto identifierDto);

  HiddenIdentifierDto isIdentifierHidden(Long companyId, String category, String identifier) throws CompanyNotFoundException;

  Boolean isIdentifierHiddenForModeType(Long companyId, String category, String identifier, QuestAppTypeEnum modeType)
      throws CompanyNotFoundException;

  List<String> getCompanyNamesWithMetrics();
}
