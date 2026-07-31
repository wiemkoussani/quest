package com.africinvest.erp.dto.crm;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContactFullNameValidationResultDto {

  public String firstName;

  public String lastName;

  public Boolean exist = false;

  public List<AfricinvestEntityDto> contactOwners = new ArrayList<>();

}
