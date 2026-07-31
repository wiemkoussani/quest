package com.africinvest.erp.service.impl.shareholding;

import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.COMPANY;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.Capitalization;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.shareholding.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.shareholding.AddNewOperationDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto2;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.SharePercentageExceeded;
import com.africinvest.erp.repository.company.CapTableRepository;
import com.africinvest.erp.repository.company.CapitalizationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.shareholding.*;
import com.africinvest.erp.service.shareholding.IShareholdingEventService;
import com.africinvest.erp.service.shareholding.IShareholdingOperationService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShareholdingOperationServiceImpl implements IShareholdingOperationService {

  private final AuditUtils auditUtils;
  private final ShareholdingEventRepository shareholdingEventRepository;
  private final CapitalizationRepository captableinfoRepository;
  private final CapTableRepository capTableRepository;
  private final ShareholdingRecordRepository shareholdingRecordRepository;
  private final ShareholderRepository shareholderRepository;
  private final ShareholdingSimpleParameterRepository shareholdingSimpleParameterRepository;
  private final ShareholdingCapitalIncreaseParameterRepository shareholdingCapitalIncreaseParameterRepository;
  private final ShareholdingEventHeaderRepository shareholdingEventHeaderRepository;
  private final IShareholdingEventService shareholdingEventService;
  private final CompanyRepository companyRepository;
  private final SPVRepository spvRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;

  @Transactional
  @Override
  public void addOperation(Long entityId, AddNewOperationDto addNewOperationDto,
      AfricinvestEntityEnumType entityType, String name)
      throws DealNotFoundException, CompanyNotFoundException, SharePercentageExceeded {
    ShareholdingEntity entity = getEntity(entityId, entityType);
    if (entity.getSummary().getType() == COMPANY) {
      Company company = (Company) entity;
      company.setAuditField(!company.getAuditField());
      auditUtils.activateDealAudit((Company) entity);
    }
    switch (addNewOperationDto.getEventType()) {
      case TRANSFER:
        addTransferOperation(entity, addNewOperationDto, name);
        break;
      case STOCK:
        addStockOperation(entity, addNewOperationDto, name);
        break;
      case SPLIT:
        addSplitOperation(entity, addNewOperationDto, name);
        break;
      case CASHOUT:
        addCashoutOperation(entity, addNewOperationDto, name);
        break;
      case CONVERSION:
      case INCREASE:
      case INCORPORATION:
        addIncreaseOperation(entity, addNewOperationDto, name);
        break;
      default:
        break;
    }
  }

  private ShareholdingEntity getEntity(Long entityId, AfricinvestEntityEnumType entityType)
      throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingEntity result = null;
    if (entityType == AfricinvestEntityEnumType.COMPANY) {
      result = companyRepository.findById(entityId).orElse(null);
    } else if (entityType == AfricinvestEntityEnumType.SPV) {
      result = spvRepository.findById(entityId).orElse(null);
    }
    return result;
  }

  private void addTransferOperation(ShareholdingEntity entity, AddNewOperationDto transferReq,
      String name) {
    ShareholdingEvent shareholdingEvent = createRecordlessEvent(entity, transferReq,
        ShareholdingEventTypeEnum.TRANSFER, name);
    addRecordsFromTransfer(entity, transferReq, shareholdingEvent);
    cloneMissingRecordsFromLastEvent(entity, shareholdingEvent, name);
    doTheVerticalCalculation(entity, transferReq, shareholdingEvent, name);
    shareholdingEventRepository.save(shareholdingEvent);
    shareholdingRecordRepository.saveAll(shareholdingEvent.getShareholdingRecords());
    shareholdingEventService.doTheHorizontalCalculation(entity, shareholdingEvent);
  }

  private void doTheVerticalCalculation(ShareholdingEntity entity, AddNewOperationDto operationReq,
      ShareholdingEvent shareholdingEvent, String name) {
    shareholdingEventService.calculateTotalAndSharesPercentage(shareholdingEvent);//EVENT
    calculateStats(shareholdingEvent, operationReq, entity, name);
  }

  @SuppressWarnings("Duplicates")
  private void calculateStats(ShareholdingEvent eventToSave, AddNewOperationDto addNewOperationDto,
      ShareholdingEntity entity, String name) {
    Double amount = null;
    if (addNewOperationDto != null) {
      amount = addNewOperationDto.getAmount();
    }
    ShareholdingEvent lastEvent = getLastShareholdingEventByEntityAndGivenDate(
        getEntityFromEvent(eventToSave, entity), eventToSave.getDate(), name);
    ShareholdingStat stat = new ShareholdingStat();
    if (amount == null) {
      amount = 0d;
    }
    switch (eventToSave.getEventType()) {
      case ENTRY:
      case PRIOR_ENTRY:
      case STOCK:
        calculateStockStats(eventToSave, stat, lastEvent, amount);
        break;
      case SPLIT, TRANSFER:
        calculateSplitOrTransferStats(eventToSave, stat, lastEvent);
        break;
      case CASHOUT:
        calculateCashOutStats(eventToSave, stat, lastEvent, amount);
        break;
      case CONVERSION:
        calculateConversionStats(eventToSave, addNewOperationDto, stat, lastEvent, amount);
        break;
      case INCORPORATION:
      case INCREASE:
        calculateIncreaseStats(eventToSave, stat, lastEvent, amount);
        break;
      default:
        break;
    }
    eventToSave.setShareholdingStat(stat);
  }

  public void calculateIncreaseStats(ShareholdingEvent eventToSave, ShareholdingStat stat, ShareholdingEvent lastEvent, Double amount) {
    stat.setPostTotalShares(eventToSave.getTotalShares());
    stat.setPostInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation() + amount);
    stat.setNewShareIssued(
        stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPreInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation());
    stat.setPreSharePrice(lastEvent.getShareholdingStat().getPostSharePrice());
    stat.setPreTotalShares(lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPostSharePrice(stat.getPostInvestmentValuation() / stat.getPostTotalShares());
  }

  public void calculateConversionStats(ShareholdingEvent eventToSave, AddNewOperationDto addNewOperationDto, ShareholdingStat stat,
      ShareholdingEvent lastEvent, Double amount) {
    stat.setPostTotalShares(eventToSave.getTotalShares());
    stat.setPostInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation() + amount);
    stat.setNewShareIssued(
        stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPreInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation());
    stat.setPreSharePrice(lastEvent.getShareholdingStat().getPostSharePrice());
    stat.setPreTotalShares(lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPostSharePrice(addNewOperationDto.getConversionPrice());
  }

  public void calculateCashOutStats(ShareholdingEvent eventToSave, ShareholdingStat stat, ShareholdingEvent lastEvent, Double amount) {
    stat.setPostTotalShares(eventToSave.getTotalShares());
    stat.setPostInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation() - amount);
    stat.setNewShareIssued(
        stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPreInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation());
    stat.setPreSharePrice(lastEvent.getShareholdingStat().getPostSharePrice());
    stat.setPreTotalShares(lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPostSharePrice(stat.getPostInvestmentValuation() / stat.getPostTotalShares());
  }

  public void calculateSplitOrTransferStats(ShareholdingEvent eventToSave, ShareholdingStat stat, ShareholdingEvent lastEvent) {
    stat.setPostTotalShares(eventToSave.getTotalShares());
    stat.setPostInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation());
    stat.setNewShareIssued(
        stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPreInvestmentValuation(
        lastEvent.getShareholdingStat().getPostInvestmentValuation());
    stat.setPreSharePrice(lastEvent.getShareholdingStat().getPostSharePrice());
    stat.setPreTotalShares(lastEvent.getShareholdingStat().getPostTotalShares());
    stat.setPostSharePrice(stat.getPostInvestmentValuation() / stat.getPostTotalShares());
  }

  @Override
  public void calculateStockStats(ShareholdingEvent eventToSave, ShareholdingStat stat, ShareholdingEvent lastEvent, Double amount) {
    stat.setPostTotalShares(eventToSave.getTotalShares());
    if ((lastEvent == null)) {
      stat.setPostInvestmentValuation(amount);
    } else {
      stat.setPostInvestmentValuation(
          amount + lastEvent.getShareholdingStat().getPostInvestmentValuation());
      stat.setNewShareIssued(
          stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares());
      stat.setPreInvestmentValuation(
          lastEvent.getShareholdingStat().getPostInvestmentValuation());
      stat.setPreSharePrice(lastEvent.getShareholdingStat().getPostSharePrice());
      stat.setPreTotalShares(lastEvent.getShareholdingStat().getPostTotalShares());
    }
    stat.setPostSharePrice(stat.getPostInvestmentValuation() / stat.getPostTotalShares());
  }

  private ShareholdingEntity getEntityFromEvent(ShareholdingEvent eventToSave,
      ShareholdingEntity entity) {
    return (entity.getSummary().getType() == AfricinvestEntityEnumType.COMPANY)
        ? eventToSave.getCapTable().getCapitalization().getCompany()
        : ((entity.getSummary().getType() == AfricinvestEntityEnumType.SPV) ? eventToSave.getSpv()
            : null);
  }

  @SuppressWarnings("Duplicates")
  private void cloneMissingRecordsFromLastEvent(ShareholdingEntity entity,
      ShareholdingEvent shareholdingEvent, String name) {
    ShareholdingEvent lastEvent = getLastShareholdingEventByEntityAndGivenDate(entity,
        shareholdingEvent.getDate(), name);
    List<ShareholdingRecord> newRecords = new ArrayList<>(
        shareholdingEvent.getShareholdingRecords());
    if (lastEvent != null) {
      for (ShareholdingRecord oldRecord : lastEvent.getShareholdingRecords()) {
        boolean isChanged = false;
        for (ShareholdingRecord newRecord : newRecords) {
          if (getNotNull(oldRecord.getShareholder().getShareholderDetails()).getId()
              .equals(getNotNull(newRecord.getShareholder().getShareholderDetails()).getId())) {
            isChanged = true;
          }
        }
        if (!isChanged) {
          ShareholdingRecord cloneOldRecord = new ShareholdingRecord();
          cloneOldRecord.setId(null);
          cloneOldRecord.setShareholdingEvent(shareholdingEvent);
          cloneOldRecord.setNumberOfShares(oldRecord.getNumberOfShares());
          cloneOldRecord.setSharesPercentage(oldRecord.getSharesPercentage());
          cloneOldRecord.setShareholder(oldRecord.getShareholder());
          shareholdingEvent.getShareholdingRecords().add(cloneOldRecord);
        }
      }
    }
  }

  private ShareholdingEvent createRecordlessEvent(ShareholdingEntity entity,
      AddNewOperationDto addNewOperationDto, ShareholdingEventTypeEnum shareholdingEventType,
      String name) {
    ShareholdingEvent shareholdingEvent = new ShareholdingEvent();
    shareholdingEvent.setEventType(shareholdingEventType);
    shareholdingEvent.setDate(addNewOperationDto.getEventDate());
    setShareholdingEventEntity(entity, shareholdingEvent, name);
    shareholdingEvent.setLabel(addNewOperationDto.getLabel());
    shareholdingEvent.setDescription(addNewOperationDto.getDescription());
    shareholdingEvent.setAmount(addNewOperationDto.getAmount());
    shareholdingEvent.setCapitalStock(addNewOperationDto.getCapitalStock());
    ShareholdingEventHeader shareholdingEventHeader = extractEventHeader(addNewOperationDto);//EVENT
    shareholdingEventHeaderRepository.save(shareholdingEventHeader);
    shareholdingEvent.setHeader(shareholdingEventHeader);
    return shareholdingEvent;
  }


  private ShareholdingEventHeader extractEventHeader(AddNewOperationDto addNewOperationDto) {
    ShareholdingEventHeader result = new ShareholdingEventHeader();
    switch (addNewOperationDto.getEventType()) {
      case TRANSFER:
        AfricinvestEntitySummary sender = shareholderRepository.findById(
            addNewOperationDto.getTransferForm().getId()).orElse(null).getShareholderDetails();
        AfricinvestEntitySummary receiver = shareholderRepository.findById(
            addNewOperationDto.getTransferTo().getId()).orElse(null).getShareholderDetails();
        result.setTransferFrom(sender);
        result.setTransferTo(receiver);
        result.setTransferAmount(addNewOperationDto.getTransferSharesCount());
        break;
      case STOCK:
      case CASHOUT:
        for (ShareholderDto2 shareholderParameter : addNewOperationDto.getStockShareholders()) {
          ShareholdingSimpleParameter shareholdingSimpleParameter = new ShareholdingSimpleParameter();
          shareholdingSimpleParameter.setHeader(result);
          shareholdingSimpleParameter.setAmount(shareholderParameter.getSharesCount());
          Shareholder shareholder = shareholderRepository.findById(shareholderParameter.getId())
              .orElse(null);
          shareholdingSimpleParameter.setShareholderDetails(shareholder.getShareholderDetails());
          result.getShareholdingSimpleParameters().add(shareholdingSimpleParameter);
        }
        shareholdingSimpleParameterRepository.saveAll(result.getShareholdingSimpleParameters());
        break;
      case SPLIT:
        result.setSplitCoefficient(addNewOperationDto.getSplitCoeff());
        break;
      case CONVERSION:
      case INCREASE:
      case INCORPORATION:
        result.setConversionPrice(addNewOperationDto.getConversionPrice());
        for (ShareholderDto2 increaseShareholder : addNewOperationDto.getIncreaseShareholder()) {
          ShareholdingCapitalIncreaseParameter shareholdingCapitalIncreaseParameter = new ShareholdingCapitalIncreaseParameter();
          shareholdingCapitalIncreaseParameter.setHeader(result);
          shareholdingCapitalIncreaseParameter.setNumberOfShares(
              increaseShareholder.getSharesCount());
          Shareholder shareholder = shareholderRepository.findById(increaseShareholder.getId())
              .orElse(null);
          shareholdingCapitalIncreaseParameter.setShareholderDetails(
              shareholder.getShareholderDetails());
          result.getShareholdingCapitalIncreaseParameters()
              .add(shareholdingCapitalIncreaseParameter);
        }
        shareholdingCapitalIncreaseParameterRepository.saveAll(
            result.getShareholdingCapitalIncreaseParameters());
        break;
      default:
        break;
    }
    return result;
  }

  private void setShareholdingEventEntity(ShareholdingEntity entity,
      ShareholdingEvent shareholdingEvent, String name) {
    if (getEntityType(entity) == AfricinvestEntityEnumType.COMPANY) {
      CapTable capTable = getCapTableByCompanyAndName(entity, name);
      capTable.getShareholdingEvents().add(shareholdingEvent);
      shareholdingEvent.setCapTable(capTable);
      capTableRepository.save(capTable);
      shareholdingEvent.getCapTable().getCapitalization().setCompany((Company) entity);
    } else if (getEntityType(entity) == AfricinvestEntityEnumType.SPV) {
      shareholdingEvent.setSpv((SPV) entity);
    }
  }

  private CapTable getCapTableByCompanyAndName(ShareholdingEntity entity, String name) {
    CapTable result = capTableRepository.findByNameAndCompany(name, (Company) entity).orElse(null);
    if (result == null) {
      result = new CapTable();
      Capitalization capitalization = new Capitalization();
      capitalization.getCapTables().add(result);
      captableinfoRepository.save(capitalization);
      result.setCapitalization(capitalization);
      result.getCapitalization().setCompany((Company) entity);
      result.setName(name);
      capTableRepository.save(result);

    }
    return result;
  }

  private void addRecordsFromTransfer(ShareholdingEntity entity, AddNewOperationDto transferReq,
      ShareholdingEvent transferEvent) {
    Shareholder sender = shareholderRepository.findById(transferReq.getTransferForm().getId())
        .orElse(null);
    Shareholder receiver = shareholderRepository.findById(transferReq.getTransferTo().getId())
        .orElse(null);
    ShareholdingEvent lastEvent = getLastShareholdingEventByEntityAndGivenDate(entity,
        transferEvent.getDate(), transferEvent.getCapTable().getName());//EVENT
    ShareholdingRecord lastSenderRecord = null;
    ShareholdingRecord lastReceiverRecord = null;
    for (ShareholdingRecord record : lastEvent.getShareholdingRecords()) {
      if (record.getShareholder().getId().equals(sender.getId())) {
        lastSenderRecord = record;
      }
      if (record.getShareholder().getId().equals(receiver.getId())) {
        lastReceiverRecord = record;
      }
    }
    ShareholdingRecord senderRecord = new ShareholdingRecord(sender, transferEvent,
        transferReq.getTransferSharesCount(), lastEvent, lastSenderRecord, true);
    ShareholdingRecord receiverRecord = new ShareholdingRecord(receiver, transferEvent,
        transferReq.getTransferSharesCount(), lastEvent, lastReceiverRecord, false);
    transferEvent.getShareholdingRecords().add(senderRecord);
    transferEvent.getShareholdingRecords().add(receiverRecord);
  }

  private void addStockOperation(ShareholdingEntity entity, AddNewOperationDto operationReq,
      String name) throws SharePercentageExceeded {
    ShareholdingEvent shareholdingEvent = createRecordlessEvent(entity, operationReq,
        ShareholdingEventTypeEnum.STOCK, name);
    addNewRecordsFromStocks(operationReq.getStockShareholders(), shareholdingEvent);
    cloneMissingRecordsFromLastEvent(entity, shareholdingEvent, name);
    doTheVerticalCalculation(entity, operationReq, shareholdingEvent, name);
    shareholdingRecordRepository.saveAll(shareholdingEvent.getShareholdingRecords());
    shareholdingEventRepository.save(shareholdingEvent);
    shareholdingEventService.doTheHorizontalCalculation(entity, shareholdingEvent);
  }

  private void addNewRecordsFromStocks(List<ShareholderDto2> stockShareholders,
      ShareholdingEvent shareholdingEvent) {
    for (ShareholderDto2 stockShareholderDto : stockShareholders) {
      ShareholdingRecord newRecord = new ShareholdingRecord();
      Shareholder shareholder = shareholderRepository.findById(stockShareholderDto.getId())
          .orElse(null);
      newRecord.setShareholder(shareholder);
      newRecord.setNumberOfShares(stockShareholderDto.getSharesCount());
      newRecord.setShareholdingEvent(shareholdingEvent);
      shareholder.getShareholdingRecords().add(newRecord);
      shareholdingEvent.getShareholdingRecords().add(newRecord);
    }
  }

  private void addSplitOperation(ShareholdingEntity entity, AddNewOperationDto addNewOperationDto,
      String name) throws SharePercentageExceeded {
    ShareholdingEvent shareholdingEvent = createRecordlessEvent(entity, addNewOperationDto,
        ShareholdingEventTypeEnum.SPLIT, name);
    splitLastRecords(entity, addNewOperationDto.getSplitCoeff(), shareholdingEvent);
    entity.getShareholdingEvents(name).add(shareholdingEvent);
    doTheVerticalCalculation(entity, addNewOperationDto, shareholdingEvent, name);
    List<ShareholdingRecord> shareholdingRecords = shareholdingEvent.getShareholdingRecords();
    shareholdingRecordRepository.saveAll(shareholdingRecords);
    shareholdingEventRepository.save(shareholdingEvent);
    shareholdingEventService.doTheHorizontalCalculation(entity, shareholdingEvent);
  }

  @SuppressWarnings("Duplicates")
  private void splitLastRecords(ShareholdingEntity entity, Double splitCoeff,
      ShareholdingEvent shareholdingEvent) {
    ShareholdingEvent lastEvent = getLastShareholdingEventByEntityAndGivenDate(entity,
        shareholdingEvent.getDate(), shareholdingEvent.getCapTable().getName());//evnt
    if (lastEvent != null) {
      for (ShareholdingRecord oldRecord : lastEvent.getShareholdingRecords()) {
        ShareholdingRecord cloneRecord = new ShareholdingRecord();
        cloneRecord.setId(null);
        cloneRecord.setShareholdingEvent(shareholdingEvent);
        if (oldRecord.getNumberOfShares() != null) {
          cloneRecord.setNumberOfShares(oldRecord.getNumberOfShares() * splitCoeff);
        }
        cloneRecord.setSharesPercentage(oldRecord.getSharesPercentage());
        cloneRecord.setShareholder(oldRecord.getShareholder());
        oldRecord.getShareholder().getShareholdingRecords().add(cloneRecord);
        shareholdingEvent.getShareholdingRecords().add(cloneRecord);
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void addCashoutOperation(ShareholdingEntity entity, AddNewOperationDto addNewOperationDto,
      String name) {
    ShareholdingEvent shareholdingEvent = createRecordlessEvent(entity, addNewOperationDto,
        ShareholdingEventTypeEnum.CASHOUT, name);
    addNewRecordsFromCashout(entity, addNewOperationDto.getStockShareholders(), shareholdingEvent);
    cloneMissingRecordsFromLastEvent(entity, shareholdingEvent, name);
    doTheVerticalCalculation(entity, addNewOperationDto, shareholdingEvent, name);
    shareholdingEventRepository.save(shareholdingEvent);
    shareholdingRecordRepository.saveAll(shareholdingEvent.getShareholdingRecords());
    shareholdingEventService.doTheHorizontalCalculation(entity, shareholdingEvent);//event
  }

  @SuppressWarnings("Duplicates")
  private void addNewRecordsFromCashout(ShareholdingEntity entity,
      List<ShareholderDto2> cashoutShareholders, ShareholdingEvent shareholdingEvent) {
    ShareholdingEvent lastEvent = getLastShareholdingEventByEntityAndGivenDate(entity,
        shareholdingEvent.getDate(), shareholdingEvent.getCapTable().getName());//event
    if (lastEvent != null) {
      for (ShareholderDto2 cashoutShareholderDto : cashoutShareholders) {
        ShareholdingRecord newRecord = new ShareholdingRecord();
        Shareholder shareholder = shareholderRepository.findById(cashoutShareholderDto.getId())
            .orElse(null);
        newRecord.setShareholder(shareholder);
        for (ShareholdingRecord oldRecord : lastEvent.getShareholdingRecords()) {
          if (getNotNull(oldRecord.getShareholder().getShareholderDetails()).getId()
              .equals(getNotNull(cashoutShareholderDto.getShareholderInfo()).getId())) {
            if (cashoutShareholderDto.getSharesCount() != null) {
              newRecord.setNumberOfShares(
                  oldRecord.getNumberOfShares() - cashoutShareholderDto.getSharesCount());
            }
          }
        }
        newRecord.setShareholdingEvent(shareholdingEvent);
        shareholder.getShareholdingRecords().add(newRecord);
        shareholdingEvent.getShareholdingRecords().add(newRecord);
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void addIncreaseOperation(ShareholdingEntity entity,
      AddNewOperationDto addNewOperationDto, String name) {
    ShareholdingEvent shareholdingEvent = createRecordlessEvent(entity, addNewOperationDto,
        addNewOperationDto.getEventType(), name);
    addNewRecordsFromIncrease(entity, addNewOperationDto, shareholdingEvent);
    cloneMissingRecordsFromLastEvent(entity, shareholdingEvent, name);
    doTheVerticalCalculation(entity, addNewOperationDto, shareholdingEvent, name);
    shareholdingEventRepository.save(shareholdingEvent);
    shareholdingRecordRepository.saveAll(shareholdingEvent.getShareholdingRecords());
    shareholdingEventService.doTheHorizontalCalculation(entity, shareholdingEvent);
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

  private AfricinvestEntityDto getNotNull(AfricinvestEntityDto dto) {
    if (dto != null) {
      return dto;
    } else {
      return new AfricinvestEntityDto(-1L, "Other Shareholders", AfricinvestEntityEnumType.OTHER);
    }
  }

  private void addNewRecordsFromIncrease(ShareholdingEntity Entity,
      AddNewOperationDto addNewOperationDto, ShareholdingEvent shareholdingEvent) {
    ShareholdingEvent lastEvent = getLastShareholdingEventByEntityAndGivenDate(Entity,
        shareholdingEvent.getDate(), shareholdingEvent.getCapTable().getName());//event
    if (lastEvent != null) {
      for (ShareholderDto2 increaseShareholder : addNewOperationDto.getIncreaseShareholder()) {
        ShareholdingRecord newRecord = new ShareholdingRecord();
        Shareholder shareholder = shareholderRepository.findById(increaseShareholder.getId())
            .orElse(null);
        newRecord.setShareholder(shareholder);
        for (ShareholdingRecord oldRecord : lastEvent.getShareholdingRecords()) {
          if (getNotNull(oldRecord.getShareholder().getShareholderDetails()).getId()
              .equals(getNotNull(increaseShareholder.getShareholderInfo()).getId())) {
            if (oldRecord.getNumberOfShares() != null) {
              newRecord.setNumberOfShares(
                  oldRecord.getNumberOfShares() + (increaseShareholder.getSharesCount()));
            } else {
              newRecord.setNumberOfShares(increaseShareholder.getSharesCount());
            }
          }
        }
        newRecord.setShareholdingEvent(shareholdingEvent);
        shareholder.getShareholdingRecords().add(newRecord);
        shareholdingEvent.getShareholdingRecords().add(newRecord);
      }
    }
  }

  private ShareholdingEvent getLastShareholdingEventByEntityAndGivenDate(ShareholdingEntity entity,
      Date date, String name) {
    List<ShareholdingEvent> shareholdingEvents = new ArrayList<>();
    if (getEntityType(entity) == AfricinvestEntityEnumType.COMPANY) {
      shareholdingEvents = shareholdingEventRepository.findLastByCompanyAndGivenDateAndCapTableName(
          (Company) entity, date, name, PageRequest.of(0, 1));
    } else if (getEntityType(entity) == AfricinvestEntityEnumType.SPV) {
      shareholdingEvents = shareholdingEventRepository.findLastBySPVAndGivenDate((SPV) entity, date,
          PageRequest.of(0, 1));

    }
    if (shareholdingEvents.isEmpty()) {
      return null;
    }
    return shareholdingEvents.get(0);
  }
}
