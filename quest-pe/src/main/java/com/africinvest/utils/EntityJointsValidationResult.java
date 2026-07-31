package com.africinvest.utils;

import com.africinvest.erp.dto.configuration.ConflictedJointEntityDto;
import java.util.ArrayList;
import java.util.List;

public class EntityJointsValidationResult {

  private boolean deletable;

  private List<String> conflictedJointsEntityNames;

  private List<ConflictedJointEntityDto> conflictedJointsEntites;

  public EntityJointsValidationResult() {
    this.conflictedJointsEntityNames = new ArrayList<String>();
  }

  public boolean isDeletable() {
    return deletable;
  }

  public void setDeletable(boolean deletable) {
    this.deletable = deletable;
  }

  public List<String> getConflictedJointsEntityNames() {
    return conflictedJointsEntityNames;
  }

  public void setConflictedJointsWarningMsgs(List<String> conflictedJointsEntityNames) {
    this.conflictedJointsEntityNames = conflictedJointsEntityNames;
  }

  public List<ConflictedJointEntityDto> getConflictedJointsEntites() {
    return conflictedJointsEntites;
  }

  public void setConflictedJointsEntites(List<ConflictedJointEntityDto> conflictedJointsEntites) {
    this.conflictedJointsEntites = conflictedJointsEntites;
  }
}
