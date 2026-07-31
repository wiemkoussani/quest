package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.RoleDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundDocumentAccessConfigDto {

  private Long id;

  private List<EdmCategoryDto> categories;

  private List<RoleDto> relatedRoles;

  private List<RoleDto> authRoles;

  private List<AIUserDto> whiteList;

  private List<AIUserDto> blackList;

}
