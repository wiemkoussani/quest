package com.africinvest.erp.repository.accessRights;

import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.history.RevisionRepository;

public interface ModuleRepository extends JpaRepository<Module, Long>, RevisionRepository<Module, Long, Integer> {

  public Module findModuleByName(AccessRightsModuleEnum moduleName);

  @NativeQuery("select * from module where name = ?1")
  public Module findByName(String moduleName);
}
