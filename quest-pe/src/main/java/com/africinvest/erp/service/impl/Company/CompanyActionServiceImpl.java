package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.dto.fund.ActionDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.exception.custom.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.ActionRepository;
import com.africinvest.erp.service.Company.ICompanyActionService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyActionServiceImpl implements ICompanyActionService {

  private final ActionRepository actionRepository;
  private final DealRepository dealRepository;
  private final CompanyRepository companyRepository;
  private final ICompanyService companyService;
  private final AuditUtils auditUtils;
  private final AIUserMapper aiUserMapper;
  private final CompanyMapper companyMapper;

  @Override
  @Transactional
  public List<ActionDto> getActionsByEntity(Long entityId, Integer revisionId,
      boolean... throughDeal){
    Company company = companyService.findCompanyByEntityIdAndRevisionId((throughDeal.length > 0), entityId,
        revisionId);
    if (company != null) {
      List<ActionDto> actions = new ArrayList<ActionDto>();
      for (Action action : getActionsFromRepository(company.getId(), revisionId)) {
        actions.add(companyMapper.actionToActionDto(action));
      }
      return actions;
    } else {
      throw new CompanyNotFoundException("Company could not be null");
    }
  }

  List<Action> getActionsFromRepository(Long entityId, Integer revisionId) {
    if (revisionId == null) {
      return actionRepository.findByCompanyId(entityId);
    } else {
      return companyRepository.findCompanyActionsAtSpecificRevision(entityId, revisionId);
    }
  }
  @Override
  @Transactional
  public List<Action> getRawActionsByEntity(Long entityId, boolean throughDeal) {
    Company company = companyService.findCompanyByEntityIdAndRevisionId(throughDeal, entityId, null);
    if (company == null) throw new CompanyNotFoundException("Company not found for id: " + entityId);
    return getActionsFromRepository(company.getId(), null);
  }


  @Override
  @Transactional
  public List<ActionDto> getDeletedActions(Long entityId, Integer revisionNumber,
      boolean... throughDeal){
    if (entityId != null) {
      List<ActionDto> actionDtos = new ArrayList<>();
      List<Action> actions = companyRepository.getDeletedActions(entityId, revisionNumber);
      for (Action action : actions) {
        actionDtos.add(companyMapper.actionToActionDto(action));
      }
      return actionDtos;
    } else {
      throw new CompanyNotFoundException("Company could not be null");
    }
  }

  @Override
  @Transactional
  public ActionDto saveActionByEntity(Long entityId, ActionDto actionDto, boolean... throughDeal) {
    Company company = extractCompany((throughDeal.length > 0), entityId);
    if (company != null) {
      auditUtils.activateDealAudit(company);
      company.setAuditField(!company.getAuditField());
      Action action = companyMapper.actionDtoToAction(actionDto);
      action.setCompany(company);
      action = actionRepository.save(action);
      action.getOwners().clear();
      for (AIUserDto user : actionDto.getOwners()) {
        action.getOwners().add(aiUserMapper.aiUserDtoToAIUser(user));
      }
      return companyMapper.actionToActionDto(action);
    } else {
      throw new CompanyNotFoundException("Company could not be null");
    }
  }

  @Override
  public void deleteActions(Long id) {
    Action action = actionRepository.findById(id).orElse(null);
    if (action.getCompany() != null) {
      auditUtils.activateDealAudit(action.getCompany());
    }
    actionRepository.deleteById(id);
  }

  @Override
  public ActionDto getActionById(Long Id, Integer revisionNumber) {
    Action action = actionRepository.findRevision(Id, revisionNumber).get().getEntity();
    return companyMapper.actionToActionDto(action);
  }

  private Company extractCompany(boolean fromDeal, Long entityId){
    if (fromDeal) {
      Deal deal = dealRepository.findById(entityId).orElse(null);
      if (deal != null) {
        return deal.getCompany();
      } else {
        throw new DealNotFoundException("Deal could not be null");
      }
    } else {
      return companyRepository.findById(entityId).orElse(null);
    }
  }
}
