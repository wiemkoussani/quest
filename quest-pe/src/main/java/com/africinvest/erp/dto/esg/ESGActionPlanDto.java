package com.africinvest.erp.dto.esg;

import com.africinvest.erp.domain.esg.ESGActionPlanHistory;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.SynonymParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ESGActionPlanDto {

  private String deliverable;

  private String correctiveAction;

  private String comment;

  private CompanyNameDto company;

  private SynonymParameterDto completionIndicator;

  private List<ESGActionPlanHistory> history = new ArrayList<ESGActionPlanHistory>();

  private Long id;

  private ParameterDto standardPerformance;

  private Double progress;

  private Long plannedStartDate;

  private Long plannedCompletionDate;

  private String otherResponsible;

  private List<ParameterDto> responsibles;

  private ParameterDto responsibleCategory;

  private String responsiblesNames;

  private Long reviewDate;

  private ParameterDto severity;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  private String plannedCompletionDateState;

  private LocationDto concernedCountry;

  private String issue;

  private Double resourcesOpEx;

  private Double resourcesCapEx;

  private Integer finding;

  private ActionPlanCategoryParameterDto actionPlanCategory;

  private ParameterDto quarterProgress;

  private Double expectedCost;

  private Long realStartDate;

  private Long realEndDate;

  private String benefitsForCompany;

  private List<AfricinvestEntityDto> responsiblesIdentities;

  private Long permissionLevel = 0L;
}
