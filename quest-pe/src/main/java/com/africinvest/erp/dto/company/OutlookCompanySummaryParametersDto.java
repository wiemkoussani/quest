package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.OutlookTagsDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OutlookCompanySummaryParametersDto extends CompanySummaryParametersDto {

  List<AfricinvestEntityDto> contacts = new ArrayList<>();

  List<AIUserDto> companyOwners = new ArrayList<>();

  List<OutlookTagsDto> tags = new ArrayList<>();


}
