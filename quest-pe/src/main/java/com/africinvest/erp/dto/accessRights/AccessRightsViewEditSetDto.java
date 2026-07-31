package com.africinvest.erp.dto.accessRights;

import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccessRightsViewEditSetDto {

  private Set<AccessRightsStaticSectionEnum> viewSet = new HashSet<>();
  private Set<AccessRightsStaticSectionEnum> editSet = new HashSet<>();
}
