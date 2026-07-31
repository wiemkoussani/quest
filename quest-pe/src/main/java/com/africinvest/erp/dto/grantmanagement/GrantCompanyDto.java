package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class GrantCompanyDto {

  private Long id;
  private String uniqueIdentifier;
  private String name;
  private ParameterDto legalForm;
  private String rib;
  private Date issuanceDate;
  private String address;

}
