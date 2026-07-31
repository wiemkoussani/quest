package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.dto.shareholding.AddNewShareholderDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ShareholdingRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Shareholder shareholder;

  @ManyToOne(fetch = FetchType.LAZY)
  private ShareholdingEvent shareholdingEvent;

  @Column
  private Double numberOfShares;

  @Column
  private Double sharesPercentage;

  public ShareholdingRecord() {
  }

  public ShareholdingRecord(Shareholder shareholder, ShareholdingEvent shareholdingEvent,
      AddNewShareholderDto addNewShareholderDto) {
    this.shareholder = shareholder;
    this.shareholdingEvent = shareholdingEvent;
    this.numberOfShares = addNewShareholderDto.getShareholder().getSharesCount();
  }

  public ShareholdingRecord(Shareholder shareholder, ShareholdingEvent transferEvent,
      Double transferAmount,
      ShareholdingEvent lastEvent, ShareholdingRecord lastRecord, boolean isSender) {
    this.shareholder = shareholder;
    this.shareholdingEvent = transferEvent;
    if (isSender) {
      Double newNumberOfShares = lastRecord.getNumberOfShares() - transferAmount;
      this.sharesPercentage = newNumberOfShares / lastEvent.getTotalShares();
      this.numberOfShares = newNumberOfShares;
    } else {
      Double newNumberOfShares;
      if (lastRecord != null) {
        newNumberOfShares = (lastRecord.getNumberOfShares() != null)
            ? lastRecord.getNumberOfShares() + transferAmount
            : transferAmount;
        this.sharesPercentage = newNumberOfShares / lastEvent.getTotalShares();
        this.numberOfShares = newNumberOfShares;
      } else {
        this.sharesPercentage = transferAmount / lastEvent.getTotalShares();
        this.numberOfShares = transferAmount;
      }

    }
    // this.numberOfShares = shareholder.sgetSharesCount();
    // this.sharesPercentage =
    // addNewOperationDto.getShareholder().getSharesPercentage();
  }

}
