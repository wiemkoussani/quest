package com.africinvest.erp.dto.userManagement;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UnlockAccountParams {

  @NotBlank
  private String token;

  @NotBlank
  private String uniqueUrl;
}
