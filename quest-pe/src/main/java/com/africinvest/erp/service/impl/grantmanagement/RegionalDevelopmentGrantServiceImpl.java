package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.grantmanagement.RegionalDevelopmentGrantMapper;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.grantManagement.InfrastructureExpenses;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.grantManagement.RegionalDevelopmentGrant;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.grantmanagement.RegionalDevelopmentGrantDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.grantmanagement.InfrastructureExpensesRepository;
import com.africinvest.erp.repository.grantmanagement.ProjectRepository;
import com.africinvest.erp.repository.grantmanagement.RegionalDevelopmentGrantRepository;
import com.africinvest.erp.service.grantmanagement.IInfrastructureExpensesService;
import com.africinvest.erp.service.grantmanagement.IRegionalDevelopmentGrantService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Service
@AllArgsConstructor
public class RegionalDevelopmentGrantServiceImpl implements IRegionalDevelopmentGrantService {

  private final RegionalDevelopmentGrantRepository regionalDevelopmentGrantRepository;
  private final RegionalDevelopmentGrantMapper regionalDevelopmentGrantMapper;
  private final InfrastructureExpensesRepository infrastructureExpensesRepository;
  private final IInfrastructureExpensesService infrastructureExpensesService;
  private final ProjectRepository projectRepository;
  private final ContactRepository contactRepository;

  @Transactional
  @Override
  public RegionalDevelopmentGrantDto saveInfrastructureExpensesGrant(RegionalDevelopmentGrantDto regionalDevelopmentGrantDto) {
    RegionalDevelopmentGrantDto newInfrastructureGrantDto = null;
    if (regionalDevelopmentGrantDto.getProject() != null && !checkForExistingInfrastructureExpensesByProjectId(
        regionalDevelopmentGrantDto.getProject().getId()) && checkForInfrastructureRight(regionalDevelopmentGrantDto)) {
      RegionalDevelopmentGrant regionalDevelopmentGrant = regionalDevelopmentGrantMapper.regionalDevelopmentGrantDtotoRegionalDevelopmentGrant(
          regionalDevelopmentGrantDto);
      this.updateRegionalDevelopmentGrantInfrastructureRight(regionalDevelopmentGrant, true);
      regionalDevelopmentGrant.setUnlockRequestHistory(new HashSet<>());
      InfrastructureExpenses infrastructureExpenses = saveInfrastructureExpenses(regionalDevelopmentGrant);
      RegionalDevelopmentGrant newInfrastructureGrant = saveRegionalDevelopmentGrant(infrastructureExpenses, regionalDevelopmentGrant);
      newInfrastructureGrantDto = regionalDevelopmentGrantMapper.regionalDevelopmentGranttoRegionalDevelopmentGrantDto(
          newInfrastructureGrant);
    }
    return newInfrastructureGrantDto;
  }

  public boolean checkForExistingInfrastructureExpensesByProjectId(Long projectId) {
    boolean infrastructureExpenseExists = false;
    if (projectId != null) {
      infrastructureExpenseExists = regionalDevelopmentGrantRepository.existsByBenefitNameAndProjectId(
          GrantTypeEnum.INFRASTRUCTURE_EXPENSES, projectId);
    }
    return infrastructureExpenseExists;
  }

  public boolean checkForExistingInfrastructureExpensesByGrantId(Long id) {
    RegionalDevelopmentGrant regionalDevelopmentGrant = findById(id);
    Long projectId = regionalDevelopmentGrant.getProject() == null ? null : regionalDevelopmentGrant.getProject().getId();
    return checkForExistingInfrastructureExpensesByProjectId(projectId);
  }

  public boolean checkForInfrastructureRightByGrantId(Long id) {
    RegionalDevelopmentGrant grant = findById(id);
    return grant != null && grant.getHasInfrastructureRight() != null && grant.getHasInfrastructureRight();
  }

  public boolean checkForInfrastructureRight(RegionalDevelopmentGrantDto regionalDevelopmentGrantDto) {
    return regionalDevelopmentGrantDto.getHasInfrastructureRight() != null && regionalDevelopmentGrantDto.getHasInfrastructureRight();
  }

