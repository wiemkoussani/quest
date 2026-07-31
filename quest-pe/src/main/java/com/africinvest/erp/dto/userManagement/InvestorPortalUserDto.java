package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;
import java.util.Set;

@Getter
@Setter
public class InvestorPortalUserDto {

  @NotNull
  @Valid
  private String email;

  @NotBlank
  private String firstName;

  @NotBlank
  private String lastName;

  private Long id;

  private DocumentDto imageDto;
  @Deprecated
  private InvestorNameDto investor;

  private Set<AfricinvestEntityDto> investors;

  @NotBlank
  private String login;

  private UserAccountStatusEnum accountStatus;

  private PasswordStatusEnum passwordStatus;

  private Date temporaryAccessStartDate;

  private Date temporaryAccessEndDate;

  private boolean temporaryAccess;

  private Date lastLoginDate;

  private Date creationDate;

  private boolean locked;

  private Boolean enabled;

  private String name;

  private String userName;
}
