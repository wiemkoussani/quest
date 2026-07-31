package com.africinvest.erp.dto.process;

import com.africinvest.erp.domain.workflow.UpdateDocumentRequest;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class UpdateDocumentTaskDto extends TaskDto implements
    TaskBuilder<UpdateDocumentRequest, UpdateDocumentTaskDto> {

//    private Long id;

  private Long editDocumentTaskId;

  private String deal;

  private String process;

  private String step;

//    private Date creationDate;

//    private Boolean delegated;

  private ProcessTaskTypeEnum processType;

//    private Boolean archived;

  private String processDescription;

  private String stepDescription;

  private DocumentDto toBeObsolete;

  private List<DocumentDto> recentVersionList;

  private int currentStepRank;

  private int totalProcessStep;

//    private AIUserDto createdBy;

  private Set<AIUserDto> validators;

  private boolean isRemovable = false;

//    public Long getId() {
//        return id;
//    }
//
//    public void setId(Long id) {
//        this.id = id;
//    }

  public UpdateDocumentTaskDto() {
    this.recentVersionList = new ArrayList<>();
  }

  public Long getEditDocumentTaskId() {
    return editDocumentTaskId;
  }

  public void setEditDocumentTaskId(Long editDocumentTaskId) {
    this.editDocumentTaskId = editDocumentTaskId;
  }

  public String getDeal() {
    return deal;
  }

  public void setDeal(String deal) {
    this.deal = deal;
  }

  public String getProcess() {
    return process;
  }

  public void setProcess(String process) {
    this.process = process;
  }

  public String getStep() {
    return step;
  }

  public void setStep(String step) {
    this.step = step;
  }

//    public Date getCreationDate() {
//        return creationDate;
//    }
//
//    public void setCreationDate(Date creationDate) {
//        this.creationDate = creationDate;
//    }
//
//    public Boolean getDelegated() {
//        return delegated;
//    }
//
//    public void setDelegated(Boolean delegated) {
//        this.delegated = delegated;
//    }

  public ProcessTaskTypeEnum getProcessType() {
    return processType;
  }

  public void setProcessType(ProcessTaskTypeEnum processType) {
    this.processType = processType;
  }

//    public Boolean getArchived() {
//        return archived;
//    }
//
//    public void setArchived(Boolean archived) {
//        this.archived = archived;
//    }

  public String getProcessDescription() {
    return processDescription;
  }

  public void setProcessDescription(String processDescription) {
    this.processDescription = processDescription;
  }

  public String getStepDescription() {
    return stepDescription;
  }

  public void setStepDescription(String stepDescription) {
    this.stepDescription = stepDescription;
  }

  public int getCurrentStepRank() {
    return currentStepRank;
  }

  public void setCurrentStepRank(int currentStepRank) {
    this.currentStepRank = currentStepRank;
  }

  public int getTotalProcessStep() {
    return totalProcessStep;
  }

  public void setTotalProcessStep(int totalProcessStep) {
    this.totalProcessStep = totalProcessStep;
  }

  public DocumentDto getToBeObsolete() {
    return toBeObsolete;
  }

  public void setToBeObsolete(DocumentDto toBeObsolete) {
    this.toBeObsolete = toBeObsolete;
  }

  public List<DocumentDto> getRecentVersionList() {
    return recentVersionList;
  }

  public void setRecentVersionList(List<DocumentDto> recentVersionList) {
    this.recentVersionList = recentVersionList;
  }

//    public AIUserDto getCreatedBy() {
//        return createdBy;
//    }
//
//    public void setCreatedBy(AIUserDto createdBy) {
//        this.createdBy = createdBy;
//    }

  public Set<AIUserDto> getValidators() {
    return validators;
  }

  public void setValidators(Set<AIUserDto> validators) {
    this.validators = validators;
  }

  public boolean isRemovable() {
    return isRemovable;
  }

  public void setRemovable(boolean removable) {
    isRemovable = removable;
  }

}
