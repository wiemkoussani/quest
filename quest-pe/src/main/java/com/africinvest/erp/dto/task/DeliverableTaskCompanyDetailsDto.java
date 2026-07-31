package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.CompanyPortalUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTaskCompanyDetailsDto {

  private String companyName;

  private List<AIUserDto> internResponsibleList = new ArrayList<>();

  private List<AIUserDto> deliverableValidatorList = new ArrayList<>();

  private List<CompanyPortalUserDto> companyPortalResponsibleList = new ArrayList<>();

  private String status;
}
