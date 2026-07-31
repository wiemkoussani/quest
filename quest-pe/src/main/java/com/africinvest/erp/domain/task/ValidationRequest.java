package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.deal.DealLifeCycle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.StatusModificationRequest;
import com.africinvest.erp.enumerations.DealStatusEnum;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.envers.Audited;

@Entity
@Audited
public class ValidationRequest {

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser applicant;

  @Column
  private Date date;

  @Column
  private boolean hasMoreInformationRequest;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private DealLifeCycle process;

  @Column
  private String rejectionMessage;

  @Column
  private DealStatusEnum requestedStatus;

  @ManyToOne(fetch = FetchType.LAZY)
  private StatusModificationRequest statusModificationRequest;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser validator;

  @Column
  private Boolean validated;

  @Column
  private Boolean archived;

  public AIUser getApplicant() {
    return applicant;
  }

  public void setApplicant(AIUser applicant) {
    this.applicant = applicant;
  }

  public Date getDate() {
    return date;
  }

  public void setDate(Date date) {
    this.date = date;
  }

  public boolean isHasMoreInformationRequest() {
    return hasMoreInformationRequest;
  }

  public void setHasMoreInformationRequest(boolean hasMoreInformationRequest) {
    this.hasMoreInformationRequest = hasMoreInformationRequest;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public DealLifeCycle getProcess() {
    return process;
  }

  public void setProcess(DealLifeCycle process) {
    this.process = process;
  }

  public String getRejectionMessage() {
    return rejectionMessage;
  }

  public void setRejectionMessage(String rejectionMessage) {
    this.rejectionMessage = rejectionMessage;
  }

  public DealStatusEnum getRequestedStatus() {
    return requestedStatus;
  }

  public void setRequestedStatus(DealStatusEnum requestedStatus) {
    this.requestedStatus = requestedStatus;
  }

  public StatusModificationRequest getStatusModificationRequest() {
    return statusModificationRequest;
  }

  public void setStatusModificationRequest(StatusModificationRequest statusModificationRequest) {
    this.statusModificationRequest = statusModificationRequest;
  }

  public AIUser getValidator() {
    return validator;
  }

  public void setValidator(AIUser validator) {
    this.validator = validator;
  }

  public Boolean getValidated() {
    return validated;
  }

  public void setValidated(Boolean validated) {
    this.validated = validated;
  }

  public Boolean getArchived() {
    return archived;
  }

  public void setArchived(Boolean archived) {
    this.archived = archived;
  }
}
