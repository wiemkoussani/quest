package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import java.util.List;

import com.africinvest.erp.dto.parameter.SubsidiaryParmeterDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserParametersDto {

  private List<OfficeDto> offices;

  private List<RoleDto> staticRoles;

  private List<ParameterDto> positions;

    private List<SubsidiaryParmeterDto> userSubSidiary;

}
