package com.africinvest.integration.affinity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.GenericGenerator;

@Entity
public class ConflictingFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String targetEntity;

  @Column
  private Long targetEntityId;

  @Column
  private String fieldName;

  @Column
  private String crunchBaseValue;

  @Column
  private String pitchbookValue;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTargetEntity() {
    return targetEntity;
  }

  public void setTargetEntity(String targetEntity) {
    this.targetEntity = targetEntity;
  }

  public Long getTargetEntityId() {
    return targetEntityId;
  }

  public void setTargetEntityId(Long targetEntityId) {
    this.targetEntityId = targetEntityId;
  }

  public String getFieldName() {
    return fieldName;
  }

  public void setFieldName(String fieldName) {
    this.fieldName = fieldName;
  }

  public String getCrunchBaseValue() {
    return crunchBaseValue;
  }

  public void setCrunchBaseValue(String crunchBaseValue) {
    this.crunchBaseValue = crunchBaseValue;
  }

  public String getPitchbookValue() {
    return pitchbookValue;
  }

  public void setPitchbookValue(String pitchbookValue) {
    this.pitchbookValue = pitchbookValue;
  }
}
