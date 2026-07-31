package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTaskRequestDto {

  private Long id;

  private String name;

  private List<PeriodDto> scenarioPeriods;

  private boolean periodically;

  private boolean disabled;

  private String periodicity;

  private String templateSelectionStrategy;

  private List<TemplateDto> templateList;

  private List<ParameterDto> categoryList;

  private List<UserProfileDto> beforeValidators;

  private List<UserProfileDto> afterValidators;

  private List<UserProfileDto> sentToUsers;

  private List<CompanyProfileDto> sentToCompanies;

  private List<AfricinvestEntityDto> excludedCompanies;

  private List<AfricinvestEntityDto> excludedUsers;

  private List<AfricinvestEntityDto> includedUsers;

  private List<AfricinvestEntityDto> includedCompanies;

  private Set<AIUserDto> includedUsersAfterSending;

  private Set<AIUserDto> includedUsersBeforeSending;

  private boolean preSendingResponsiblesChecked;

  private boolean validationResponsiblesChecked;


  public DeliverableTaskRequestDto() {
    excludedCompanies = new ArrayList<>();
    excludedUsers = new ArrayList<>();
    includedUsers = new ArrayList<>();
    includedCompanies = new ArrayList<>();
    templateList = new ArrayList<>();
    scenarioPeriods = new ArrayList<>();
    includedUsersBeforeSending = new HashSet<>();
    includedUsersAfterSending = new HashSet<>();
  }
}
