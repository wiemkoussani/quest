package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomFormRepository extends JpaRepository<CustomForm, Long> {
  List<CustomForm> findAllByEntityScopeIn(List<SubModuleScopeEnum> entityScopes);

  Optional<CustomForm> findFirstByEntityScope(SubModuleScopeEnum entityScope);

  List<CustomForm> findByEntityScopeIn(List<SubModuleScopeEnum> scopes);

  @Query("select customForm from CustomForm  customForm where customForm.customTabView.isDynamicTabView = true and customForm.customTabView.customSection.sectionName =?1 and customForm.parentModule =?2")
  List<CustomForm> findByParentModuleAndSectionNameAndIsDynamicTrue(String sectionName, CustomFormModulesEnum customFormModulesEnum);

  @Query("select customForm from CustomForm  customForm where   customForm.customTabView.customSection.sectionName =?1 and customForm.parentModule =?2")
  List<CustomForm> findByParentModuleAndSectionName(String sectionName, CustomFormModulesEnum customFormModulesEnum);

  @Query("select customForm from CustomForm  customForm where   customForm.customTabView.customSection.sectionName in ?1 and customForm.parentModule =?2")
  List<CustomForm> findByParentModuleAndSectionNameIn(List<String> sectionNameList, CustomFormModulesEnum customFormModulesEnum);

  @Query("select customForm from CustomForm  customForm where customForm.customTabView.tabViewName =?3 and   customForm.customTabView.customSection.sectionName =?2 and customForm.parentModule =?1")
  List<CustomForm> findByParentModuleAndSectionNameAndTabViewName(CustomFormModulesEnum customFormModulesEnum, String customSectionName, String customTabViewName);

  @Query("select customForm from CustomForm  customForm where   (customForm.customTabView.customSection.sectionName =?1 and customForm.parentModule =?2 and customForm.customTabView.isDynamicTabView = true ) or customForm.entityScope = ?3")
  List<CustomForm> findByParentModuleAndSectionNameOrEntityScope(String sectionName, CustomFormModulesEnum customFormModulesEnum, SubModuleScopeEnum subModuleScopeEnum);

  @Query("select case when count(customForm) > 0 then true else false end from CustomForm customForm where  customForm.id = ?1 and customForm.parentModule = com.africinvest.erp.enumerations.CustomFormModulesEnum.DEAL and customForm.customTabView.customSection.sectionName = 'DEAL.DEAL_ITEMS.PROFILE' ")
  boolean isRelatedToDealOverviewFieldSets(Long customFormId);

  @Query("select case when count(customForm) > 0 then true else false end from CustomForm customForm where  customForm.id = ?1 and customForm.parentModule = com.africinvest.erp.enumerations.CustomFormModulesEnum.COMPANY and customForm.customTabView.customSection.sectionName = 'COMPANY.COMPANY_ITEMS.PROFILE' ")
  boolean isRelatedToCompanyOverviewFieldSets(Long customFormId);

  @Query("select customForm from CustomForm  customForm where customForm.customTabView.id =?1")
  CustomForm findByCustomTabViewId(Long customTabViewId);
}
