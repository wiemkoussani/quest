package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.SubsidiaryParmeterDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIUserProfileViewDto {

  private boolean backOffice;

  private String email;

  private String emailOutlook;

  private String firstName;

  private Long id;

  private DocumentDto imageDto;

  private boolean isPasswordOtlookDefined;

  private String lastName;

  private String login;

  private List<RoleDto> roles;

  private ParameterDto position;

  private OfficeDto office;

  private boolean superAdmin;

  private Date createdOn;

  private Date lastActivity;

  private UserAccountStatusEnum accountStatus;

  private PasswordStatusEnum passwordStatus;

  private Date temporaryAccessStartDate;

  private Date temporaryAccessEndDate;

  private Boolean temporaryAccess = false;

  private boolean locked;

  private boolean enabled;

  private String language;

  private Long companyId;

  private String companyTypeValue;

  private CustomWorkflowDto customWorkflow;

  private boolean isLockScreenEnabled;

  private Integer lockScreenInactivityDuration;

  private List<SubsidiaryParmeterDto> userSubSidiary;

  private boolean oktaUserActive = false;

  public AIUserProfileViewDto() {
    this.isPasswordOtlookDefined = false;
    this.roles = new ArrayList<RoleDto>();
  }
}
