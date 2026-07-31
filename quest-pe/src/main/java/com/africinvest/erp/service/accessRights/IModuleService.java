package com.africinvest.erp.service.accessRights;

import com.africinvest.erp.dto.accessRights.ModuleDto;
import java.util.List;

public interface IModuleService {

  List<ModuleDto> getAllModules();

  ModuleDto saveModule(ModuleDto moduleDTO);
}
