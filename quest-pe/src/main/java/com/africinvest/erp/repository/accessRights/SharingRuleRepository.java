package com.africinvest.erp.repository.accessRights;

import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.views.SharingRuleView;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SharingRuleRepository extends JpaRepository<SharingRule, Long>, RevisionRepository<SharingRule, Long, Integer> {

  List<SharingRuleView> findAllProjectedBy();

  List<SharingRule> findSharingRuleByModuleName(AccessRightsModuleEnum name);

  List<SharingRule> findSharingRuleByModuleNameAndPrivilegeLevelGreaterThanEqual(
      AccessRightsModuleEnum name, Long level);

  @Query("SELECT sr FROM SharingRule sr JOIN sr.privilege p JOIN p.viewSections vs WHERE sr.module.name = :moduleName AND vs.sectionName = :sectionName ")
  List<SharingRule> findSharingRuleByModuleNameAndPrivilegeViewSections(
      @Param("moduleName") AccessRightsModuleEnum moduleName,
      @Param("sectionName") String sectionName);

  @NativeQuery("""
      SELECT DISTINCT sr.* FROM sharing_rule sr 
      JOIN privilege p ON sr.privilege_id = p.id 
      JOIN privilege_submodule_view pv ON p.id = pv.privilege_id 
      JOIN AccessRightsSubModule ars ON pv.submodule_id = ars.id 
      JOIN module m ON sr.module_id = m.id 
      WHERE m.name = :moduleName AND ars.subModuleName = :sectionName
      """)
  List<SharingRule> findSharingRuleByModuleNameAsStringAndPrivilegeViewSections(
      @Param("moduleName") String moduleName,
      @Param("sectionName") String sectionName);

  @Query("SELECT sr FROM SharingRule sr JOIN sr.privilege p JOIN p.editSections es WHERE sr.module.name = :moduleName AND es.sectionName = :sectionName")
  List<SharingRule> findSharingRuleByModuleNameAndPrivilegeEditSections(
      @Param("moduleName") AccessRightsModuleEnum moduleName,
      @Param("sectionName") String sectionName);

  Page<SharingRule> findAll(Specification<SharingRule> specification, Pageable pageable);

  @Modifying
  @NativeQuery("delete from sharing_rule__deal_set  where dealSet_id = ?1")
  void deleteDealSetByDeal_id(Long id);
}
