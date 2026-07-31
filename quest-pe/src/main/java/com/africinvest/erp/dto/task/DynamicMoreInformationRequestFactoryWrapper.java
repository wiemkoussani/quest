package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicMoreInformationRequestFactoryWrapper {

  private DynamicValidationRequest dynamicValidationRequest;

  private AIUser createdBy;

  private AIUser concerned;

  private String requestText;

  public DynamicMoreInformationRequestFactoryWrapper(
      DynamicValidationRequest dynamicValidationRequest,
      AIUser createdBy, AIUser concerned, String requestText) {
    this.dynamicValidationRequest = dynamicValidationRequest;
    this.createdBy = createdBy;
    this.concerned = concerned;
    this.requestText = requestText;
  }
}
