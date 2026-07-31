package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyPortalUserDto {

  private CompanyNameDto company;

  @NotNull
  @Valid
  private String email;

  @NotBlank
  private String firstName;

  private Long id;

  private DocumentDto imageDto;

  @NotBlank
  private String lastName;

  @NotBlank
  private String login;

  public String getFullName() {
    return getFirstName() + " " + getLastName();
  }
}
