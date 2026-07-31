package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyMetricResponsibleDto {

  private Long id;

  private Long companyId;

  private ParameterDto category;

  private Set<AIUserDto> responsibles = new HashSet<>();

}