  @Override
  public RegionalDevelopmentGrantDto updateInfrastructureExpensesGrant(RegionalDevelopmentGrantDto dto) {
    RegionalDevelopmentGrant regionalDevelopmentGrant = regionalDevelopmentGrantRepository.getReferenceById(dto.getId());
    regionalDevelopmentGrant.setInvestmentAmount(dto.getInvestmentAmount());
    regionalDevelopmentGrant.setBenefitPercentage(dto.getBenefitPercentage());
    regionalDevelopmentGrant.setPremiumToBeVerified(dto.getPremiumToBeVerified());
    infrastructureExpensesService.updateInfraStructureExpenses(dto.getInfrastructureExpenses());
    regionalDevelopmentGrant = regionalDevelopmentGrantRepository.save(regionalDevelopmentGrant);
    return regionalDevelopmentGrantMapper.regionalDevelopmentGranttoRegionalDevelopmentGrantDto(regionalDevelopmentGrant);
  }

  @Override
  public boolean updateRegionalDevelopmentGrantInfrastructureRight(Long grantId, RegionalDevelopmentGrantDto dto) {
    RegionalDevelopmentGrant regionalDevelopmentGrant = findById(grantId);
    this.updateRegionalDevelopmentGrantInfrastructureRight(regionalDevelopmentGrant, dto.getHasInfrastructureRight());
    return regionalDevelopmentGrant.getHasInfrastructureRight();
  }

  private void updateRegionalDevelopmentGrantInfrastructureRight(RegionalDevelopmentGrant regionalDevelopmentGrant,
      boolean hasInfrastructureRight) {
    RegionalDevelopmentGrant grant = regionalDevelopmentGrantRepository.getReferenceById(regionalDevelopmentGrant.getId());
    grant.setHasInfrastructureRight(hasInfrastructureRight);
    regionalDevelopmentGrantRepository.save(grant);
  }

  @Override
  public RegionalDevelopmentGrantDto getGrantById(Long id) {
    RegionalDevelopmentGrant grant = findById(id);
    return regionalDevelopmentGrantMapper.regionalDevelopmentGranttoRegionalDevelopmentGrantDto(grant);
  }

  //create new infrastructure expenses for the new regional development grant and maintain the old one that's why the id is set to null
  public InfrastructureExpenses saveInfrastructureExpenses(RegionalDevelopmentGrant regionalDevelopmentGrant) {

    InfrastructureExpenses infrastructureExpenses = regionalDevelopmentGrant.getInfrastructureExpenses();
    infrastructureExpenses.setId(null);
    return infrastructureExpensesRepository.save(infrastructureExpenses);
  }

  public RegionalDevelopmentGrant findById(Long id) {
    return regionalDevelopmentGrantRepository.findById(id).orElse(null);
  }

  private RegionalDevelopmentGrant saveRegionalDevelopmentGrant(InfrastructureExpenses infrastructureExpenses,
      RegionalDevelopmentGrant regionalDevelopmentGrant) {

    setPromoterAndProject(regionalDevelopmentGrant);
    regionalDevelopmentGrant.setBenefitName(GrantTypeEnum.INFRASTRUCTURE_EXPENSES);
    Date currentDate = new Date();
    Set<Date> dates = new HashSet<>();
    dates.add(currentDate);
    regionalDevelopmentGrant.setFirstRequestInitiationDays(dates);
    Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
    regionalDevelopmentGrant.setUnlockRequestHistory(unlockRequestHistorySet);
    RegionalDevelopmentGrant newRegionalDevelopmentGrant = new RegionalDevelopmentGrant(regionalDevelopmentGrant, infrastructureExpenses);

    return regionalDevelopmentGrantRepository.save(newRegionalDevelopmentGrant);
  }

  private Project getProjectByGrant(RegionalDevelopmentGrant regionalDevelopmentGrant) {
    return projectRepository.findById(regionalDevelopmentGrant.getProject().getId()).orElse(null);
  }

  private Contact getContactByGrant(RegionalDevelopmentGrant regionalDevelopmentGrant) {
    return contactRepository.findById(regionalDevelopmentGrant.getPromoter().getId()).orElse(null);
  }

  private void setPromoterAndProject(RegionalDevelopmentGrant regionalDevelopmentGrant) {
    Project project = getProjectByGrant(regionalDevelopmentGrant);
    if (project != null) {
      regionalDevelopmentGrant.setProject(project);
    }
    Contact promoter = getContactByGrant(regionalDevelopmentGrant);
    if (promoter != null) {
      regionalDevelopmentGrant.setPromoter(promoter);
    }
  }
}