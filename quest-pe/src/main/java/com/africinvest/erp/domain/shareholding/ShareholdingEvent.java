package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ShareholdingEvent implements Comparable<ShareholdingEvent> {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToMany(mappedBy = "shareholdingEvent")
  private List<ShareholdingRecord> shareholdingRecords = new ArrayList<>();

  @Column
  private Date date;

  @Enumerated(EnumType.STRING)
  private ShareholdingEventTypeEnum eventType;

  @Column
  private Double amount;

  @Column
  private Double capitalStock;


  @ManyToOne(fetch = FetchType.LAZY)
  private CapTable capTable;

  @ManyToOne(fetch = FetchType.LAZY)
  private SPV spv;

  @Column
  private Double totalShares;

  @Column
  private String label;

  @Column
  private String description;

  @Embedded
  private ShareholdingStat shareholdingStat;

  @OneToOne(fetch = FetchType.LAZY)
  private ShareholdingEventHeader header;

  public ShareholdingEvent(CapTable capTable) {
    this.capTable = capTable;
    this.date = new Date();
  }

  public ShareholdingEvent() {
    this.date = new Date();
  }

  @Override
  public int compareTo(ShareholdingEvent that) {
    if (this.date.after(that.getDate())) {
      return 1;
    }
    if (this.date.before(that.getDate())) {
      return -1;
    }
    if (this.id > that.getId()) {
      return 1;
    }
    if (this.id < that.getId()) {
      return -1;
    }
    return 0;
  }
}
