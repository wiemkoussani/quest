package com.africinvest.erp.domain.task;

import com.africinvest.erp.enumerations.TaskStatusEnum;
import jakarta.persistence.*;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class DeliverableTaskInstanceValidationStatusHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private DeliverableTaskInstance deliverableTaskInstance;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TaskStatusEnum status;

  @Column(columnDefinition = "TEXT")
  private String comment;

  @Column
  private Date changeDate;

}
