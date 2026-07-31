package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.agentic.model.investor.OptionModelDTO;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.esg.ActionPlanCategoryParameterDto;
import com.africinvest.erp.dto.parameter.*;
import com.africinvest.erp.dto.receivable.ReceivableTypeParamDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.dto.workflow.PipelineStatusGroupedByWorkflowDto;
import com.africinvest.erp.dto.workflow.RoleTitleByUsedWorkflowDto;
import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public interface IParameterService {


  List<OrderedParameterDto> getOrderedCollectionByType(ParameterTypeEnum paramType);

  List<InvestmentTypeDto> getInvestmentTypes();

  List<OptionModelDTO> getParametersByType(ParameterTypeEnum type) ;

  List<String> getInvestorParameters(ParameterTypeEnum type) ;

  List<ActionPlanCategoryParameterDto> getActionPlanCategories();

  ParameterDto getMaximumHoursWorkingperDay();

  public List<RegionDto> getRegions();

  public void loadInvestorCategoryParameters(
          Map<String, ParameterDto> valueToParam,
          List<String> allCategoryValues) ;


  public List<SectorDto> getSectors();

  public List<FinancialTypeDto> getFinancialType();


  public List<SynonymParameterDto> getCompletionIndicator();


  public List<CurrencyDto> getCurrencies();


  public List<InvestementCashflowTypeDto> getInvestementCashflowType(String type);


  public List<PipelineStatusGroupedByWorkflowDto> getAllUsedPipelineStatusGroupByWorkflowDefinition();

  List<RoleTitleByUsedWorkflowDto> getAllUsedRoleTitles();


  List<OverviewFieldsDto> getDealOverviewFieldsByWorkflowAndStatus(Long workflowDefinitionId,
      String statusLabel);

  public List<ReceivableTypeParamDto> getPayableType();

  public List<ReceivableTypeParamDto> getReceivableTypeParams();

  ParameterDto getMaxHoursWorking();

  List<DefaultParameterConfigurationDto> getDefaultParametersconfiguration();

  public CurrencyDto getDefaultCurrency();

  public FieldsConfigurationDto getFieldsConfigurationByKey(FieldsConfigurationEnum key);

  void deleteOverviewField(List<OverviewFields> fields);

  void deleteRelatedOverviewFields(ConfigurableOverviewFieldsEnum configurableOverviewFieldsEnum, List<Long> ids);

  List<BidirectionalRelationParameterDto> getBidirectionalRelationParameters();


    List<SubsidiaryParmeterDto> getSubsidiaryParamaters();
}
