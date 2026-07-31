package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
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
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIUserListViewDto {

  boolean backOffice;

  private boolean disabled;

  @NotNull
  @Valid
  private String email;

  @NotBlank
  private String firstName;

  private Long id;

  private DocumentDto imageDto;

  @NotBlank
  private String lastName;

  @NotNull
  private String login;

  private boolean locked;

  private boolean enabled;

  private List<RoleDto> roles;

  private ParameterDto position;

  private OfficeDto office;

  private boolean isSuperAdmin;

  private Date createdOn;

  private Date lastActivity;

  private PasswordStatusEnum passwordStatus;

  private UserAccountStatusEnum accountStatus;

  private Date lastLoginDate;


  private String language;

  private CustomWorkflowDto customWorkflow;

  private Boolean temporaryAccess;

  private Date TemporaryAccessStartDate;

  private Date TemporaryAccessEndDate;

  private List<SubsidiaryParmeterDto> userSubSidiary;


//  private boolean oktaUserActive = false;

    public AIUserListViewDto() {
    this.roles = new ArrayList<RoleDto>();
  }

  @Deprecated
  public AIUser toAIUser() {
    AIUser aiUser = new AIUser();
    aiUser.setId(id);
    aiUser.setFirstName(firstName);
    aiUser.setLastName(lastName);
    aiUser.setEmail(email);
    aiUser.setLogin(login);
    // aiUser.setLocked(locked);
    aiUser.setEnabled(enabled);
    if (imageDto != null) {
      aiUser.setImage(imageDto.toDocument());
    }
    aiUser.setBackOffice(backOffice);
    if (!roles.isEmpty()) {
      for (RoleDto role : roles) {
        aiUser.getRoles().add(role.toRole());
      }
    }
    if (accountStatus != null) {
      aiUser.setAccountStatus(accountStatus);
    }
    if (passwordStatus != null) {
      aiUser.setPasswordStatus(passwordStatus);
    }
    if (lastLoginDate != null) {
      aiUser.setLastActivity(lastLoginDate);
    }
    if (createdOn != null) {
      aiUser.setCreationDate(createdOn);
    }
    aiUser.setTemporaryAccess(temporaryAccess);
    if (TemporaryAccessStartDate != null) {
      aiUser.setTemporaryAccessStartDate(TemporaryAccessStartDate);
    }
    if (TemporaryAccessEndDate != null) {
      aiUser.setTemporaryAccessEndDate(TemporaryAccessEndDate);
    }
    return aiUser;
  }
}
