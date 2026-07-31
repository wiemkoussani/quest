package com.africinvest.erp.dto.userManagement;

import java.util.HashSet;
import java.util.Set;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIUserRoleViewDto {

  @NotBlank
  private String firstName;

  private Long id;

  @NotBlank
  private String lastName;

  @NotNull
  @Valid
  private Set<RoleDto> roles;

  private boolean superAdmin;

  public AIUserRoleViewDto() {
    this.roles = new HashSet<RoleDto>();
  }
}
