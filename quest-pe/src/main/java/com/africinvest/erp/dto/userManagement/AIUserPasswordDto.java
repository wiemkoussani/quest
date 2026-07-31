package com.africinvest.erp.dto.userManagement;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIUserPasswordDto {

  @NotBlank
  private String currentPassword;

  @NotBlank
  private String newPassword;

  public AIUserPasswordDto() {
    super();
  }
}
