package com.africinvest.erp.service.impl.shareholding;

import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.domain.shareholding.ShareholdingEntity;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.shareholding.ShareholdingRecord;
import com.africinvest.erp.dto.shareholding.ShareholdingEventDto;
import com.africinvest.erp.dto.shareholding.ShareholdingRecordDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.shareholding.ShareholderRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingEventRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingRecordRepository;
import com.africinvest.erp.service.shareholding.IShareholdingEventService;
import com.africinvest.erp.service.shareholding.IShareholdingRecordService;
import com.africinvest.erp.service.shareholding.IShareholdingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShareholdingRecordsServiceImpl implements IShareholdingRecordService {

  public static final int SHARE_PERCENTAGE_BASE = 100;
  private final ShareholdingEventRepository shareholdingEventRepository;

  private final ShareholdingRecordRepository shareholdingRecordRepository;

  private final IShareholdingEventService shareholdingEventService;

  private final IShareholdingService shareholdingService;

  private final ShareholderRepository shareholderRepository;

  @Override
  @Transactional
  public ShareholdingTableDto editRecord(Long entityId, ShareholdingRecordDto shareholdingRecordDto,
                                         AfricinvestEntityEnumType entityType) throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingRecord record;
    Double delta;
    ShareholdingEvent event = shareholdingEventRepository.findById(
        shareholdingRecordDto.getEventId()).orElse(null);
    if (shareholdingRecordDto.getId() != null) {
      record = shareholdingRecordRepository.findById(shareholdingRecordDto.getId()).orElse(null);
      double newRecord = 0d, oldRecord = 0d;
      if (shareholdingRecordDto.getNumberOfShares() != null) {
        newRecord = shareholdingRecordDto.getNumberOfShares();
      }
      if (record.getNumberOfShares() != null) {
        oldRecord = record.getNumberOfShares();
      }
      delta = (newRecord - oldRecord);
      event.setTotalShares(event.getTotalShares() + delta);
    } else {
      record = new ShareholdingRecord();
      Shareholder shareholder = shareholderRepository.findById(
          shareholdingRecordDto.getShareholder().getId()).orElse(null);
      record.setShareholder(shareholder);
      shareholder.getShareholdingRecords().add(record);
      record.setShareholdingEvent(event);
      event.getShareholdingRecords().add(record);
      delta = shareholdingRecordDto.getNumberOfShares();
      if (delta == null) {
        delta = 0d;
      }
      event.setTotalShares(event.getTotalShares() + delta);
    }
    event.getShareholdingStat().setPostTotalShares(event.getTotalShares());
    event.getShareholdingStat().setPostSharePrice(
        event.getShareholdingStat().getPostInvestmentValuation() / event.getShareholdingStat()
            .getPostTotalShares());
    updateRightNeighbourPreEvent(event);
    record.setNumberOfShares(shareholdingRecordDto.getNumberOfShares());
    if (event.getShareholdingStat().getNewShareIssued() != null) {
      event.getShareholdingStat()
          .setNewShareIssued(event.getShareholdingStat().getNewShareIssued() + delta);
    }
    shareholdingEventService.calculateTotalAndSharesPercentage(event);
    if (record.getNumberOfShares() != null) {
      record.setSharesPercentage((record.getNumberOfShares() / event.getTotalShares()) * SHARE_PERCENTAGE_BASE);
    } else {
      record.setSharesPercentage(null);
    }
    shareholdingRecordRepository.save(record);
    return shareholdingService.getEntityShareholding(entityId, null, entityType, false,
        event.getCapTable().getName());
  }

  private void updateRightNeighbourPreEvent(ShareholdingEvent event) {
    ShareholdingEvent rightNeighbourEvent = findRightNeighbour(event);
    if (rightNeighbourEvent != null) {
      rightNeighbourEvent.getShareholdingStat()
          .setPreSharePrice(event.getShareholdingStat().getPostSharePrice());
      rightNeighbourEvent.getShareholdingStat()
          .setPreTotalShares(event.getShareholdingStat().getPostTotalShares());
      rightNeighbourEvent.getShareholdingStat()
          .setPreInvestmentValuation(event.getShareholdingStat().getPostInvestmentValuation());
      rightNeighbourEvent.getShareholdingStat().setNewShareIssued(
          rightNeighbourEvent.getShareholdingStat().getPostTotalShares()
              - rightNeighbourEvent.getShareholdingStat().getPreTotalShares());
    }
  }

  private ShareholdingEvent findRightNeighbour(ShareholdingEvent event) {
    List<ShareholdingEvent> result = shareholdingEventRepository.findRightNeighbour(
        event.getCapTable().getCapitalization().getCompany(), event.getId(), event.getDate(),
        PageRequest.of(0, 1));
    if (result.isEmpty()) {
      return null;
    } else {
      return result.get(0);
    }
  }

  @Override
  @Transactional
  public ShareholdingTableDto editAmount(Long dealId, Long eventId, ShareholdingEventDto eventReq,
                                         AfricinvestEntityEnumType entityType) throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingEvent event = shareholdingEventRepository.findById(eventId).orElse(null);
    Double oldAmount = event.getAmount();
    if (oldAmount == null) {
      oldAmount = 0d;
    }
    event.setAmount(eventReq.getAmount());
    Double newAmount = event.getAmount();
    if (newAmount == null) {
      newAmount = 0d;
    }
    if (event.getEventType() == ShareholdingEventTypeEnum.STOCK) {
      event.getShareholdingStat().setPostInvestmentValuation(
          event.getShareholdingStat().getPostInvestmentValuation() - oldAmount + newAmount);
      event.getShareholdingStat().setPostSharePrice(
          event.getShareholdingStat().getPostInvestmentValuation() / event.getShareholdingStat()
              .getPostTotalShares());

    }
    if (event.getEventType() == ShareholdingEventTypeEnum.CASHOUT) {
      event.getShareholdingStat().setPostInvestmentValuation(
          event.getShareholdingStat().getPostInvestmentValuation() + oldAmount - newAmount);
      event.getShareholdingStat().setPostSharePrice(
          event.getShareholdingStat().getPostInvestmentValuation() / event.getShareholdingStat()
              .getPostTotalShares());
    }
    if (event.getEventType() == ShareholdingEventTypeEnum.CONVERSION
        || event.getEventType() == ShareholdingEventTypeEnum.INCORPORATION
        || event.getEventType() == ShareholdingEventTypeEnum.INCREASE) {
      event.getShareholdingStat().setPostInvestmentValuation(
          event.getShareholdingStat().getPostInvestmentValuation() - oldAmount + newAmount);
      event.getShareholdingStat().setPostSharePrice(
          event.getShareholdingStat().getPostInvestmentValuation() / event.getShareholdingStat()
              .getPostTotalShares());
    }
    ShareholdingEntity entity = null;
    if (entityType == AfricinvestEntityEnumType.COMPANY) {
      entity = event.getCapTable().getCapitalization().getCompany();
    } else if (entityType == AfricinvestEntityEnumType.SPV) {
      entity = event.getSpv();
    }
    shareholdingEventService.doTheHorizontalCalculation(entity, event);
    return shareholdingService.getEntityShareholding(dealId, null, entityType, false,
        event.getCapTable().getName());
  }

}
