package com.africinvest.erp.domain.commons;

import com.africinvest.erp.enumerations.AssigneeTypeEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
public class Assignee {

  @Id
  @GeneratedValue(
      generator = "AssigneeSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "AssigneeSequence",
      allocationSize = 10
  )
  private Long id;

  @OneToOne
  private AfricinvestEntity assignee;

  @Column
  private String name;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AssigneeTypeEnum type;

  public Assignee(AfricinvestEntity assignee, AssigneeTypeEnum type) {
    this.assignee = assignee;
    this.type = type;
  }

  public Assignee(AssigneeTypeEnum type) {
    this.type = type;
  }

  public Assignee(String name, AssigneeTypeEnum type) {
    this.name = name;
    this.type = type;
  }
}
