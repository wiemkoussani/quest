package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.TaskTypeEnum;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class DelegationTask {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser sender;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser delegate;

  @Column
  private Date creationDate;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TaskTypeEnum tasktype;

  @Column
  private Long taskId;

  @Column
  private String description;

  public DelegationTask() {
  }
}
