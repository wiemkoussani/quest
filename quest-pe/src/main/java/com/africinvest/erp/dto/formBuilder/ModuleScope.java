package com.africinvest.erp.dto.formBuilder;

import com.africinvest.erp.enumerations.ModuleScopeEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModuleScope {

  private ModuleScopeEnum parent;
  private List<SubModuleScopeEnum> subModules;

  public ModuleScope() {
    subModules = new ArrayList<>();
  }

  public ModuleScope(ModuleScopeEnum parent, List<SubModuleScopeEnum> subModules) {
    this.parent = parent;
    this.subModules = subModules;
  }
}
