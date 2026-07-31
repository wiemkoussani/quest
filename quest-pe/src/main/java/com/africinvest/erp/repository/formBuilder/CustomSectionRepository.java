package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomFormModule;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.dto.document.DocumentSourceModuleDto;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomSectionRepository extends JpaRepository<CustomSection, Long> {

  @Query("select customSection from CustomSection customSection where customSection.customFormModule = ?1 and customSection.sectionName = ?2")
  CustomSection findByCustomFormModuleAndSectionName(CustomFormModule customFormModule, String sectionName);


  @Query("select customSection from CustomSection customSection where customSection.customFormModule.moduleName = ?1 and customSection.sectionName = ?2 and customSection.isDynamicSection = false ")
  CustomSection findByCustomFormModuleNameAndSectionNameAndIsDynamicSectionFalse(CustomFormModulesEnum moduleName, String sectionName);

  @Query("select c from CustomSection c where c.customFormModule = ?1")
  List<CustomSection> findByCustomFormModule(CustomFormModule customFormModule);

  @Query("select c from CustomSection c where c.isDynamicSection = ?1")
  List<CustomSection> findByIsDynamicSection(boolean isDynamicSection);

  @Query(
      "SELECT NEW com.africinvest.erp.dto.document.DocumentSourceModuleDto(cs.sectionName as sectionName, cfm.moduleName as moduleName) "
          + "FROM CustomSection cs "
          + "JOIN cs.customFormModule cfm")
  List<DocumentSourceModuleDto> findByCustomSectionsModuleNamePairs();


  @Query("SELECT cs FROM CustomSection cs JOIN cs.customFormModule cfm " +
      "WHERE cs.sectionName = :sectionName " +
      "AND cfm.moduleName = :moduleName")
  CustomSection findBySectionNameAndModuleName(
      @Param("sectionName") String sectionName,
      @Param("moduleName") CustomFormModulesEnum moduleName
  );


}
