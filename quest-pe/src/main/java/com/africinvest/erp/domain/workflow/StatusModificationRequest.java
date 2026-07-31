package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.DealStatusEnum;
import java.util.Date;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class StatusModificationRequest {

  @ManyToOne
  private AIUser applicant;

  @OneToOne(fetch = FetchType.LAZY)
  private CheckList checkList;

  @Column
  private Date date;

  @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.ALL})
  private Deal deal;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private DealStatusEnum requestedStatus;

  @Column
  private Boolean validated;
}
