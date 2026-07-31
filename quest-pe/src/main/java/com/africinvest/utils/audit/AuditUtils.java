package com.africinvest.utils.audit;

import com.africinvest.erp.converters.mappers.FundCashflowMapper;
import com.africinvest.erp.converters.mappers.ProfileMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.workflow.TeamDefinitionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditUtils {

  final StakeholderRepository stakeholderRepository;
  final TeamDefinitionRepository teamDefinitionRepository;
  final ProfileMapper profileMapper;
  final FundCashflowMapper fundCashflowMapper;
  private final ContactRepository contactRepository;
  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final FundRaisingRepository fundRaisingRepository;
  private final DealRepository dealRepository;
  private final FundRepository fundRepository;
  private final CompanyRepository companyRepository;

  public void activateAudit(List<AfricinvestEntityDto> africinvestEntityDtos,
      List<ContactNameDto> externalParticipants, Boolean fundRaising) {
    for (AfricinvestEntityDto africinvestEntity : africinvestEntityDtos) {
      if (africinvestEntity.getType() == AfricinvestEntityEnumType.CONTACT) {
        if (africinvestEntity.getCategory() == AfricinvestEntityCategoryEnum.INVESTOR) {
          Investor investor = investorRepository.findByInvestorEntityId(africinvestEntity.getId());
          investor.setAuditField(!investor.getAuditField());
          investorRepository.save(investor);
        }
        Contact contact = contactRepository.findById(africinvestEntity.getId()).orElse(null);
        contact.setAuditRelated(!contact.getAuditRelated());
        contactRepository.save(contact);
      } else if (africinvestEntity.getType() == AfricinvestEntityEnumType.FUND) {
        Fund fund = fundRepository.findById(africinvestEntity.getId()).orElse(null);
        fund.setAuditField(!fund.isAuditField());
        fundRepository.save(fund);
      } else if (africinvestEntity.getType() == AfricinvestEntityEnumType.INVESTOR) {
        Investor investor = investorRepository.findById(africinvestEntity.getId()).orElse(null);
        investor.setAuditField(!investor.getAuditField());
        investorRepository.save(investor);
      } else if (africinvestEntity.getType() == AfricinvestEntityEnumType.VEHICLE) {
        InvestorVehicle investorVehicle = investorVehicleRepository.findById(africinvestEntity.getId()).orElse(null);
        investorVehicle.setAuditField(!investorVehicle.getAuditField());
        investorVehicleRepository.save(investorVehicle);
      } else if (africinvestEntity.getType() == AfricinvestEntityEnumType.COMPANY) {
        if (africinvestEntity.getCategory() == AfricinvestEntityCategoryEnum.INVESTOR) {
          Investor investor = investorRepository.findByInvestorEntityId(africinvestEntity.getId());
          if (investor != null) {
            investor.setAuditField(!investor.getAuditField());
            investorRepository.save(investor);
          } else {
            Company company = companyRepository.findById(africinvestEntity.getId()).orElse(null);
            company.setAuditField(!company.getAuditField());
            companyRepository.save(company);
          }
        } else if (africinvestEntity.getCategory() == AfricinvestEntityCategoryEnum.DEAL) {
          List<Deal> deals = dealRepository.findByCompanyId(africinvestEntity.getId());
          for (Deal deal : deals) {
            deal.setAuditField(!deal.isAuditField());
            dealRepository.save(deal);
          }
        } else {
          Company company = companyRepository.findById(africinvestEntity.getId()).orElse(null);
          company.setAuditField(!company.getAuditField());
          companyRepository.save(company);
        }

      }
      if (fundRaising != null && fundRaising) {
        List<FundRaising> fundRaisings = fundRaisingRepository.findByFundNameId(
            africinvestEntity.getId());
        fundRaisings.forEach(raising -> {
          raising.setAuditRelated(!raising.getAuditRelated());
          fundRaisingRepository.save(raising);
        });
      }
    }
    if (externalParticipants != null) {
      for (ContactNameDto contactNameDto : externalParticipants) {
        Contact contact = contactRepository.findById(contactNameDto.getId()).orElse(null);
        contact.setAuditRelated(!contact.getAuditRelated());
        contactRepository.save(contact);
      }
    }
  }

  public List getFundDefinitionsAtSpecificRevision(Pageable pageable) {
    List<Revision> revisions = new ArrayList<>();
    Page<TeamDefinition> teamDefinitions = teamDefinitionRepository.findAllByRelatedToOrderByCreationDateDesc(
        TeamDefinitionMembershipEnum.FUND, pageable);
    teamDefinitions.stream().map(teamDefinition -> revisions.add(
            teamDefinitionRepository.findLastChangeRevision(teamDefinition.getId()).get()))
        .collect(Collectors.toList());
    return revisions;
  }

  public List getWorkflowDefinitionsAtSpecificRevision(Long customWorkflowId, Pageable pageable) {
    List<Revision> revisions = new ArrayList<>();
    Page<TeamDefinition> teamDefinitions = teamDefinitionRepository.findAllByRelatedToOrderByCreationDateDesc(
        TeamDefinitionMembershipEnum.WORKFLOW, pageable);
    teamDefinitions.stream().map(teamDefinition -> revisions.add(
            teamDefinitionRepository.findLastChangeRevision(teamDefinition.getId()).get()))
        .collect(Collectors.toList());
    return revisions;
  }

  public void activateDealAudit(Deal deal) {
    deal.setAuditField(!deal.isAuditField());
    dealRepository.save(deal);
  }

  public void activateDealAudit(Company company) {
    List<Deal> deals = dealRepository.findByCompanyId(company.getId());
    for (Deal deal : deals) {
      deal.setAuditField(!deal.isAuditField());
      dealRepository.save(deal);
    }
  }
}
