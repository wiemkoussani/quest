package com.africinvest.erp.domain.notice;

import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Drawdown {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column
  private int orderInNotice;

  @Column
  private Date date;

  @ManyToOne
  private Notice notice;

  @OneToMany(targetEntity = DrawdownSubType.class, mappedBy = "drawdown", cascade = {
      CascadeType.REMOVE})
  private Set<DrawdownSubType> drawdownSubTypeList = new HashSet<>();

  @OneToMany(targetEntity = DrawdownDistributionStats.class, mappedBy = "drawdown", cascade = {
      CascadeType.REMOVE})
  private Set<DrawdownDistributionStats> stats = new HashSet<>();

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private NoticeSubTypeEnum type;

}
