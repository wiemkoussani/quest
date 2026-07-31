package com.africinvest.integration.affinity;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.GenericGenerator;

@Entity
public class AffinityTask {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date date;

  @Enumerated(EnumType.STRING)
  private ActionTypeEnum actionType;

  @Column
  private String body;

  @Enumerated(EnumType.STRING)
  private TaskStateEnum state;

  @Column
  private String ReasonOfFailure;

  @Column
  private String targetEntity;

  @Column
  private Long targetEntityId;

  @Column
  private String fieldName;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Date getDate() {
    return date;
  }

  public void setDate(Date date) {
    this.date = date;
  }

  public ActionTypeEnum getActionType() {
    return actionType;
  }

  public void setActionType(ActionTypeEnum actionType) {
    this.actionType = actionType;
  }

  public String getBody() {
    return body;
  }

  public void setBody(String body) {
    this.body = body;
  }

  public TaskStateEnum getState() {
    return state;
  }

  public void setState(TaskStateEnum state) {
    this.state = state;
  }

  public String getReasonOfFailure() {
    return ReasonOfFailure;
  }

  public void setReasonOfFailure(String reasonOfFailure) {
    ReasonOfFailure = reasonOfFailure;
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
}
