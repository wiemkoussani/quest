package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class ShareholdingSPV implements Comparable<ShareholdingSPV> {

  @ManyToOne
  private SPV spv;

  @Column
  private Date date;

  @Column
  private String description;

  @Column
  private Double hold;

  @Column
  private Double expected;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Long sharesCount;

  @OneToOne
  private AfricinvestEntity shareholder;

  @ManyToOne
  private Parameter type;

  @Column
  private String comment;

  @OneToMany
  private List<Document> documents = new ArrayList<Document>();

  @Override
  public int compareTo(ShareholdingSPV shareholdingSpv) {
    Long thisDateMillis = this.date.getTime();
    Long sndShareholdingDateMillis = shareholdingSpv.getDate().getTime();
    Long difference = thisDateMillis - sndShareholdingDateMillis;
    return difference.intValue();
  }
}
