package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.EntityChangeLogStatusEnum;
import com.africinvest.erp.enumerations.EntityTypeEnum;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class EntityChangeLogEvent {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date modficationDate;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private EntityTypeEnum entityType;

  @Column
  private Long entityId;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private EntityChangeLogStatusEnum status;

  @Column(columnDefinition = "TEXT")
  private String originalEntity;

  public EntityChangeLogEvent() {
  }
}
