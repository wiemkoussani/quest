package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealTeam;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.exception.DealTeamNotDefinedException;
import com.africinvest.erp.service.Workflow.IWorkflowValidatorService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkflowValidatorServiceImpl implements IWorkflowValidatorService {

  @Transactional
  public List<AIUser> getValidatorsByDealAndRequestedStatus(Deal deal,
      DealStatusEnum requestedStatus)
      throws DealTeamNotDefinedException {
    if (deal.getTeam() == null) {
      throw new DealTeamNotDefinedException();
    }
    List<AIUser> validators = new ArrayList<AIUser>();

    DealTeam team = deal.getTeam();
    switch (requestedStatus) {
      case SCREENING_COMMITTEE:
        validators = getScreeningCommitteValidators(
            deal.getInvestmentTypeParameter().getInvestmentType(), team);
        break;
      case TERM_SHEET:
        validators = getTermSheetValidators(deal.getInvestmentTypeParameter().getInvestmentType(),
            team);
        break;
      case SIGNING:
        validators = getSigningValidators(deal.getInvestmentTypeParameter().getInvestmentType(),
            team);
        break;
      case IN_PORTFOLIO:
        validators = getInPortfolioValidators(deal.getInvestmentTypeParameter().getInvestmentType(),
            team);
        break;
      case EXITED:
        validators = getExitedValidators(deal.getInvestmentTypeParameter().getInvestmentType(),
            team);
        break;
      default:
        break;
    }
    return validators;
  }

  private List<AIUser> getScreeningCommitteValidators(DealTypeEnum investmentType, DealTeam team) {
    List<AIUser> validators = new ArrayList<AIUser>();
    if (investmentType.equals("Initial Investement") || investmentType.equals("Co-Investment")) {
      if (team.getEsgOfficer() != null) {
        validators.add(team.getEsgOfficer());
      }
      if (team.getComplianceOfficer() != null) {
        validators.add(team.getComplianceOfficer());
      }
    }
    return validators;
  }

  private List<AIUser> getTermSheetValidators(DealTypeEnum investmentType, DealTeam team) {
    List<AIUser> validators = new ArrayList<AIUser>();
    if (investmentType.equals("Initial Investement") || investmentType.equals("Co-Investment")) {
      if (team.getTeamLead() != null) {
        validators.add(team.getTeamLead());
      }
      if (team.getLegalOfficer() != null) {
        validators.add(team.getLegalOfficer());
      }
      if (team.getEsgOfficer() != null) {
        validators.add(team.getEsgOfficer());
      }
    } else if (investmentType.equals(DealTypeEnum.CROSSINV)) {
      if (team.getLegalOfficer() != null) {
        validators.add(team.getLegalOfficer());
      }
      if (team.getEsgOfficer() != null) {
        validators.add(team.getEsgOfficer());
      }
    }
    return validators;
  }

  private List<AIUser> getSigningValidators(DealTypeEnum investmentType, DealTeam team) {
    List<AIUser> validators = new ArrayList<AIUser>();
    if (team.getLegalOfficer() != null) {
      validators.add(team.getLegalOfficer());
    }
    if (team.getEsgOfficer() != null) {
      validators.add(team.getEsgOfficer());
    }
    if (team.getComplianceOfficer() != null) {
      validators.add(team.getComplianceOfficer());
    }
    return validators;
  }

  private List<AIUser> getInPortfolioValidators(DealTypeEnum investmentType, DealTeam team) {
    List<AIUser> validators = new ArrayList<AIUser>();
    if (team.getTeamLead() != null) {
      validators.add(team.getTeamLead());
    }
    if (team.getExecutiveManager() != null) {
      validators.add(team.getExecutiveManager());
    }
    if (team.getLegalOfficer() != null) {
      validators.add(team.getLegalOfficer());
    }
    if (team.getComplianceOfficer() != null) {
      validators.add(team.getComplianceOfficer());
    }
    if (team.getEsgOfficer() != null) {
      validators.add(team.getEsgOfficer());
    }
    return validators;
  }

  private List<AIUser> getExitedValidators(DealTypeEnum investmentType, DealTeam team) {
    List<AIUser> validators = new ArrayList<AIUser>();
    if (team.getComplianceOfficer() != null) {
      validators.add(team.getComplianceOfficer());
    }
    if (team.getLegalOfficer() != null) {
      validators.add(team.getLegalOfficer());
    }
    return validators;
  }
}
