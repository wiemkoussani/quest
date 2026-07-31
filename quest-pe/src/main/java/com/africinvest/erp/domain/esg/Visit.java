package com.africinvest.erp.domain.esg;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.enumerations.DueDilMonitoringTypeEnum;
import com.africinvest.erp.enumerations.VisitQuestTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Visit {

  @Column
  private Date date;

  @Column
  private DueDilMonitoringTypeEnum dueDilMon;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private VisitQuestTypeEnum visitQues;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "VISIT_MADEBY", joinColumns = @JoinColumn(name = "VISIT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MADEBY_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> madeBy = new ArrayList<AfricinvestEntity>();
}
