package com.africinvest.erp.dto.process;

import com.africinvest.erp.domain.workflow.UploadArtifactTask;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;

import java.util.ArrayList;
import java.util.List;

public class UploadArtifactTaskGroupHeaderDto extends TaskDto implements
    TaskBuilder<UploadArtifactTask, UploadArtifactTaskGroupHeaderDto> {

  private String deal;

  private String process;

  private String step;

  private List<Long> uploadArtifactTaskIdList;

//	private Date creationDate;
//
//	private Boolean delegated;

  private AIUserDto delegateUser;

  private ProcessTaskTypeEnum processType;

//	private Long id;
//
//	private Boolean archived;

  public UploadArtifactTaskGroupHeaderDto() {
    this.uploadArtifactTaskIdList = new ArrayList<>();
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

  public String getDeal() {
    return deal;
  }

  public void setDeal(String deal) {
    this.deal = deal;
  }

  public List<Long> getUploadArtifactTaskIdList() {
    return uploadArtifactTaskIdList;
  }

  public void setUploadArtifactTaskIdList(List<Long> uploadArtifactTaskIdList) {
    this.uploadArtifactTaskIdList = uploadArtifactTaskIdList;
  }

  public void addUploadArtifactTaskId(Long id) {
    this.uploadArtifactTaskIdList.add(id);
  }

//	public Date getCreationDate() {
//		return creationDate;
//	}
//
//	public void setCreationDate(Date creationDate) {
//		this.creationDate = creationDate;
//	}
//
//	public Boolean getDelegated() {
//		return delegated;
//	}
//
//	public void setDelegated(Boolean delegated) {
//		this.delegated = delegated;
//	}

  public ProcessTaskTypeEnum getProcessType() {
    return processType;
  }

  public void setProcessType(ProcessTaskTypeEnum processType) {
    this.processType = processType;
  }

  public AIUserDto getDelegateUser() {
    return delegateUser;
  }

  public void setDelegateUser(AIUserDto delegateUser) {
    this.delegateUser = delegateUser;
  }

//	public Long getId() {
//		return id;
//	}
//
//	public void setId(Long id) {
//		this.id = id;
//	}
//
//	public Boolean getArchived() {
//		return archived;
//	}
//
//	public void setArchived(Boolean archived) {
//		this.archived = archived;
//	}

}
