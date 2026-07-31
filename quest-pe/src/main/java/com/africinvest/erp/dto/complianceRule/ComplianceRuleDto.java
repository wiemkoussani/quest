package com.africinvest.erp.dto.complianceRule;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ComplianceRuleDto {
    private Long id;
    private String label;
    private String description;
    private ComplianceEntityDto scope;
    private AIUserDto user;
    private List<ComplianceRuleOperandDto> operandsList;
    private boolean isSubRule;
}
