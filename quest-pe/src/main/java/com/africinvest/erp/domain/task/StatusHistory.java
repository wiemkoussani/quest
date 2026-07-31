package com.africinvest.erp.domain.task;

import com.africinvest.erp.enumerations.TaskStatusEnum;
import jakarta.persistence.*;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
public class StatusHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TaskStatusEnum status;
  @Column(columnDefinition = "TEXT")
  private String comment;
  @Column
  private Date changeDate;

  public StatusHistory(TaskStatusEnum status, String comment) {
    this.status = status;
    this.comment = comment;
  }

  @PrePersist
  void setChangeDate() {
    this.changeDate = new Date();
  }
}
