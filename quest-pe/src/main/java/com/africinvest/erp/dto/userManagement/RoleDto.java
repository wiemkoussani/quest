package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.enumerations.RoleTypeEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class RoleDto {

  private boolean disabled;

  private Long id;

  // @NotBlank
  @Size(min = 2)
  private String roleDto;

  // @NotNull
  @Valid
  private Set<OperationDto> operations;

  @Valid
  private Set<CommitteeOperationDto> committeeOperations;

  private Set<MetricOperationDto> metricOperations;

  private List<AIUserDto> emailBlackList;

  private List<AIUserDto> phoneBlackList;

  private List<AIUserDto> documentBlackList;

  private RoleTypeEnum roleType;

  private List<OfficeDto> offices;

  private List<FundNameDto> funds;

  private List<RoleDto> staticRoles;

  private List<DealNameDto> deals;

  private List<ParameterDto> positions;

  public RoleDto() {
    this.operations = new HashSet<OperationDto>();
    this.emailBlackList = new ArrayList<AIUserDto>();
    this.phoneBlackList = new ArrayList<AIUserDto>();
    this.documentBlackList = new ArrayList<AIUserDto>();
    this.offices = new ArrayList<OfficeDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.staticRoles = new ArrayList<RoleDto>();
    this.deals = new ArrayList<DealNameDto>();
    this.positions = new ArrayList<ParameterDto>();
    this.committeeOperations = new HashSet<>();
  }

  @Deprecated
  public Role toRole() {
    Role role = new Role();
    role.setId(this.id);
    role.setRole(this.roleDto);
    // Set<Operation> list = new HashSet<Operation>();
    // for (OperationDto operationDto : this.getOperations()) {
    // list.add(operationDto.ConvertToOperation());
    // }
    // role.setOperations(list);
    role.setRoleType(this.getRoleType());
    return role;
  }
}
