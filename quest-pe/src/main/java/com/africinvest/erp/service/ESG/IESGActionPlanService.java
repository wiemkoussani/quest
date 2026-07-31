package com.africinvest.erp.service.ESG;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.esg.ActionPlanStatDto;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.dto.esg.ESGActionPlanFilterDto;
import com.africinvest.erp.dto.esg.ESGActionPlanParametersDto;
import com.africinvest.erp.dto.esg.ESGActionPlanReportingFilterDto;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import java.text.ParseException;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IESGActionPlanService {

  public ResultListWrapper<ESGActionPlanDto> getActionPlans(int pageNumber, int itemPerPage,
      String sortParam);


  void updateFinding();

  @Transactional
  ESGActionPlanDto getEsgActionPlan(Long EsgActionPlanId, Integer revisionNumber)
      throws FundRaisingNotFoundException;

  public void deleteActionPlan(Long id);

  public ResultListWrapper<ESGActionPlanDto> getFilteredESGActionPlan(ESGActionPlanFilterDto filter,
      int pageNumber,
      int itemPerPage);

  public ESGActionPlanParametersDto getActionPlanParameters();

  ResultListWrapper<ESGActionPlanDto> getActionPlanPage(ESGActionPlanFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig, Integer revisionId);

  public List<ActionPlanStatDto> getActionPlanStat(ESGActionPlanReportingFilterDto year)
      throws ParseException;

}
