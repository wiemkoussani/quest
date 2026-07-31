package com.africinvest.erp.domain.notice;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Audited
@Getter
@Setter
public class Notice {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String subject;

  @Column
  private Date issueDate;

  @Column
  private Date dueDate;

  @ManyToOne(fetch = FetchType.LAZY)
  private Fund fund;

  @OneToMany(targetEntity = Drawdown.class, mappedBy = "notice")
  private List<Drawdown> drawdownList;

  @Column(columnDefinition = "TEXT")
  private String purpose;

  @ManyToMany(targetEntity = Investor.class)
  @JoinTable(name = "NOTICE_INVESTORS", joinColumns = @JoinColumn(name = "NOTICE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INVESTOR_ID", referencedColumnName = "id"))
  private List<Investor> contributors;

  public Notice() {
    this.drawdownList = new ArrayList<>();
    this.contributors = new ArrayList<>();
  }
}
