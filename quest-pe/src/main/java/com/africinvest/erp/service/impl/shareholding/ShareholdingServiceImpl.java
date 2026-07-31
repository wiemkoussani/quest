package com.africinvest.erp.service.impl.shareholding;

import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.COMPANY;

import com.africinvest.erp.converters.mappers.ShareholdingMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.shareholding.ShareholdingEntity;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.dto.shareholding.*;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingEventRepository;
import com.africinvest.erp.service.shareholding.IShareholdingEventService;
import com.africinvest.erp.service.shareholding.IShareholdingService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShareholdingServiceImpl implements IShareholdingService {

  public static final int PERCENTAGE_BASE = 100;
  public static final int SCALE_FACTOR = 100;
  private final CompanyRepository companyRepository;
  private final ShareholdingEventRepository shareholdingEventRepository;
  private final ShareholdingMapper shareholdingMapper;
  private final SPVRepository spvRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ShareholdingUtilsService shareholdingUtilsService;
  @Lazy
  @Autowired
  private IShareholdingEventService shareholdingEventService;

  /* ******************************** IMPORTANT ********************************************************************
   *    Use private method notNull(), In conditional statements that has contains types: AfricinvestEntitySummary
   *    or AfricinvestEntityDto.
   *
   *    The reason is that the "Other Shareholders" is represented with null
   *    in shareholderDetails associations. While the id is needed in some calculations.
   *
   *    TODO- Refactoring: Goal -->  get rid of getNotNull() method
   *    1- By storing a row in AfricinvestEntitySummary that represent "Other Shareholders" then
   *    add migration service for the prod environment to replace NULL with the new record OR
   *    2- Try to get rid of getNotNull by using Optional java feature.
   ************************************************************************************************************** */


  @Override
  @Transactional
  public ShareholdingTableDto getEntityShareholding(Long entityId, Integer revisionId,
      AfricinvestEntityEnumType entityType, boolean isLastEventOnly, String name)
      throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingTableDto result = new ShareholdingTableDto();
    ShareholdingEntity entity = shareholdingUtilsService.getEntity(entityId, revisionId, entityType);
    result.setShareholders(
        shareholdingMapper.shareholdersListToShareholderDtoList(entity.getShareholders(name)));
    List<ShareholdingEvent> events = shareholdingEventService.getAllShareholdingEventsByEntityAndCaptableName(
        entity, revisionId, name);
    result.setEvents(
        shareholdingMapper.shareholdingEventListToShareholdingEventDtoList(
            new ArrayList<>(events)));
    Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder = addChildren(
        result.getShareholders(), entity, name);
    if (isLastEventOnly && !result.getEvents().isEmpty()) {
      ShareholdingEventDto lastEvent = result.getEvents().get(result.getEvents().size() - 1);
      result.getEvents().clear();
      result.getEvents().add(lastEvent);
    }
    Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> childrenPercentageByShareholderIdGroupedByEvent = shareholdingEventService.extractChildrenPercentagesByEvent(
        shareholdersOfAShareholder, result.getEvents());
    calculateIndirectShareholdersShares(result.getShareholders(), result.getEvents(),
        childrenPercentageByShareholderIdGroupedByEvent);
    return result;
  }


  private void calculateIndirectShareholdersShares(List<ShareholderDto2> shareholders,
      List<ShareholdingEventDto> events,
      Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> childrenPercentageByShareholderIdGroupedByEvent) {
    for (ShareholdingEventDto event : events) {
      for (ShareholderDto2 shareholder : shareholders) {
        if (!shareholder.getIndirectShareholdersList().isEmpty()) {
          ShareholdingRecordDto parentRecordDto = fetchRecordByShareholder(shareholder,
              event.getShareholdingRecords());
          calculateIndirectSharesInEvent(event, shareholder,
              childrenPercentageByShareholderIdGroupedByEvent.get(event), parentRecordDto);
        }
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void calculateIndirectSharesInEvent(ShareholdingEventDto event, ShareholderDto2 parent,
      Map<Long, List<ShareholdingRecordDto>> dict, ShareholdingRecordDto parentRecord) {
    for (ShareholderDto2 indirectShareholder : parent.getIndirectShareholdersList()) {
      IndirectRecordsByEventDto indirectRecord = new IndirectRecordsByEventDto();
      indirectRecord.setEvent(event);
      ShareholdingRecordDto childRecordDto = fetchRecordByShareholder(indirectShareholder,
          dict.get(parent.getShareholderInfo().getId()));
      if (parentRecord != null && parentRecord.getSharesPercentage() != null
          && parentRecord.getNumberOfShares() != null && childRecordDto != null
          && childRecordDto.getSharesPercentage() != null) {
        indirectRecord.setSharesPercentage(
            SCALE_FACTOR * (parentRecord.getSharesPercentage() / PERCENTAGE_BASE) * (childRecordDto.getSharesPercentage()
                / PERCENTAGE_BASE));
        indirectRecord.setNumberOfShares(childRecordDto.getNumberOfShares());
      }
      indirectShareholder.getIndirectRecordsByEventDto().add(indirectRecord);
      if (!indirectShareholder.getIndirectShareholdersList().isEmpty()) {
        calculateIndirectSharesInEvent(event, indirectShareholder, dict, indirectRecord);
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void calculateIndirectSharesInEvent(ShareholdingEventDto event, ShareholderDto2 parent,
      Map<Long, List<ShareholdingRecordDto>> dict, IndirectRecordsByEventDto parentRecord) {
    for (ShareholderDto2 indirectShareholder : parent.getIndirectShareholdersList()) {
      IndirectRecordsByEventDto indirectRecord = new IndirectRecordsByEventDto();
      indirectRecord.setEvent(event);
      ShareholdingRecordDto childRecordDto = fetchRecordByShareholder(indirectShareholder,
          dict.get(parent.getShareholderInfo().getId()));
      if (parentRecord != null && parentRecord.getSharesPercentage() != null
          && parentRecord.getNumberOfShares() != null && childRecordDto != null
          && childRecordDto.getSharesPercentage() != null) {
        indirectRecord.setSharesPercentage(
            SCALE_FACTOR * (parentRecord.getSharesPercentage() / PERCENTAGE_BASE) * (childRecordDto.getSharesPercentage()
                / PERCENTAGE_BASE));
        indirectRecord.setNumberOfShares(childRecordDto.getNumberOfShares());
      }
      indirectShareholder.getIndirectRecordsByEventDto().add(indirectRecord);
      if (!indirectShareholder.getIndirectShareholdersList().isEmpty()) {
        calculateIndirectSharesInEvent(event, indirectShareholder, dict, indirectRecord);
      }
    }
  }

  private ShareholdingRecordDto fetchRecordByShareholder(ShareholderDto2 indirectShareholder,
      List<ShareholdingRecordDto> shareholdingRecordDtos) {
    ShareholdingRecordDto result = null;
    for (ShareholdingRecordDto shareholdingRecordDto : shareholdingRecordDtos) {
      if (shareholdingRecordDto.getShareholder().getShareholderInfo().getId()
          .equals(indirectShareholder.getShareholderInfo().getId())) {
        result = shareholdingRecordDto;
      }
    }
    return result;
  }

  private Map<Long, List<ShareholderDto2>> addChildren(List<ShareholderDto2> shareholders,
      ShareholdingEntity entity, String name) {
    Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder = new HashMap<>();
    extractChildren(shareholders, shareholdersOfAShareholder, name);
    Stack<Long> ancestors = new Stack<>();
    ancestors.add(entity.getId());
    addShareholdersTree(shareholders, shareholdersOfAShareholder, ancestors);
    return shareholdersOfAShareholder;
  }

  private void addShareholdersTree(List<ShareholderDto2> shareholders,
      Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder, Stack<Long> ancestors) {
    for (ShareholderDto2 shareholder : shareholders) {
      boolean hasChildren = shareholdersOfAShareholder.containsKey(
          shareholder.getShareholderInfo().getId());
      if (hasChildren && ancestors.search(shareholder.getShareholderInfo().getId()) == -1) {
        List<ShareholderDto2> indirectShareholders = cloneShareholdersDtoList(
            shareholdersOfAShareholder.get(shareholder.getShareholderInfo().getId()));
        shareholder.getIndirectShareholdersList().addAll(indirectShareholders);
        ancestors.add(shareholder.getShareholderInfo().getId());
        addShareholdersTree(shareholder.getIndirectShareholdersList(), shareholdersOfAShareholder,
            ancestors);
      }
    }
    if (!ancestors.isEmpty()) {
      ancestors.pop();
    }
  }

  private List<ShareholderDto2> cloneShareholdersDtoList(List<ShareholderDto2> shareholderDto2s) {
    List<ShareholderDto2> result = new ArrayList<>();
    for (ShareholderDto2 origin : shareholderDto2s) {
      ShareholderDto2 copy = new ShareholderDto2();
      copy.setId(origin.getId());
      copy.setShareholderInfo(origin.getShareholderInfo());
      copy.setSharesCount(origin.getSharesCount());
      copy.setSharesPercentage(origin.getSharesPercentage());
      if (!copy.getIndirectShareholdersList().isEmpty()) {
        copy.setIndirectShareholdersList(
            cloneShareholdersDtoList(origin.getIndirectShareholdersList()));
      }
      result.add(copy);
    }
    return result;
  }

  private void extractChildren(List<ShareholderDto2> shareholders,
      Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder, String name) {
    for (ShareholderDto2 shareholder : shareholders) {
      if (isCompanyOrSPV(shareholder)) {
        ShareholdingEntity entity = null;
        if (shareholder.getShareholderInfo().getType() == COMPANY) {
          entity = companyRepository.findById(shareholder.getShareholderInfo().getId())
              .orElse(null);
        } else if (shareholder.getShareholderInfo().getType() == AfricinvestEntityEnumType.SPV) {
          entity = spvRepository.findById(shareholder.getShareholderInfo().getId()).orElse(null);
        }
        if (entity != null && !entity.getShareholders(name).isEmpty()
            && !shareholdersOfAShareholder.containsKey(entity.getId())) {
          shareholdersOfAShareholder.put(entity.getId(),
              shareholdingMapper.shareholdersListToShareholderDtoList(
                  entity.getShareholders(name)));
          extractChildren(
              shareholdingMapper.shareholdersListToShareholderDtoList(entity.getShareholders(name)),
              shareholdersOfAShareholder, name);
        }
      }
    }
  }

  private boolean isCompanyOrSPV(ShareholderDto2 shareholder) {
    return (shareholder.getShareholderInfo().getType() != null) && (
        shareholder.getShareholderInfo().getType().equals(COMPANY)
            || shareholder.getShareholderInfo().getType().equals(AfricinvestEntityEnumType.SPV));
  }


  @Override
  public ShareholdingTableDto getEntityShareholding(Long entityId,
      AfricinvestEntityEnumType entityType, Long eventId, String name)
      throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingTableDto result = new ShareholdingTableDto();
    ShareholdingEntity entity = shareholdingUtilsService.getEntity(entityId, 0, entityType);
    result.setShareholders(
        shareholdingMapper.shareholdersListToShareholderDtoList(entity.getShareholders(name)));
    List<ShareholdingEvent> events = new ArrayList<>();
    events.add(shareholdingEventRepository.findById(eventId).orElseThrow());
    result.setEvents(
        shareholdingMapper.shareholdingEventListToShareholdingEventDtoList(
            new ArrayList<>(events)));
    Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder = addChildren(
        result.getShareholders(), entity, name);
    if (!result.getEvents().isEmpty()) {
      ShareholdingEventDto lastEvent = result.getEvents().get(result.getEvents().size() - 1);
      result.getEvents().clear();
      result.getEvents().add(lastEvent);
    }
    Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> childrenPercentageByShareholderIdGroupedByEvent = extractChildrenPercentagesByEvent(
        shareholdersOfAShareholder, result.getEvents());
    calculateIndirectShareholdersShares(result.getShareholders(), result.getEvents(),
        childrenPercentageByShareholderIdGroupedByEvent);
    return result;
  }

  private Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> extractChildrenPercentagesByEvent(
      Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder,
      List<ShareholdingEventDto> events) {
    Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> result = new HashMap<>();
    for (ShareholdingEventDto event : events) {
      result.put(event, new HashMap<>());
      for (Long parentId : shareholdersOfAShareholder.keySet()) {
        result.get(event).put(parentId, new ArrayList<>());
      }
      for (Map.Entry<Long, List<ShareholdingRecordDto>> dict : result.get(event).entrySet()) {
        AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(
            dict.getKey()).orElseThrow();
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

  private ShareholdingEvent getLastShareholdingEventByCompanyAndGivenDate(Long companyId,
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
}


