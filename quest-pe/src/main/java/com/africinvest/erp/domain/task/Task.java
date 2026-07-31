package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import jakarta.persistence.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
public class Task {

  @Id
  @GeneratedValue(
      generator = "TaskSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "TaskSequence",
      allocationSize = 10
  )

  private Long id;

  @Column
  private String subject;

  @Column
  private String description;

  @Column
  private Date creationDate;

  @Column
  private Date deadline;

  @ManyToOne
  private AIUser createdBy;

  @Column(columnDefinition = "boolean default false")
  private Boolean delegated;

  @Column(columnDefinition = "boolean default false")
  private Boolean archived;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private SpecificTaskTypeEnum specificType;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TaskStatusEnum status;

  public Task() {
  }

  public boolean isValidated() {
    return this.status.equals(TaskStatusEnum.VALIDATED);
  }

  public boolean isRejected() {
    return this.status.equals(TaskStatusEnum.REJECTED);
  }

}
