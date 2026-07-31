package com.africinvest.erp.service.impl.shareholding;

import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.COMPANY;
import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.Capitalization;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.shareholding.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.shareholding.AddNewShareholderDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto2;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.ShareholderAlreadyExistException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CapTableRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.shareholding.*;
import com.africinvest.erp.service.shareholding.IShareholdingEventService;
import com.africinvest.erp.service.shareholding.IShareholdingService;
import com.africinvest.erp.service.shareholding.IShareholdingShareholdersService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShareholdingShareholdersServiceImpl implements IShareholdingShareholdersService {

  public static final int SHARE_PERCENTAGE_MULTIPLIER = 100;

  private final CompanyRepository companyRepository;
  private final ShareholderRepository shareholderRepository;
  private final ShareholdingEventRepository shareholdingEventRepository;
  private final ShareholdingRecordRepository shareholdingRecordRepository;
  private final ShareholdingSimpleParameterRepository shareholdingSimpleParameterRepository;
  private final ShareholdingCapitalIncreaseParameterRepository
      shareholdingCapitalIncreaseParameterRepository;
  private final AuditUtils auditUtils;
  private final ShareholdingUtilsService shareholdingUtilsService;
  private final SPVRepository spvRepository;
  private final com.africinvest.erp.repository.company.CapitalizationRepository
      CapitalizationRepository;
  private final CapTableRepository capTableRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final IShareholdingService shareholdingService;
  private final DynamicLinkRepository dynamicLinkRepo;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Lazy
  @Autowired
  private IShareholdingEventService shareholdingEventService;

  @Override
  @Transactional
  public void saveShareholder(
      Long entityId,
      AddNewShareholderDto addNewShareholderReq,
      AfricinvestEntityEnumType entityType,
      String name)
      throws DealNotFoundException, CompanyNotFoundException, ShareholderAlreadyExistException {
    ShareholdingEntity entity = shareholdingUtilsService.getEntity(entityId, 0, entityType);
    if (entity.getSummary().getType() == COMPANY) {
      Company company = (Company) entity;
      company.setAuditField(!company.getAuditField());

      Company savedCompany = companyRepository.save(company);
      auditUtils.activateDealAudit((Company) entity);
      DynamicLink savedDynamicLink =
          dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkType(
              entityId,
              savedCompany.getId(),
              LinkTypeEnum.COMPANY_SHAREHOLDER.getParentLinkType().getLabelKey());
      if (savedDynamicLink == null) {
        Optional<AfricinvestEntitySummary> entitySummaryOptional =
            africinvestEntitySummaryRepository.findById(
                addNewShareholderReq.getShareholder().getShareholderInfo().getId());
        if (entitySummaryOptional.isPresent()) {
          DynamicLink dynamicLink =
              new DynamicLink(
                  entitySummaryOptional.get(),
                  LinkTypeEnum.COMPANY_SHAREHOLDER.getParentLinkType().getLabelKey(),
                  LinkTypeEnum.COMPANY_SHAREHOLDER.getLabelKey(),
                  entity.getSummary().getName(),
                  entity.getSummary().getType(),
                  "DEALSHARHOLDER");
          dynamicLinkRepo.save(dynamicLink);
        }
      }
    }
    addShareholder(entity, addNewShareholderReq, name);
  }

  @Override
  @Transactional
  public ShareholdingTableDto deleteShareholder(
      Long entityId, Long shareholderToRemoveId, AfricinvestEntityEnumType entityType, String name)
      throws DealNotFoundException, CompanyNotFoundException {

    Shareholder shareholderToRemove =
        shareholderRepository.findById(shareholderToRemoveId).orElse(null);
    removeShareholderRecords(shareholderToRemove);

    ShareholdingEntity entity = shareholdingUtilsService.getEntity(entityId, 0, entityType);
    Integer numberofshareholders = 0;
    if (entityType == COMPANY) {
      Company company = (Company) entity;
      company.setAuditField(!company.getAuditField());
      auditUtils.activateDealAudit((Company) entity);
      numberofshareholders =
          shareholderRepository
              .findAllShareholdersByCompanyAndCaptableName(
                  (Company) entity, shareholderToRemove.getCapTable().getName())
              .size();
    } else if (entityType == AfricinvestEntityEnumType.SPV) {
      numberofshareholders = shareholderRepository.findAllShareholdersBySpv((SPV) entity).size();
    }
    updatePrePriceShare(
        shareholdingEventService.getAllShareholdingEventsByEntityAndCaptableName(
            entity, null, name));
    shareholdingRecordRepository.deleteAll(shareholderToRemove.getShareholdingRecords());
    shareholderRepository.deleteById(shareholderToRemoveId);
    if (entity.getShareholders(name).isEmpty()) {
      shareholdingEventRepository.deleteAll(
          entity.getShareholdingEvents(shareholderToRemove.getCapTable().getName()));
    }
    ShareholdingTableDto result =
        shareholdingService.getEntityShareholding(entityId, null, entityType, false, name);
    ShareholderDto2 toBeRemovedFromResult = null;
    for (ShareholderDto2 shareholderDto2 : result.getShareholders()) {
      if (shareholderDto2.getId().equals(shareholderToRemove.getId())) {
        toBeRemovedFromResult = shareholderDto2;
        break;
      }
    }
    if (numberofshareholders == 1) {
      if (entityType == COMPANY) {
        // last shareholder
        for (ShareholdingEvent shareholdingEvent :
            shareholderToRemove.getCapTable().getShareholdingEvents()) {
          shareholdingEventService.deleteEvent(
              entityId, shareholdingEvent.getId(), entityType, name);
        }
      } else if (entityType == AfricinvestEntityEnumType.SPV) {
        for (ShareholdingEvent shareholdingEvent :
            shareholderToRemove.getSpv().getShareholdingEvents("spv")) {
          shareholdingEventService.deleteEvent(
              entityId, shareholdingEvent.getId(), entityType, name);
        }
      }
    }

    result.getShareholders().remove(toBeRemovedFromResult);
    return result;
  }

  public void removeShareholderRecords(Shareholder shareholderToRemove) {
    for (ShareholdingRecord recordToRemove : shareholderToRemove.getShareholdingRecords()) {
      for (ShareholdingRecord evRecord :
          recordToRemove.getShareholdingEvent().getShareholdingRecords()) {
        if (recordToRemove.getId().equals(evRecord.getId())) {
          recordToRemove.getShareholdingEvent().getShareholdingRecords().remove(evRecord);
          if (recordToRemove.getNumberOfShares() != null) {
            recordToRemove
                .getShareholdingEvent()
                .setTotalShares(
                    recordToRemove.getShareholdingEvent().getTotalShares()
                        - recordToRemove.getNumberOfShares());
            recordToRemove
                .getShareholdingEvent()
                .getShareholdingStat()
                .setPostTotalShares(
                    recordToRemove.getShareholdingEvent().getShareholdingStat().getPostTotalShares()
                        - recordToRemove.getNumberOfShares());
            if (recordToRemove.getShareholdingEvent().getShareholdingStat().getPreTotalShares()
                != null) {
              recordToRemove
                  .getShareholdingEvent()
                  .getShareholdingStat()
                  .setPreTotalShares(
                      recordToRemove
                          .getShareholdingEvent()
                          .getShareholdingStat()
                          .getPreTotalShares()
                          - recordToRemove.getNumberOfShares());
            }
            recalculateSharesPercentage(recordToRemove.getShareholdingEvent());
            updatePostPriceShare(recordToRemove.getShareholdingEvent());
            deleteShareholderFromEventParameters(
                recordToRemove.getShareholdingEvent(), shareholderToRemove);
          }
          break;
        }
      }
    }
  }

  private void deleteShareholderFromEventParameters(
      ShareholdingEvent shareholdingEvent, Shareholder shareholderToRemove) {
    List<ShareholdingSimpleParameter> simpleParameterList =
        shareholdingEvent.getHeader().getShareholdingSimpleParameters();
    List<ShareholdingCapitalIncreaseParameter> capitalIncreaseParameterList =
        shareholdingEvent.getHeader().getShareholdingCapitalIncreaseParameters();
    List<ShareholdingSimpleParameter> simpleParameterToRemove =
        simpleParameterList.stream()
            .filter(
                shareholdingSimpleParameter ->
                    getNotNull(shareholdingSimpleParameter.getShareholderDetails())
                        .getId()
                        .equals(getNotNull(shareholderToRemove.getShareholderDetails()).getId()))
            .collect(toList());
    simpleParameterList.removeAll(simpleParameterToRemove);
    List<ShareholdingCapitalIncreaseParameter> capitalIncreaseParameterToRemove =
        capitalIncreaseParameterList.stream()
            .filter(
                shareholdingCapitalIncreaseParameter ->
                    getNotNull(shareholdingCapitalIncreaseParameter.getShareholderDetails())
                        .getId()
                        .equals(getNotNull(shareholderToRemove.getShareholderDetails()).getId()))
            .collect(toList());
    capitalIncreaseParameterList.removeAll(capitalIncreaseParameterToRemove);
    shareholdingSimpleParameterRepository.deleteAll(simpleParameterToRemove);
    shareholdingCapitalIncreaseParameterRepository.deleteAll(capitalIncreaseParameterToRemove);
    if (getNotNull(shareholdingEvent.getHeader().getTransferFrom())
        .equals(getNotNull(shareholderToRemove.getShareholderDetails()))) {
      shareholdingEvent.getHeader().setTransferFrom(null);
    }
    if (getNotNull(shareholdingEvent.getHeader().getTransferTo())
        .equals(getNotNull(shareholderToRemove.getShareholderDetails()))) {
      shareholdingEvent.getHeader().setTransferTo(null);
    }
  }

  @SuppressWarnings("Duplicates")
  private void addShareholder(
      ShareholdingEntity entity, AddNewShareholderDto addNewShareholderReq, String name)
      throws ShareholderAlreadyExistException {
    Shareholder shareholder = new Shareholder();
    if (addNewShareholderReq
        .getShareholder()
        .getShareholderInfo()
        .getType()
        .equals(AfricinvestEntityEnumType.OTHER)) {
      shareholder.setShareholderDetails(null);
    } else {
      shareholder.setShareholderDetails(
          africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(
              addNewShareholderReq.getShareholder().getShareholderInfo()));
    }
    setShareholderEntity(entity, shareholder, name);
    for (ShareholdingEvent event : entity.getShareholdingEvents(name)) {
      ShareholdingRecord record = new ShareholdingRecord();
      record.setShareholder(shareholder);
      record.setShareholdingEvent(event);
      shareholder.getShareholdingRecords().add(record);
      event.getShareholdingRecords().add(record);
    }
    shareholderRepository.save(shareholder);
    shareholdingRecordRepository.saveAll(shareholder.getShareholdingRecords());
    shareholdingEventRepository.saveAll(entity.getShareholdingEvents(name));
  }

  private void setShareholderEntity(ShareholdingEntity entity, Shareholder shareholder, String name)
      throws ShareholderAlreadyExistException {
    for (Shareholder aShareholder : entity.getShareholders(name)) {
      if (getNotNull(aShareholder.getShareholderDetails())
          .getId()
          .equals(getNotNull(shareholder.getShareholderDetails()).getId())) {
        throw new ShareholderAlreadyExistException();
      }
    }
    if (getEntityType(entity) == COMPANY) {

      CapTable capTable =
          capTableRepository.findByNameAndCompany(name, (Company) entity).orElse(null);
      if (capTable != null) {
        capTable.getShareholders().add(shareholder);
        capTableRepository.save(capTable);
        shareholder.setCapTable(capTable);
        shareholderRepository.save(shareholder);
      } else {
        CapTable newct = new CapTable();
        Capitalization capitalization = new Capitalization();
        capitalization.setCompany((Company) entity);
        if (name != "null") {
          newct.setName(name);
        }
        newct.getShareholders().add(shareholder);
        CapitalizationRepository.save(capitalization);
        newct.setCapitalization(capitalization);
        capTableRepository.save(newct);
        shareholder.setCapTable(newct);
        shareholderRepository.save(shareholder);
      }
      entity.getShareholders(name).add(shareholder);
      companyRepository.save((Company) entity);
    } else if (getEntityType(entity) == AfricinvestEntityEnumType.SPV) {
      shareholder.setSpv((SPV) entity);
      entity.getShareholders(name).add(shareholder);
      spvRepository.save((SPV) entity);
    }
  }

  private AfricinvestEntityEnumType getEntityType(ShareholdingEntity entity) {
    return entity.getSummary().getType();
  }

  private AfricinvestEntityDto getNotNull(AfricinvestEntitySummary summary) {
    if (summary != null) {
      return africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(summary);
    } else {
      return new AfricinvestEntityDto(-1L, "Other Shareholders", AfricinvestEntityEnumType.OTHER);
    }
  }

  private void recalculateSharesPercentage(ShareholdingEvent shareholdingEvent) {
    for (ShareholdingRecord record : shareholdingEvent.getShareholdingRecords()) {
      if (record.getNumberOfShares() != null) {
        record.setSharesPercentage(
            (record.getNumberOfShares() / shareholdingEvent.getTotalShares()) * SHARE_PERCENTAGE_MULTIPLIER);
      } else {
        record.setSharesPercentage(null);
      }
    }
  }

  private void updatePostPriceShare(ShareholdingEvent shareholdingEvent) {
    if (shareholdingEvent.getShareholdingStat().getPostInvestmentValuation() != null
        && shareholdingEvent.getShareholdingStat().getPostSharePrice() != null) {
      if (shareholdingEvent.getShareholdingStat().getPostSharePrice() != 0) {
        shareholdingEvent
            .getShareholdingStat()
            .setPostSharePrice(
                shareholdingEvent.getShareholdingStat().getPostInvestmentValuation()
                    / shareholdingEvent.getShareholdingStat().getPostSharePrice());
      } else {
        shareholdingEvent.getShareholdingStat().setPostSharePrice(null);
      }
    }
  }

  private void updatePrePriceShare(List<ShareholdingEvent> allShareholdingEventsByEntity) {
    ShareholdingEvent previousEvent = null;
    for (ShareholdingEvent event : allShareholdingEventsByEntity) {
      if (previousEvent == null) {
        previousEvent = event;
        continue;
      }
      event
          .getShareholdingStat()
          .setPreSharePrice(previousEvent.getShareholdingStat().getPostSharePrice());
      event
          .getShareholdingStat()
          .setPreInvestmentValuation(
              previousEvent.getShareholdingStat().getPostInvestmentValuation());
      event
          .getShareholdingStat()
          .setPreTotalShares(previousEvent.getShareholdingStat().getPostTotalShares());
      if (event.getShareholdingStat().getPostTotalShares() != null
          && previousEvent.getShareholdingStat().getPreTotalShares() != null) {
        event
            .getShareholdingStat()
            .setNewShareIssued(
                event.getShareholdingStat().getPostTotalShares()
                    - previousEvent.getShareholdingStat().getPreTotalShares());
      } else {
        event.getShareholdingStat().setNewShareIssued(null);
      }
      previousEvent = event;
    }
  }
}
