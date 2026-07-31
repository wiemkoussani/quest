package com.africinvest.erp.domain.company;

import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.enumerations.AlertStatusEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import com.africinvest.erp.enumerations.SpecificAlertTypeEnum;
import jakarta.persistence.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Getter
@Setter
public class AlertNotification {

  @Id
  @GeneratedValue(
      generator = "AlertNotifSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "AlertNotifSequence",
      allocationSize = 10
  )
  private Long id;

  @Column
  private String subject;

  @Lob
  @Column(columnDefinition = "LONGTEXT")
  private String description;

  @Column
  private Date creationDate;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private SpecificAlertTypeEnum alertType;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private GenericAlertTypeEnum genericType;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AlertStatusEnum status;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AlertStateEnum state;

  public AlertNotification() {
  }
}
