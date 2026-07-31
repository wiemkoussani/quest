package com.africinvest.erp.domain.commons;

import com.africinvest.erp.enumerations.EmailEmissionStateEnum;
import jakarta.persistence.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class EmailEmission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private EmailEmissionStateEnum state;

  @Column
  private Date scheduledDate;

  @Column
  private Date sentDate;

  @Embedded
  private EmailDependencies dependencies;

  @Column
  private String title;

  @Column
  private Date creationDate;

  public EmailEmission() {
    this.creationDate = new Date();
  }

  public EmailEmission(String title) {
    this.creationDate = new Date();
    this.title = title;
  }

}
