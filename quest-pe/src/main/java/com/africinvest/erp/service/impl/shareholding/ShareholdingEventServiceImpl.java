package com.africinvest.erp.service.impl.shareholding;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ShareholdingMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.shareholding.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto2;
import com.africinvest.erp.dto.shareholding.ShareholdingEventDto;
import com.africinvest.erp.dto.shareholding.ShareholdingRecordDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CapTableRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingEventHeaderRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingEventRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingRecordRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingSimpleParameterRepository;
import com.africinvest.erp.service.shareholding.IShareholdingEventService;
import com.africinvest.erp.service.shareholding.IShareholdingOperationService;
import com.africinvest.erp.service.shareholding.IShareholdingService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShareholdingEventServiceImpl implements IShareholdingEventService {

  public static final int SHARES_PERCENTAGE_FACTOR = 100;
  @Lazy
  private final IShareholdingOperationService shareholdingOperationService;
  private final ShareholdingEventRepository shareholdingEventRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ShareholdingRecordRepository shareholdingRecordRepository;
  private final ShareholdingEventHeaderRepository shareholdingEventHeaderRepository;
  private final ShareholdingMapper shareholdingMapper;
  private final IShareholdingService shareholdingService;
  private final ShareholdingSimpleParameterRepository shareholdingSimpleParameterRepository;
  private final CompanyRepository companyRepository;
  private final SPVRepository spvRepository;
  private final CapTableRepository capTableRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;

  private static int compareDatePartOnly(Date date1, Date date2) {
    Calendar cal1 = Calendar.getInstance();
    Calendar cal2 = Calendar.getInstance();
    cal1.setTime(date1);
    cal2.setTime(date2);
    int result = cal1.get(Calendar.YEAR) - cal2.get(Calendar.YEAR);
    if (result == 0) {
      result = cal1.get(Calendar.DAY_OF_YEAR) - cal2.get(Calendar.DAY_OF_YEAR);
    }
    return result;
  }

  public void doTheHorizontalCalculation(ShareholdingEntity entity, ShareholdingEvent eventToRemove,
      ShareholdingEvent justBeforeEventToRemove) {
    Deque<ShareholdingEvent> stack = fetchPosteriorEvents(entity, eventToRemove);
    if (!stack.isEmpty() && justBeforeEventToRemove != null) {
      ShareholdingEvent previousEvent = justBeforeEventToRemove;
      while (!stack.isEmpty()) {
        ShareholdingEvent eventToUpdate = stack.pop();
        applyParameters(previousEvent, eventToUpdate);
        calculateTotalAndSharesPercentage(eventToUpdate);
        calculateStats(previousEvent, eventToUpdate);
        previousEvent = eventToUpdate;
      }
    }
  }

  @Override
  public void doTheHorizontalCalculation(ShareholdingEntity entity,
      ShareholdingEvent shareholdingEvent) {
    Deque<ShareholdingEvent> stack = fetchPosteriorEvents(entity, shareholdingEvent);
    ShareholdingEvent previousEvent = shareholdingEvent;
    while (!stack.isEmpty()) {
      ShareholdingEvent eventToUpdate = stack.pop();
      applyParameters(previousEvent, eventToUpdate);
      calculateTotalAndSharesPercentage(eventToUpdate);
      calculateStats(previousEvent, eventToUpdate);
      previousEvent = eventToUpdate;
    }
  }

  @SuppressWarnings("Duplicates")
  private void calculateStats(ShareholdingEvent lastEvent, ShareholdingEvent eventToUpdate) {
    ShareholdingStat stat = eventToUpdate.getShareholdingStat();
    Double amount = eventToUpdate.getAmount();
    if (amount == null) {
      amount = 0d;
    }
    switch (eventToUpdate.getEventType()) {
      case ENTRY:
      case PRIOR_ENTRY:
      case STOCK:
        shareholdingOperationService.calculateStockStats(eventToUpdate, stat, lastEvent, amount);
        break;
      case SPLIT:
      case TRANSFER:
        stat = new ShareholdingStat(eventToUpdate.getTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation(),
            stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation(),
            lastEvent.getShareholdingStat().getPostSharePrice(),
            lastEvent.getShareholdingStat().getPostTotalShares(),
            stat.getPostInvestmentValuation() / stat.getPostTotalShares());
        break;
      case CASHOUT:
        stat = new ShareholdingStat(eventToUpdate.getTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation() - amount,
            stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation(),
            lastEvent.getShareholdingStat().getPostSharePrice(),
            lastEvent.getShareholdingStat().getPostTotalShares(),
            stat.getPostInvestmentValuation() / stat.getPostTotalShares());
        break;
      case CONVERSION:
        stat = new ShareholdingStat(eventToUpdate.getTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation() + amount,
            stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation(),
            lastEvent.getShareholdingStat().getPostSharePrice(),
            lastEvent.getShareholdingStat().getPostTotalShares(),
            eventToUpdate.getHeader().getConversionPrice());
        break;
      case INCORPORATION:
      case INCREASE:
        stat = new ShareholdingStat(eventToUpdate.getTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation() + amount,
            stat.getPostTotalShares() - lastEvent.getShareholdingStat().getPostTotalShares(),
            lastEvent.getShareholdingStat().getPostInvestmentValuation(),
            lastEvent.getShareholdingStat().getPostSharePrice(),
            lastEvent.getShareholdingStat().getPostTotalShares(),
            stat.getPostInvestmentValuation() / stat.getPostTotalShares());
        break;
      default:
        break;
    }
  }

  @Override
  public void calculateTotalAndSharesPercentage(ShareholdingEvent shareholdingEvent) {
    Double totalShares = 0d;
    for (ShareholdingRecord aShareholdingRecord : shareholdingEvent.getShareholdingRecords()) {
      if (aShareholdingRecord.getNumberOfShares() != null) {
        totalShares += aShareholdingRecord.getNumberOfShares();
      }
    }
    shareholdingEvent.setTotalShares(totalShares);
    for (ShareholdingRecord aShareholdingRecord : shareholdingEvent.getShareholdingRecords()) {
      if (aShareholdingRecord.getNumberOfShares() != null) {
        aShareholdingRecord.setSharesPercentage(
            (aShareholdingRecord.getNumberOfShares() / shareholdingEvent.getTotalShares()) * SHARES_PERCENTAGE_FACTOR);
      }
    }
  }

  private Deque<ShareholdingEvent> fetchPosteriorEvents(ShareholdingEntity entity,
      ShareholdingEvent shareholdingEvent) {
    List<ShareholdingEvent> posteriorEvents = getPosteriorShareholdingEventByEntityAndGivenDate(
        entity, shareholdingEvent.getDate(), shareholdingEvent);
    List<ShareholdingEvent> previousEventsAtTheSameDate = new ArrayList<>(); // to remove from result;
    for (ShareholdingEvent anEvent : posteriorEvents) {
      if (DateUtils.isSameDay(anEvent.getDate(), shareholdingEvent.getDate())
          && anEvent.getId() < shareholdingEvent.getId()) {
        previousEventsAtTheSameDate.add(anEvent);
      }
    }
    posteriorEvents.removeAll(previousEventsAtTheSameDate);
    return new ArrayDeque<>(posteriorEvents);
  }

  private List<ShareholdingEvent> getPosteriorShareholdingEventByEntityAndGivenDate(
      ShareholdingEntity entity, Date date, ShareholdingEvent shareholdingEvent) {
    List<ShareholdingEvent> result = new ArrayList<>();
    if (getEntityType(entity) == AfricinvestEntityEnumType.COMPANY) {
      result = shareholdingEventRepository.findPosteriorListByCompanyAndGivenDate((Company) entity,
          date, shareholdingEvent);
    } else if (getEntityType(entity) == AfricinvestEntityEnumType.SPV) {
      result = shareholdingEventRepository.findPosteriorListBySPVAndGivenDate((SPV) entity, date,
          shareholdingEvent);
    }
    return result;
  }

  private void applyParameters(ShareholdingEvent previousEvent, ShareholdingEvent eventToUpdate) {
    switch (eventToUpdate.getEventType()) {
      case TRANSFER:
        updateTransferOperation(previousEvent, eventToUpdate);
        break;
      case STOCK:
        updateUnrelatedStockRecordsFromThePreviousEvent(previousEvent, eventToUpdate);
        break;
      case SPLIT:
        updateSplitRecords(previousEvent, eventToUpdate);
        break;
      case CASHOUT:
        updateCashoutAllRecords(previousEvent, eventToUpdate);
        break;
      case CONVERSION:
      case INCREASE:
      case INCORPORATION:
        updateIncreaseRecords(previousEvent, eventToUpdate);
        break;
      default:
        break;
    }
  }

  @SuppressWarnings("Duplicates")
  private void updateUnrelatedStockRecordsFromThePreviousEvent(ShareholdingEvent previousEvent,
      ShareholdingEvent eventToUpdate) {
    Map<Long, Double> shareholderToRecord = new HashMap<>();
    for (ShareholdingRecord previousRecord : previousEvent.getShareholdingRecords()) {
      shareholderToRecord.put(previousRecord.getShareholder().getId(),
          previousRecord.getNumberOfShares());
    }
    List<AfricinvestEntityDto> shareholdersStockEvent = new ArrayList<>();
    for (ShareholdingSimpleParameter parameter : eventToUpdate.getHeader()
        .getShareholdingSimpleParameters()) {
      shareholdersStockEvent.add(getNotNull(parameter.getShareholderDetails()));
    }
    for (ShareholdingRecord recordToUpdate : eventToUpdate.getShareholdingRecords()) {
      if (!shareholdersStockEvent.contains(
          getNotNull(recordToUpdate.getShareholder().getShareholderDetails()))) {
        recordToUpdate.setNumberOfShares(
            shareholderToRecord.get(recordToUpdate.getShareholder().getId()));
        recordToUpdate.setSharesPercentage(
            recordToUpdate.getNumberOfShares() / eventToUpdate.getTotalShares());
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void updateIncreaseRecords(ShareholdingEvent previousEvent,
      ShareholdingEvent eventToUpdate) {
    Map<Long, Double> shareholderToPreviousRecord = new HashMap<>();
    for (ShareholdingRecord previousRecord : previousEvent.getShareholdingRecords()) {
      shareholderToPreviousRecord.put(previousRecord.getShareholder().getId(),
          previousRecord.getNumberOfShares());
    }
    Map<Long, Double> shareholderToIncreaseShares = new HashMap<>();
    for (ShareholdingCapitalIncreaseParameter parameter : eventToUpdate.getHeader()
        .getShareholdingCapitalIncreaseParameters()) {
      shareholderToIncreaseShares.put(getNotNull(parameter.getShareholderDetails()).getId(),
          parameter.getNumberOfShares());
    }
    for (ShareholdingRecord recordToUpdate : eventToUpdate.getShareholdingRecords()) {
      if (shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()) != null) {
        if (shareholderToIncreaseShares.get(
            getNotNull(recordToUpdate.getShareholder().getShareholderDetails()).getId()) != null) {
          recordToUpdate.setNumberOfShares(
              shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId())
                  + shareholderToIncreaseShares.get(
                  getNotNull(recordToUpdate.getShareholder().getShareholderDetails()).getId()));
        } else {
          recordToUpdate.setNumberOfShares(
              shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()));
        }
      } else {
        recordToUpdate.setNumberOfShares(null);
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void updateCashoutAllRecords(ShareholdingEvent previousEvent,
      ShareholdingEvent eventToUpdate) {
    Map<Long, Double> shareholderToPreviousRecord = new HashMap<>();
    for (ShareholdingRecord previousRecord : previousEvent.getShareholdingRecords()) {
      shareholderToPreviousRecord.put(previousRecord.getShareholder().getId(),
          previousRecord.getNumberOfShares());
    }
    Map<Long, Double> shareholderToCashoutShares = new HashMap<>();
    for (ShareholdingSimpleParameter parameter : eventToUpdate.getHeader()
        .getShareholdingSimpleParameters()) {
      shareholderToCashoutShares.put(getNotNull(parameter.getShareholderDetails()).getId(),
          parameter.getAmount());
    }
    for (ShareholdingRecord recordToUpdate : eventToUpdate.getShareholdingRecords()) {
      if (shareholderToCashoutShares.get(
          getNotNull(recordToUpdate.getShareholder().getShareholderDetails()).getId()) != null) {
        if (shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()) != null) {
          recordToUpdate.setNumberOfShares(
              shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId())
                  - shareholderToCashoutShares.get(
                  getNotNull(recordToUpdate.getShareholder().getShareholderDetails()).getId()));
        }
      } else {
        if (shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()) != null) {
          recordToUpdate.setNumberOfShares(
              shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()));
        }
      }
    }
  }

  private void updateSplitRecords(ShareholdingEvent previousEvent,
      ShareholdingEvent eventToUpdate) {
    Map<Long, Double> shareholderToPreviousRecord = new HashMap<>();
    for (ShareholdingRecord previousRecord : previousEvent.getShareholdingRecords()) {
      shareholderToPreviousRecord.put(previousRecord.getShareholder().getId(),
          previousRecord.getNumberOfShares());
    }
    for (ShareholdingRecord recordToUpdate : eventToUpdate.getShareholdingRecords()) {
      if (shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()) != null) {
        if (shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()) != null) {
          recordToUpdate.setNumberOfShares(
              shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId())
                  * eventToUpdate.getHeader().getSplitCoefficient());
        } else {
          recordToUpdate.setNumberOfShares(null);
        }
      }
    }
  }

  private void updateTransferOperation(ShareholdingEvent previousEvent,
      ShareholdingEvent eventToUpdate) {
    updateTransferRecords(previousEvent, eventToUpdate);
    updateUnrelatedTransferRecordsFromThePreviousEvent(previousEvent, eventToUpdate);
  }

  @SuppressWarnings("Duplicates")
  private void updateTransferRecords(ShareholdingEvent previousEvent,
      ShareholdingEvent eventToUpdate) {
    ShareholdingRecord lastSenderRecord = null;
    ShareholdingRecord lastReceiverRecord = null;
    for (ShareholdingRecord previousRecord : previousEvent.getShareholdingRecords()) {
      boolean isSenderRecord = getNotNull(
          previousRecord.getShareholder().getShareholderDetails()).getId()
          .equals(getNotNull(eventToUpdate.getHeader().getTransferFrom()).getId());
      boolean isReceiverRecord = getNotNull(
          previousRecord.getShareholder().getShareholderDetails()).getId()
          .equals(getNotNull(eventToUpdate.getHeader().getTransferTo()).getId());
      if (isSenderRecord) {
        lastSenderRecord = previousRecord;
      }
      if (isReceiverRecord) {
        lastReceiverRecord = previousRecord;
      }
    }
    for (ShareholdingRecord recordToUpdate : eventToUpdate.getShareholdingRecords()) {
      boolean isSenderRecord = getNotNull(
          recordToUpdate.getShareholder().getShareholderDetails()).getId()
          .equals(getNotNull(eventToUpdate.getHeader().getTransferFrom()).getId());
      boolean isReceiverRecord = getNotNull(
          recordToUpdate.getShareholder().getShareholderDetails()).getId()
          .equals(getNotNull(eventToUpdate.getHeader().getTransferTo()).getId());
      if (isSenderRecord) {
        recordToUpdate.setNumberOfShares(
            lastSenderRecord.getNumberOfShares() - eventToUpdate.getHeader().getTransferAmount());
        recordToUpdate.setSharesPercentage(
            recordToUpdate.getNumberOfShares() / eventToUpdate.getTotalShares());
      }
      if (isReceiverRecord) {
        recordToUpdate.setNumberOfShares(
            lastReceiverRecord.getNumberOfShares() + eventToUpdate.getHeader().getTransferAmount());
        recordToUpdate.setSharesPercentage(
            recordToUpdate.getNumberOfShares() / eventToUpdate.getTotalShares());
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void updateUnrelatedTransferRecordsFromThePreviousEvent(ShareholdingEvent previousEvent,
      ShareholdingEvent eventToUpdate) {
    Map<Long, Double> shareholderToPreviousRecord = new HashMap<>();
    for (ShareholdingRecord previousRecord : previousEvent.getShareholdingRecords()) {
      shareholderToPreviousRecord.put(previousRecord.getShareholder().getId(),
          previousRecord.getNumberOfShares());
    }
    for (ShareholdingRecord recordToUpdate : eventToUpdate.getShareholdingRecords()) {
      boolean isSenderRecord = getNotNull(
          recordToUpdate.getShareholder().getShareholderDetails()).getId()
          .equals(getNotNull(eventToUpdate.getHeader().getTransferFrom()).getId());
      boolean isReceiverRecord = getNotNull(
          recordToUpdate.getShareholder().getShareholderDetails()).getId()
          .equals(getNotNull(eventToUpdate.getHeader().getTransferTo()).getId());
      if (!isSenderRecord && !isReceiverRecord) {
        recordToUpdate.setNumberOfShares(
            shareholderToPreviousRecord.get(recordToUpdate.getShareholder().getId()));
        if ((recordToUpdate.getNumberOfShares() == null)) {
          recordToUpdate.setSharesPercentage(null);
        } else {
          recordToUpdate.setSharesPercentage(
              recordToUpdate.getNumberOfShares() / eventToUpdate.getTotalShares());
        }
      }
    }
  }

  private AfricinvestEntityDto getNotNull(AfricinvestEntitySummary summary) {
    if (summary != null) {
      return africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(summary);
    } else {
      return new AfricinvestEntityDto(-1L, "Other Shareholders", AfricinvestEntityEnumType.OTHER);
    }
  }

  @Override
  public Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> extractChildrenPercentagesByEvent(
      Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder,
      List<ShareholdingEventDto> events) {
    Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> result = new HashMap<>();
    for (ShareholdingEventDto event : events) {
      result.put(event, new HashMap<Long, List<ShareholdingRecordDto>>());
      for (Long parentId : shareholdersOfAShareholder.keySet()) {
        result.get(event).put(parentId, new ArrayList<ShareholdingRecordDto>());
      }
      for (Map.Entry<Long, List<ShareholdingRecordDto>> dict : result.get(event).entrySet()) {
        AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(
            dict.getKey()).orElse(null);
        if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
          ShareholdingEvent shareholdingEvent = getLastShareholdingEventByCompanyAndGivenDate(
              dict.getKey(), event.getDate());
          if (shareholdingEvent != null) {
            dict.getValue()
                .addAll(shareholdingMapper.shareholdingRecordListToShareholdingRecordDtoList(
                    shareholdingEvent.getShareholdingRecords()));
          }
        } else if (summary.getType().equals(AfricinvestEntityEnumType.SPV)) {
          ShareholdingEvent shareholdingEvent = getLastShareholdingEventBySpvAndGivenDate(
              dict.getKey(), event.getDate());
          if (shareholdingEvent != null) {
            dict.getValue()
                .addAll(shareholdingMapper.shareholdingRecordListToShareholdingRecordDtoList(
                    shareholdingEvent.getShareholdingRecords()));
          }

        }
      }
    }
    return result;
  }

  private AfricinvestEntityEnumType getEntityType(ShareholdingEntity entity) {
    return entity.getSummary().getType();
  }

  public ShareholdingEvent getLastShareholdingEventByCompanyAndGivenDate(Long companyId,
      Date date) {
    List<ShareholdingEvent> shareholdingEvents = shareholdingEventRepository.findLastByCompanyIdAndGivenDate(
        companyId, date, PageRequest.of(0, 1));
    if (shareholdingEvents.isEmpty()) {
      return null;
    }
    return shareholdingEvents.get(0);
  }

  private ShareholdingEvent getLastShareholdingEventBySpvAndGivenDate(Long companyId, Date date) {
    List<ShareholdingEvent> shareholdingEvents = shareholdingEventRepository.findLastBySPVIdAndGivenDate(
        companyId, date, PageRequest.of(0, 1));
    if (shareholdingEvents.isEmpty()) {
      return null;
    }
    return shareholdingEvents.get(0);
  }

  @Override
  @Transactional
  public List<ShareholdingEvent> getAllShareholdingEventsByEntityAndCaptableName(
      ShareholdingEntity entity, Integer revisionId, String name) {
    List<ShareholdingEvent> shareholdingEvents = new ArrayList<>();

    if (getEntityType(entity) == AfricinvestEntityEnumType.COMPANY) {
      shareholdingEvents = findAllEventsByCompanyAndCaptableNameFromRepository((Company) entity,
          revisionId, name);
    } else if (getEntityType(entity) == AfricinvestEntityEnumType.SPV) {
      shareholdingEvents = findAllEventsBySPVFromRepository((SPV) entity, revisionId);
    }
    return shareholdingEvents;
  }

  List<ShareholdingEvent> findAllEventsByCompanyAndCaptableNameFromRepository(Company company,
      Integer revisionId, String name) {
    if (revisionId == null) {
      return name != null ? shareholdingEventRepository.findAllEventsByCompanyAndCaptableName(
          company, name) : shareholdingEventRepository.findAllEventsByCompany(
          company);

    } else {
      List<ShareholdingEvent> result = new ArrayList<>();
      CapTable capTable = capTableRepository.findByNameAndCompany(name, company).orElse(null);
      if (capTable != null) {
        result = companyRepository.findAllEventsByCompanyAndCaptableNameAtSpecificRevision(
            revisionId, capTable.getId(), name);
      }
      return result;
    }
  }

  List<ShareholdingEvent> findAllEventsBySPVFromRepository(SPV spv, Integer revisionId) {
    if (revisionId == null) {
      return shareholdingEventRepository.findAllEventsBySPV(spv);
    } else {
      return spvRepository.findAllEventsBySPVAtSpecificRevision(spv.getId(), revisionId);
    }
  }

  @Override
  @Transactional
  public ShareholdingTableDto deleteEvent(Long dealId, Long eventToRemoveId,
      AfricinvestEntityEnumType entityType, String name)
      throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingEvent eventToRemove = shareholdingEventRepository.findById(eventToRemoveId)
        .orElse(null);
    ShareholdingEntity shareholdingEntity = null;
    if (entityType == AfricinvestEntityEnumType.COMPANY) {
      shareholdingEntity = eventToRemove.getCapTable().getCapitalization().getCompany();
    } else if (entityType == AfricinvestEntityEnumType.SPV) {
      shareholdingEntity = eventToRemove.getSpv();
    }
    ShareholdingEvent justBeforeEventToRemove = getPreviousEventByEntityAndEvent(shareholdingEntity,
        eventToRemove);
    doTheHorizontalCalculation(shareholdingEntity, eventToRemove, justBeforeEventToRemove);
    for (ShareholdingRecord record : eventToRemove.getShareholdingRecords()) {
      List<ShareholdingRecord> recordToRemove = new ArrayList<>();
      for (ShareholdingRecord shRecord : record.getShareholder().getShareholdingRecords()) {
        if (record.getId().equals(shRecord.getId())) {
          recordToRemove.add(shRecord);
        }
      }
      record.getShareholder().getShareholdingRecords().removeAll(recordToRemove);
    }
    shareholdingRecordRepository.deleteAll(eventToRemove.getShareholdingRecords());
    ShareholdingEventHeader eventHeader = shareholdingEventHeaderRepository.findById(
        eventToRemove.getHeader().getId()).orElse(null);
    shareholdingEventRepository.deleteById(eventToRemoveId);
    shareholdingSimpleParameterRepository.deleteAll(eventHeader.getShareholdingSimpleParameters());
    shareholdingEventHeaderRepository.deleteById(eventHeader.getId());
    return shareholdingService.getEntityShareholding(dealId, null, entityType, false, name);
  }

  private ShareholdingEvent getPreviousEventByEntityAndEvent(ShareholdingEntity entity,
      ShareholdingEvent shareholdingEvent) {
    List<ShareholdingEvent> shareholdingEvents = new ArrayList<>();
    if (getEntityType(entity) == AfricinvestEntityEnumType.COMPANY) {
      shareholdingEvents = shareholdingEventRepository.findPreviousEventByCompanyAndEvent(
          (Company) entity, shareholdingEvent.getDate(), shareholdingEvent);
    } else if (getEntityType(entity) == AfricinvestEntityEnumType.SPV) {
      shareholdingEvents = shareholdingEventRepository.findPreviousEventBySPVAndEvent((SPV) entity,
          shareholdingEvent.getDate(), shareholdingEvent);
    }
    ShareholdingEvent result = null;
    if (shareholdingEvents.isEmpty()) {
      return result;
    }
    for (ShareholdingEvent event : shareholdingEvents) {
      if (compareDatePartOnly(event.getDate(), shareholdingEvent.getDate()) < 0) {
        result = event;
        break;
      } else if (DateUtils.isSameDay(event.getDate(), shareholdingEvent.getDate())) {
        if (event.getId() < shareholdingEvent.getId()) {
          result = event;
          break;
        }
      }
    }
    return result;
  }

}
