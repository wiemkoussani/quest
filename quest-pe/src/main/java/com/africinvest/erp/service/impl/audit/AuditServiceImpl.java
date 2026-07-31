package com.africinvest.erp.service.impl.audit;

import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.accessRights.ModuleDto;
import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.enumerations.EntityAuditEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Audit.IAuditService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.utils.audit.AuditEntitiesUtils;
import com.africinvest.utils.audit.RevisionConversionUtils;
import com.africinvest.utils.audit.RevisionUtils;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;
import org.springframework.data.history.RevisionMetadata;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements IAuditService {

  private final ActivityMapper activityMapper;
  private final LoanMapper loanMapper;
  private final AIUserRepository userRepository;
  private final RevisionUtils revisionUtils;
  private final RevisionConversionUtils revisionConversionUtils;
  private final AuditEntitiesUtils auditEntitiesUtils;
  private final IDealService dealService;
  private final AlertMapper alertMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final AccessRightsSectionRepository accessRightsSectionRepository;
  private final RevisionMapper revisionMapper ;
  @PersistenceContext
  private EntityManager entityManager;

  public ResultListWrapper<RevisionDto> getRevisionsPage(String entityName, Long id, int page,
      int itemPerPage) {

    Page<Revision> revisionsPage = revisionUtils.getRevisionsPageByEntity(id, page, itemPerPage,
        entityName);
    if (entityName.equals(EntityAuditEnum.DynamicFundTeam.toString())) {
      revisionsPage.get().forEach(revision -> {
        DynamicFundTeam team = (DynamicFundTeam) revision.getEntity();
        team.getTeamMembers().removeIf(teamMember -> !teamMember.isActive());
      });
    }
    if (entityName.equals(EntityAuditEnum.DynamicDealTeam.toString())) {
      revisionsPage.get().forEach(revision -> {
        DynamicDealTeam team = (DynamicDealTeam) revision.getEntity();
        team.getTeamMembers().removeIf(teamMember -> !teamMember.isActive());
      });
    }
    List<RevisionDto> revisionsList = revisionsPage.get()
        .map(r -> revisionConversionUtils.convertToRevision(r, entityName)).collect(Collectors.toList());

    if (EntityAuditEnum.Module.name().equals(entityName)) {
      revisionsList.forEach(revision -> fetchAndSetModuleSubModules(revision));
    }

    return new ResultListWrapper<>(
        revisionsPage.getTotalElements(), revisionsList);
  }
  public ResultListWrapper<RevisionModelDTO> getRevisionsPageByName(String entityName, Long id, int page, int itemPerPage) {

    Page<Revision> revisionsPage = revisionUtils.getRevisionsPageByEntity(id, page, itemPerPage, entityName);

    if (entityName.equals(EntityAuditEnum.DynamicFundTeam.toString())
            || entityName.equals(EntityAuditEnum.DynamicDealTeam.toString())) {
      revisionsPage.get().forEach(revision -> {
        if (revision.getEntity() instanceof DynamicFundTeam team) {
          team.getTeamMembers().removeIf(teamMember -> !teamMember.isActive());
        } else if (revision.getEntity() instanceof DynamicDealTeam team) {
          team.getTeamMembers().removeIf(teamMember -> !teamMember.isActive());
        }
      });
    }

    List<RevisionModelDTO> revisionsList = revisionsPage.get()
            .map(revisionMapper::revisionToRevisionModelDto)
            .collect(Collectors.toList());

    return new ResultListWrapper<>(revisionsPage.getTotalElements(), revisionsList);
  }
  public void fetchAndSetModuleSubModules(RevisionDto revision) {
    ModuleDto module = (ModuleDto) revision.getEntity();
    Set<String> subModules = accessRightsSectionRepository.findByModule(module.getName())
        .stream()
        .sorted(Comparator
            .comparing(AccessRightsSection::isDynamicSection)
            .thenComparingInt(AccessRightsSection::getRankOrder)
        )
        .map(AccessRightsSection::getSectionName)
        .collect(Collectors.toCollection(LinkedHashSet::new));
    module.setSubModuleSet(subModules);
  }


  @Override
  public ResultListWrapper<RevisionDto> getDeletedEntityPage(String entityName, int page,
      int itemPerPage) {
    Page<Revision> revisionsPage = auditEntitiesUtils.getDeletedEntities(page, itemPerPage, entityName);
    if (revisionsPage != null) {
      List<RevisionDto> revisionsList = revisionsPage.get()
          .map(r -> revisionConversionUtils.convertToRevision(r, entityName)).collect(Collectors.toList());
      if (entityName.equals(EntityAuditEnum.Roles.toString())) {
        for (RevisionDto revisionDto : revisionsList) {
          revisionDto.setRevisionType(RevisionMetadata.RevisionType.DELETE);
        }
      }
      return new ResultListWrapper<>(
          revisionsPage.getTotalElements(), revisionsList);
    }
    return new ResultListWrapper<>(
        0L, new ArrayList<>());
  }

  @Override
  public Object getRevision(String entityName, Long entityId, Integer revisionNumber)
      throws Exception {

    return auditEntitiesUtils.getEntityByRevision(entityName, entityId, revisionNumber);
  }

  @Override
  public RevisionDto getDeletedEntity(String entityName, Long entityId) throws Exception {
    RevisionDto dto;
    dto = revisionConversionUtils.convertToRevision(auditEntitiesUtils.getDeletedEntityByRevision(entityName, entityId),
        entityName);
    return dto;
  }


  @Override
  public ResultListWrapper<AlertDto> getEntityAlertsAtSpecificRevision(Long entityId, Integer revisionNumber) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(Alert.class, true, false);
    q.add(
        AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionNumber))
            .computeAggregationInInstanceContext());
    List<Alert> alerts = q.getResultList();
    List<AlertDto> dtos = filterAlertsByEntityId(alerts, entityId);
    Long count = (long) dtos.size();
    return new ResultListWrapper<>(count, dtos);
  }

  private List<AlertDto> filterAlertsByEntityId(List<Alert> alerts, Long entityId) {
    return alerts.stream()
        .filter(alert -> alert.getRelatedTo().stream()
            .anyMatch(africinvestEntity -> africinvestEntity.getId().equals(entityId))
        ).map(alertMapper::alertToAlertDto)
        .collect(Collectors.toList());
  }

  private List getActivitiesAtSpecificRevision(
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(Activity.class, true, false).add(
        AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()).getResultList();
  }

  @Override
  public List getEntityActivitiesAtSpecificRevision(Long entityId,
      Integer revisionId) {
    return filterActivitiesByEntityId(getActivitiesAtSpecificRevision(revisionId), entityId);
  }

  private List<ActivityDto> filterActivitiesByEntityId(List<Activity> activities, Long entityId) {
    return activities.stream()
        .filter(activity -> activity.getRelatedTo().stream()
            .anyMatch(africinvestEntity -> africinvestEntity.getId().equals(entityId))
        ).map(activityMapper::activityToActivityDto)
        .collect(Collectors.toList());
  }

  private List<Activity> filterActivitiesByExtParticipant(List<Activity> activities,
      Long entityId) {
    return activities.stream()
        .filter(activity -> activity.getExtParticipants().stream()
            .anyMatch(africinvestEntity -> africinvestEntity.getId().equals(entityId))
        )
        .collect(Collectors.toList());
  }

  public List<Activity> findActivitiesByExtParticipantsAtSpecificRevision(Long entityId,
      Integer revisionId) {
    return filterActivitiesByExtParticipant(getActivitiesAtSpecificRevision(revisionId), entityId);


  }


  public ResultListWrapper<LoanDto> getLoansPageAtSpecificRevision(Long fundId,
      Integer revisionNumber, int page, int itemPerPage) {
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List<Loan> resultList = auditReader.createQuery().forRevisionsOfEntity(Loan.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionNumber))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
    Long count = (Long) auditReader.createQuery().forRevisionsOfEntity(Loan.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionNumber))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
    List<LoanDto> loanDtos = new ArrayList<>();
    for (Loan loan : resultList) {
      loanDtos.add(loanMapper.loanToLoanDto(loan));
    }
    return new ResultListWrapper<>(count, loanDtos);
  }

  public BasicDealDetailsDto getMainDealDetailsAtSpecificRevision(Long dealId, Integer revisionId,
      Principal principal)
      throws DealNotFoundException, UserNotFoundException {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    if (principal == null) {
      throw new UserNotFoundException();
    }
    AIUser user = userRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    return dealOverviewMapper.dealToBasicDealDetailsDto(deal);
  }

  public List<ActivityFundRaisingDto> findFundRaisingActivitiesAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List activities = auditReader.createQuery()
        .forRevisionsOfEntity(Activity.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fundRaising").eq(true)))
        .getResultList();
    List<ActivityFundRaisingDto> activityDtos = new ArrayList<>();
    for (Object activity : activities) {
      for (AfricinvestEntitySummary africinvestEntity : ((Activity) activity).getRelatedTo()) {
        if (africinvestEntity.getId().equals(fundId)) {
          activityDtos.add(activityMapper.activityToActivityFundRaisingDto(((Activity) activity)));
          break;
        }
      }
    }
    return activityDtos;
  }
}

