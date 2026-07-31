package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContactTreeDto {

  private ArrayList<ParameterDto> contactType;

  private ArrayList<ParameterDto> contactImportance;

  private ArrayList<ParameterDto> otherCompanyType;

  private ArrayList<ParameterDto> linkedTo;

  private ArrayList<ParameterDto> phoneNumberType;

  private ArrayList<ParameterDto> addressType;

  private ArrayList<ParameterDto> emailType;

  private ArrayList<ParameterDto> contactJob;

  private ArrayList<ParameterDto> nationality;

}
