package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EntityConfigurationDto {

  private Long id;

  private List<AIUserDto> deletionReferredUsers;

  private List<AIUserDto> topManagementUsers;

  private List<AIUserDto> primaryAssessmentUsers;

  private AfricinvestEntityEnumType relatedEntityType;

  private boolean deleteValidationRequired;

  private List<AIUserDto> accessRightReferredUsers;

  private boolean accessRightValidationRequired;

  private boolean includeSuperAdminForDeleteValidation;

  private boolean includeSuperAdminForRbacValidation;

  private boolean taskOpportunityValidationRequired;

  public EntityConfigurationDto() {
    this.primaryAssessmentUsers = new ArrayList<>();
    this.topManagementUsers = new ArrayList<>();
    this.deletionReferredUsers = new ArrayList<AIUserDto>();
    this.accessRightReferredUsers = new ArrayList<AIUserDto>();
  }
}
