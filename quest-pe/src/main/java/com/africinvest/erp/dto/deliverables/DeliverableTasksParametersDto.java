package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTasksParametersDto {

  private List<ParameterDto> categories;
  private List<String> periods;
  private List<TemplateDto> templates;
  private List<UserProfileDto> userProfiles;
  private List<CompanyProfileDto> companyProfiles;
}
