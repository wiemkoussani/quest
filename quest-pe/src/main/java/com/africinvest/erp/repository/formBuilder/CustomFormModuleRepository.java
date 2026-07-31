package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomFormModule;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomFormModuleRepository extends JpaRepository<CustomFormModule, Long> {
  CustomFormModule findByModuleName(CustomFormModulesEnum moduleName);

  List<CustomFormModule> findByModuleNameIsIn(List<CustomFormModulesEnum> moduleNameList);
}
