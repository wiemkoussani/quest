package com.africinvest.erp.controller.accessRights;

import com.africinvest.erp.dto.accessRights.ModuleDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.service.impl.accessRights.ModuleServiceImpl;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/modules")
public class ModuleController {

  private final ModuleServiceImpl moduleService;

  public ModuleController(ModuleServiceImpl moduleService) {
    this.moduleService = moduleService;
  }

  @GetMapping("/sub-modules")
  public ResponseEntity<AccessRightsStaticSectionEnum[]> getAllSubModules() {
    return ResponseEntity.ok(AccessRightsStaticSectionEnum.values());
  }

  @GetMapping("/sub-modules/{moduleName}")
  public ResponseEntity
      <Set<AccessRightsStaticSectionEnum>> getSubModulesByModuleName(@PathVariable String moduleName) {
    return ResponseEntity.ok(moduleService.getSubModulesByModuleName(moduleName));
  }

  @GetMapping()
  public ResponseEntity<List<ModuleDto>> getAllModules() {
    List<ModuleDto> modules = moduleService.getAllModules();
    return ResponseEntity.ok(modules);
  }

  @PostMapping()
  public ResponseEntity<ModuleDto> saveModule(@RequestBody ModuleDto moduleDTO) {
    ModuleDto createdModule = moduleService.saveModule(moduleDTO);
    return new ResponseEntity<>(createdModule, HttpStatus.CREATED);
  }

}
