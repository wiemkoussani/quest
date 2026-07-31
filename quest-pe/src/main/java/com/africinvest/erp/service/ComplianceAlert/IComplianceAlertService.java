package com.africinvest.erp.service.ComplianceAlert;

import com.africinvest.erp.agentic.model.alert.ComplianceAlertModelDTO;
import com.africinvest.erp.agentic.model.compliance.ComplianceAlertEventModelDTO;
import com.africinvest.erp.agentic.model.compliance.ComplianceRuleEventModelDTO;
import com.africinvest.erp.agentic.model.investor.AlertModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.customRule.ComplianceAlertDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.List;

public interface IComplianceAlertService {

  ComplianceAlertDto saveComplianceAlert(ComplianceAlertDto complianceAlertDto);

  void deleteComplianceAlert(Long id);

  void deleteComplianceAlertByDealId(Long dealId);

  ComplianceAlertDto saveComplianceAlertModel(ComplianceAlertDto complianceAlertDto) ;

  ResultListWrapper<ComplianceAlertDto> getComplianceAlertPage(int page, SpecificationConfig specificationConfig, int itemPerPage,
      AfricinvestEntityEnumType scope, List<Long> monitoringTargets);

  List<AlertModelDTO> getComplianceAlertPageModel(Long investorid) ;

  List<ComplianceAlertEventModelDTO> getComplianceAlertsModel() ;

  List<ComplianceRuleEventModelDTO> getComplianceRuleModel() ;

  ComplianceAlertDto getComplianceAlertByName(String name);

  List<ComplianceAlertModelDTO> getComplianceAlertForModel(AfricinvestEntityEnumType scope, List<Long> monitoringTargets);

  void activateComplianceAlert(Long alertId, boolean activate);

  void startRuleChecking(ComplianceAlert alert);

  void deleteComplianceAlert(Long africinvestEntityId, AfricinvestEntityEnumType scope);

}
