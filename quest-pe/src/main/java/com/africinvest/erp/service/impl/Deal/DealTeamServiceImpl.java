package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealTeam;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.task.ValidationRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.deal.DealTeamDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DealTeamRepository;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.task.ValidationRequestRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.repository.workflow.TeamMemberRepository;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDealTeamService;
import com.africinvest.erp.service.DynamicLink.IDealDynamicLinkService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealTeamServiceImpl implements IDealTeamService {

  private final DealRepository dealRepository;
  private final DealTeamRepository dealTeamRepository;
  private final ValidationRequestRepository validationRequestRepository;
  private final TeamMemberInstanceRepository teamMemberInstanceRepository;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final OfficeRepository officeRepository;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final DealTeamMapper dealTeamMapper;
  private final AIUserMapper aiUserMapper;
  private final FundRepository fundRepository;
  private final CompanyMapper companyMapper;
  private final IDealLifeCycleMailSenderFacadeService iMailSender;
  private final TeamMemberRepository teamMemberRepository;
  private final AIUserRepository aiUserRepository;
  private final IDealDynamicLinkService dealDynamicLinkService;
  private final DynamicDealTeamRepository dynamicDealTeamRepository;


  @Override
  @Transactional
  public DealTeamDto saveDealTeam(Long dealId, DealTeamDto dealTeamDto)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    DealTeam oldDealTeam = deal.getTeam();
    DealTeam oldDealTeamValidators = null;
    if (oldDealTeam != null) {
      oldDealTeamValidators = oldDealTeam.cloneValidators();
    }
    List<ValidationRequest> validationRequests = new ArrayList<>();
    if (deal != null) {
      DealTeam team = dealTeamMapper.dealTeamDtoToDealTeam(dealTeamDto);
      DealTeam savedTeam = dealTeamRepository.save(team);
      deal.setTeam(savedTeam);
      dealRepository.save(deal);
      dealTeamDto.setId(savedTeam.getId());

      // modify validators in dealTeam if the DealTeam Changed
      if (oldDealTeamValidators != null) {
        // team lead
        if (!savedTeam.getTeamLead().equals(oldDealTeamValidators.getTeamLead())) {
          validationRequests.addAll(getUpdatedValidationRequests(deal.getId(), oldDealTeamValidators.getTeamLead(),
              savedTeam.getTeamLead()));
        }

        // compliance officer
        if (!savedTeam.getComplianceOfficer()
            .equals(oldDealTeamValidators.getComplianceOfficer())) {
          validationRequests.addAll(getUpdatedValidationRequests(deal.getId(), oldDealTeamValidators.getComplianceOfficer(),
              savedTeam.getComplianceOfficer()));
        }

        // esg officer
        if (!savedTeam.getEsgOfficer().equals(oldDealTeamValidators.getEsgOfficer())) {
          validationRequests.addAll(getUpdatedValidationRequests(deal.getId(), oldDealTeamValidators.getEsgOfficer(),
              savedTeam.getEsgOfficer()));

        }
        // executive manager
        if (!savedTeam.getExecutiveManager()
            .equals(oldDealTeamValidators.getExecutiveManager())) {
          if (!savedTeam.getExecutiveManager()
              .equals(oldDealTeamValidators.getExecutiveManager())) {
            validationRequests.addAll(getUpdatedValidationRequests(deal.getId(), oldDealTeamValidators.getExecutiveManager(),
                savedTeam.getExecutiveManager()));
          }
        }

        // legal officer
        if (!savedTeam.getLegalOfficer().equals(oldDealTeamValidators.getLegalOfficer())) {
          if (!savedTeam.getLegalOfficer()
              .equals(oldDealTeamValidators.getLegalOfficer())) {
            validationRequests.addAll(getUpdatedValidationRequests(deal.getId(), oldDealTeamValidators.getLegalOfficer(),
                savedTeam.getLegalOfficer()));
          }

        }
        validationRequestRepository.saveAll(validationRequests);
      }
      return dealTeamDto;
    } else {
      throw new DealNotFoundException();
    }

  }

  public List<ValidationRequest> getUpdatedValidationRequests(Long dealId, AIUser oldValidator, AIUser newValidator) {
    List<ValidationRequest> validationRequests = new ArrayList<>();
    List<ValidationRequest> teamLeadValidationRequests = new ArrayList<>();
    teamLeadValidationRequests.addAll(
        validationRequestRepository.findByProcessDealIdAndValidatorAndValidatedIsNull(
            dealId,
            oldValidator));
    for (ValidationRequest validationRequest : teamLeadValidationRequests) {
      validationRequest.setValidator(newValidator);
      validationRequests.add(validationRequest);
    }
    return validationRequests;
  }

  @Override
  @Transactional
  public DealTeamDto getDealTeam(Long dealId) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      return dealTeamMapper.dealTeamToDealTeamDto(deal.getTeam());
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  public boolean teamDefindedValidation(Long dealId) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null && deal.getTeam() != null) {
      return true;
    }
    return false;
  }


  @Override
  @Transactional
  public List<TeamMemberInstanceDto> getDefaultDealTeam(Long officeId) {
    List<TeamMemberInstanceDto> result = new ArrayList<>();
    Office office = officeRepository.findById(officeId).orElse(null);
    if (office != null) {
      result.addAll(
          workflowDefinitionMapper.teamMemberInstanceListToTeamMemberInstanceDtoList(
              office.getDefaultTeamMembers()));
    }
    return result;
  }

  @Override
  @Transactional
  public OfficeDto saveDefaultDealTeam(OfficeDto officeReq) {
    OfficeDto result = null;
    Office office = officeRepository.findById(officeReq.getId()).orElse(null);
    if (office != null) {
      teamMemberInstanceRepository.deleteAll(office.getDefaultTeamMembers());
      List<TeamMemberInstance> teamMemberInstanceList = workflowDefinitionMapper.teamMemberInstanceDtoListToTeamMemberInstanceList(
          officeReq.getDefaultTeamMembers());
      teamMemberInstanceRepository.saveAll(teamMemberInstanceList);
      office.getDefaultTeamMembers().clear();
      office.getDefaultTeamMembers().addAll(teamMemberInstanceList);
      officeRepository.save(office);
      result = dealCompanyParametersMapper.officeToOfficeDto(office);
    }
    return result;
  }

  @Override
  @Transactional
  public Map<String, List<AIUserDto>> getInvestmentDealTeam(Long dealId)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    Map<String, List<AIUserDto>> investmentDealTeam = new HashMap<>();
    for (TeamMemberInstance teamMemberInstance : deal.getDynamicDealTeam().getTeamMembers()) {
      if (teamMemberInstance.getTeamMember().getInvestmentTeamMember()) {
        if (investmentDealTeam.get(teamMemberInstance.getTeamMember().getLabel()) == null) {
          List<AIUserDto> teams = new ArrayList<>();
          teams.add(aiUserMapper.aiUserToSimpleAIUserDto(teamMemberInstance.getConcreteUser()));
          investmentDealTeam.put(teamMemberInstance.getTeamMember().getLabel(), teams);
        } else {
          investmentDealTeam.get(teamMemberInstance.getTeamMember().getLabel())
              .add(aiUserMapper.aiUserToSimpleAIUserDto(teamMemberInstance.getConcreteUser()));
        }
      }
    }
    return investmentDealTeam;
  }

  @Override
  public void notifyDealFundTeam(Long investmentEntityDtoId, Deal deal) {
    Fund fund = fundRepository.findById(investmentEntityDtoId).orElse(null);
    List<String> emails = new ArrayList<>();
    if (fund.getTeam() != null) {
      emails.add(fund.getTeam().getEmail());
      iMailSender.sendEmailCreationDeal(companyMapper.companyToCompanyDto(deal.getCompany()),
          fund.getShortName(),
          emails);
    }
  }

  @Override
  public DynamicDealTeam saveDynamicDealTeam(CompanyDealTeamWrapperDto companyAndDeal, Deal deal) {
    DynamicDealTeam dynamicDealTeamToSave = new DynamicDealTeam();
    List<TeamMemberInstance> teamMemberInstanceList = workflowDefinitionMapper.teamMemberInstanceDtoListToTeamMemberInstanceList(
        companyAndDeal.getTeamMemberInstanceList());
    for (TeamMemberInstance teamMemberInstance : teamMemberInstanceList) {
      TeamMember teamMember = teamMemberRepository.findById(teamMemberInstance.getTeamMember().getId()).orElse(null);
      AIUser aiUser = aiUserRepository.findById(teamMemberInstance.getConcreteUser().getId()).orElse(null);
      teamMemberInstance.setTeamMember(teamMember);
      teamMemberInstance.setConcreteUser(aiUser);
      teamMemberInstance.setDynamicDealTeam(dynamicDealTeamToSave);
    }
    teamMemberInstanceRepository.saveAll(teamMemberInstanceList);
    dynamicDealTeamToSave.addTeamMemberInstances(teamMemberInstanceList);
    dynamicDealTeamToSave.setDeal(deal);
    deal.setDynamicDealTeam(dynamicDealTeamToSave);
    dealDynamicLinkService.saveUserDynamicLinks(teamMemberInstanceList);
    dynamicDealTeamRepository.save(dynamicDealTeamToSave);
    return dynamicDealTeamToSave;
  }

  @Override
  public DynamicDealTeam saveDynamicDealTeamWithoutDynamicLinks(List<TeamMemberInstanceDto> teamMemberInstanceDtos, Deal deal) {
    DynamicDealTeam dynamicDealTeamToSave = new DynamicDealTeam();
    List<TeamMemberInstance> teamMemberInstanceList = workflowDefinitionMapper.teamMemberInstanceDtoListToTeamMemberInstanceList(
        teamMemberInstanceDtos);
    for (TeamMemberInstance teamMemberInstance : teamMemberInstanceList) {
      TeamMember teamMember = teamMemberRepository.findById(teamMemberInstance.getTeamMember().getId()).orElse(null);
      AIUser aiUser = aiUserRepository.findById(teamMemberInstance.getConcreteUser().getId()).orElse(null);
      teamMemberInstance.setTeamMember(teamMember);
      teamMemberInstance.setConcreteUser(aiUser);
      teamMemberInstance.setDynamicDealTeam(dynamicDealTeamToSave);
    }
    teamMemberInstanceRepository.saveAll(teamMemberInstanceList);
    dynamicDealTeamToSave.addTeamMemberInstances(teamMemberInstanceList);
    dynamicDealTeamToSave.setDeal(deal);
    deal.setDynamicDealTeam(dynamicDealTeamToSave);
    dynamicDealTeamRepository.save(dynamicDealTeamToSave);
    return dynamicDealTeamToSave;
  }


}
