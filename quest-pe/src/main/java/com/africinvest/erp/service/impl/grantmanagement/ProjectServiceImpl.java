package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.grantmanagement.FinancialPlanMapper;
import com.africinvest.erp.converters.mappers.grantmanagement.InvestmentPlanMapper;
import com.africinvest.erp.converters.mappers.grantmanagement.ProjectMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.ProjectDto;
import com.africinvest.erp.dto.grantmanagement.ProjectFilterDto;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.ProjectRepository;
import com.africinvest.erp.service.grantmanagement.IProjectService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class ProjectServiceImpl implements IProjectService {

  private final List<String> searchFields = new ArrayList<>(
      Arrays.asList(
          "declarationDepositCertificateNumber",
          "sector.value",
          "activity.value",
          "natureOfInvestment.value")
  );

  private final ProjectRepository projectRepository;
  private final GrantRepository grantRepository;
  private final ProjectMapper projectMapper;
  private final FinancialPlanMapper financialPlanMapper;
  private final InvestmentPlanMapper investmentPlanMapper;


  @Override
  public List<ProjectDto> getProjects() {
    List<Project> projects = projectRepository.findAllByOrderByIdDesc();
    List<ProjectDto> projectDtoList = projectMapper.projectListtoProjectDtoList(projects);
    projectDtoList = projectDtoList.stream().map(this::setFinancialAndInvestmentPlans).toList();
    return projectDtoList;
  }

  public List<ProjectDto> getProjectBySpecification(Specification<Project> specification, PageRequest pageRequest) {
    List<Project> projects = projectRepository.findAll(specification, pageRequest).getContent();
    List<ProjectDto> projectDtoList = projectMapper.projectListtoProjectDtoList(projects);
    projectDtoList = projectDtoList.stream().map(this::setFinancialAndInvestmentPlans).toList();
    return projectDtoList;
  }

  @Override
  public List<ProjectDto> getProjectsByPromoter(Long id) {
    List<Project> projects = projectRepository.findByPromoter_Id(id);
    List<ProjectDto> projectDtoList = projectMapper.projectListtoProjectDtoList(projects);
    projectDtoList = projectDtoList.stream().map(this::setFinancialAndInvestmentPlans).toList();
    return projectDtoList;
  }

  @Override
  public ResultListWrapper<ProjectDto> getProjectsPage(ProjectFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<Project> specification = Specification
        .where(new EntitySpecification<>(specificationConfig));
    List<ProjectDto> projectDtoList = getProjectBySpecification(specification, pageRequest);
    Long count = projectRepository.count(specification);
    return new ResultListWrapper<>(count, projectDtoList);
  }

  @Override
  public ResultListWrapper<ProjectDto> getProjectsPageByPromoter(ProjectFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long promoterId) {
    Long count = (long) getProjectsByPromoter(promoterId).size();
    return new ResultListWrapper<>(count, getProjectsByPromoter(promoterId));
  }

  private ProjectDto setFinancialAndInvestmentPlans(ProjectDto projectDto) {
    List<FtiGrant> ftiGrants = grantRepository.findByProject_Id(projectDto.getId());
    FtiGrant lastDateGrant = getGrantWithLastLaunchRequestDateAndInitiationDate(ftiGrants);
    if (lastDateGrant != null) {
      projectDto.setFinancialPlan(financialPlanMapper.financialPlantoFinancialPlanDto(lastDateGrant.getFinancialPlan()));
      projectDto.setInvestmentPlan(investmentPlanMapper.investmentPlantoInvestmentPlanDto(lastDateGrant.getInvestmentPlan()));
    }
    return projectDto;
  }

  private FtiGrant getGrantWithLastLaunchRequestDateAndInitiationDate(List<FtiGrant> ftiGrants) {
    if (ftiGrants == null || ftiGrants.isEmpty()) {
      return null;
    }
    FtiGrant lastDateGrant = ftiGrants.get(0);
    List<Date> lastDates;
    if (!lastDateGrant.getSecondRequestInitiationDays().isEmpty()) {
      lastDates = new ArrayList<>(lastDateGrant.getSecondRequestInitiationDays());
      Date lastDate = lastDates.get(lastDates.size() - 1);
      for (FtiGrant grant : ftiGrants) {
        List<Date> initiationDates = new ArrayList<>(grant.getSecondRequestInitiationDays());
        lastDateGrant = findGrantWithLastDate(initiationDates, lastDate, grant, lastDateGrant);
      }
    } else {
      lastDates = new ArrayList<>(lastDateGrant.getFirstRequestInitiationDays());
      if (lastDates.isEmpty()) {
        return null;
      }
      Date lastDate = lastDates.get(lastDates.size() - 1);
      for (FtiGrant grant : ftiGrants) {
        List<Date> initiationDates = new ArrayList<>(grant.getFirstRequestInitiationDays());
        lastDateGrant = findGrantWithLastDate(initiationDates, lastDate, grant, lastDateGrant);
      }
    }
    return lastDateGrant;
  }

  private FtiGrant findGrantWithLastDate(List<Date> initiationDates, Date lastDate, FtiGrant grant, FtiGrant lastDateGrant) {
    if (!initiationDates.isEmpty()) {
      Date grantDate = initiationDates.get(initiationDates.size() - 1);
      if (initiationDates.get(initiationDates.size() - 1).after(lastDate)) {
        lastDateGrant = grant;
        lastDate = grantDate;
      }
    }
    for (UnlockRequestHistory unlockRequestHistory : grant.getUnlockRequestHistory()) {
      if (unlockRequestHistory.getLaunchDate() != null && unlockRequestHistory.getLaunchDate().after(lastDate)) {
        lastDate = unlockRequestHistory.getLaunchDate();
        lastDateGrant = grant;
      }
    }
    return lastDateGrant;
  }
}
