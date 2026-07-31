package com.africinvest.erp.dto.userManagement;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIUserResetPasswordDto {

  @NotBlank
  private String newPassword;

  @NotBlank
  private String uuid;

  //  @NotBlank
  private String shortToken;
}
