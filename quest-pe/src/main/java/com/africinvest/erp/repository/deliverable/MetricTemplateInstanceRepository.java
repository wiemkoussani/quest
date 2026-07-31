package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.dto.MetricCompanyTemplateInstance;
import com.africinvest.erp.enumerations.MetricPeriodMarkEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MetricTemplateInstanceRepository extends
    CrudRepository<MetricTemplateInstance, Long>,
    MetricTemplateInstanceRepositoryCustom, JpaSpecificationExecutor<MetricTemplateInstance>,
    RevisionRepository<MetricTemplateInstance, Long, Integer> {

  void deleteByCompanyIdAndPeriodIdentifier(Long companyId, String identifier);

  void deleteByCompanyIdAndPeriodIdentifierAndCategoryParamValue(Long companyId, String identifier,
      String category);

  MetricTemplateInstance findDistinctFirstByCompanyIdAndTemplateData_TemplateInstance_TemplateAndPeriod_Identifier(
      Long companyId, Template template, String identifier);

  List<MetricTemplateInstance> findAllByCategoryParamValue(String category);

  List<MetricTemplateInstance> findAllByCompanyAndTemplateAndPeriodScenarioIdIn(Company company,
      Template template,
      List<Long> scenarios);

  List<MetricTemplateInstance> findAllByCompanyAndTemplateAndPeriodScenarioIdInOrPeriod_ScenarioIsNull(
      Company company, Template template,
      List<Long> scenarios);

  List<MetricTemplateInstance> findAllByCompanyAndTemplateAndCategoryParamValueAndPeriodScenarioIdIn(
      Company company,
      Template template, String category, List<Long> scenarios);

  List<MetricTemplateInstance> findAllByCompanyAndTemplateAndCategoryParamValueAndPeriodScenarioIdInOrPeriod_ScenarioIsNull(
      Company company,
      Template template, String category, List<Long> scenarios);

  List<MetricTemplateInstance> findAll();

  @Query("select distinct metricTemplateInstance  from MetricTemplateInstance as metricTemplateInstance  where company.id = ?1 and metricTemplateInstance.period.identifier = ?2")
  List<MetricTemplateInstance> findByCompanyAndPeriod(Long companyId, String periodIdentifier);

  @Query("select distinct metricTemplateInstance  from MetricTemplateInstance as metricTemplateInstance join fetch metricTemplateInstance.templateData templateData where metricTemplateInstance.template = ?1")
  List<MetricTemplateInstance> findByTemplate(Template template);

  List<MetricTemplateInstance> findByCompanyIdAndPeriodIdentifierAndTemplateId(Long CompanyId,
      String PeriodIdentifier, Long templateId);

  @Query("select distinct metric.period from MetricTemplateInstance  as metric where metric.company.id = ?1")
  List<Period> findAllPeriodById(Long CompanyId);

  @Query("select distinct metric.period.identifier from MetricTemplateInstance  as metric where metric.company.id = ?1 and metric.categoryParam.value = ?2")
  List<String> findAllIdentifiersByIdAndCategory(Long CompanyId, String category);

  @Query("select distinct metric.period from MetricTemplateInstance  as metric where metric.company.id = ?1 and metric.categoryParam.value = ?2")
  List<Period> findAllPeriodIdentifierByIdAndCategory(Long CompanyId, String category);


  @Query("select distinct metric.period.identifier from MetricTemplateInstance  as metric where metric.company.id = ?1")
  List<String> findAllIdentifiersByCompanyId(Long CompanyId);

  List<MetricTemplateInstance> findByCompanyIdAndPeriodIdentifierAndTemplateNameAndCategoryParamValue(
      Long CompanyId,
      String PeriodIdentifier, String templateName, String category);

  MetricTemplateInstance findByTemplateDataId(Long templateDataId);

  List<MetricTemplateInstance> findByCompanyAndPeriodIdentifierAndTemplate(Company Company,
      String PeriodIdentifier,
      Template template);

  @Query("select metrics.templateData from MetricTemplateInstance as metrics where metrics in (?1) ")
  List<TemplateData> findAllByMetricTemplateInstanceIn(
      List<MetricTemplateInstance> metricTemplateInstances);

  @Query("select metrics from MetricTemplateInstance as metrics where metrics.company.id =?1 and metrics.period.identifier=?2")
  List<MetricTemplateInstance> findAllByCompanyIdAndPeriodIdentifier(Long companyId,
      String identifier);

  MetricTemplateInstance findFirstByCompanyIdAndPeriodIdentifier(Long companyId, String identifier);

  @Query("select metrics from MetricTemplateInstance as metrics where metrics.company.id =?1 and metrics.mark=?2")
  List<MetricTemplateInstance> findAllByCompanyIdAndPeriodMark(Long companyId,
      MetricPeriodMarkEnum mark);

  MetricTemplateInstance findFirstByCompanyIdAndMark(Long companyId, MetricPeriodMarkEnum mark);

  boolean existsByTemplateInstance_TemplateIdAndCompanyId(Long templateId, Long CompanyId);

  @Query("select metrics from MetricTemplateInstance as metrics where metrics.company.id =?1 and metrics.period.identifier=?2 and metrics.categoryParam.value=?3 and metrics.template.id in (?4)")
  List<MetricTemplateInstance> findAllByCompanyIdAndPeriodIdentifierAndCategory(Long companyId,
      String identifier,
      String category, List<Long> templatesId);


  @Query("select metrics from MetricTemplateInstance as metrics where metrics.company.id =?1 and metrics.template.id in (?2)")
  List<MetricTemplateInstance> findAllByCompanyIdAndTemplateIds(Long companyId,
      List<Long> templatesId);

  @Query("select metrics from MetricTemplateInstance as metrics where metrics.company.id =?1 and metrics.categoryParam.value=?2 and metrics.template.id in (?3)")
  List<MetricTemplateInstance> findAllByCompanyIdAndCategoryAndTemplateIds(Long companyId,
      String category,
      List<Long> templatesId);

  List<MetricTemplateInstance> findAllByCompanyAndTemplate(Company company, Template template);

  List<MetricTemplateInstance> findAllByCompanyAndTemplateAndCategoryParamValue(Company company,
      Template template,
      String category);

  @Query("select (instance.reviews is not Empty) from MetricTemplateInstance as instance where instance.id = ?1")
  boolean hasReviews(Long id);

  @Query("select new com.africinvest.erp.dto.MetricCompanyTemplateInstance(" +
      "metricTemplateInstance.company.id," +
      "metricTemplateInstance.company.name," +
      "metricTemplateInstance.templateData.submission," +
      "metricTemplateInstance.period.identifier, " +
      "metricTemplateInstance.template.name, " +
      "metricTemplateInstance.company.office.officeName, " +
      "metricTemplateInstance.company.country.genericName, " +
      "metricTemplateInstance.company.africinvestSector.value" +
      ") from MetricTemplateInstance as metricTemplateInstance " +
      "where " +
      "metricTemplateInstance.period.identifier in (?1) and " +
      "metricTemplateInstance.template.name in (?2)")
  List<MetricCompanyTemplateInstance> findSingleValuedAssociationsBySelectedPeriodAndSelectedMetrics(
      List<String> identifier, List<String> templateName);

  @Query("select new com.africinvest.erp.dto.MetricCompanyTemplateInstance(" +
      "metricTemplateInstance.company.id," +
      "metricTemplateInstance.company.name," +
      "metricTemplateInstance.templateData.submission," +
      "metricTemplateInstance.period.identifier, " +
      "metricTemplateInstance.template.name " +
      ") from MetricTemplateInstance as metricTemplateInstance " +
      "where " +
      "metricTemplateInstance.period.identifier in (?1) and " +
      "metricTemplateInstance.template.name in (?2)")
  List<MetricCompanyTemplateInstance> findBySelectedPeriodAndSelectedMetrics(
      List<String> identifier, List<String> templateName);


  @Query("select new com.africinvest.erp.dto.MetricCompanyTemplateInstance(" +
      "metricTemplateInstance.company.id," +
      "metricTemplateInstance.company.name," +
      "metricTemplateInstance.templateData.submission," +
      "metricTemplateInstance.period.identifier, " +
      "metricTemplateInstance.template.name, " +
      "metricTemplateInstance.company.office.officeName, " +
      "metricTemplateInstance.company.country.genericName, " +
      "metricTemplateInstance.company.africinvestSector.value" +
      ") from MetricTemplateInstance as metricTemplateInstance " +
      "where " +
      "metricTemplateInstance.period.identifier in (?1) and " +
      "metricTemplateInstance.template.name in (?2) and " +
      "metricTemplateInstance.company.id in (?3)")
  List<MetricCompanyTemplateInstance> findSingleValuedAssociationsBySelectedPeriodAndSelectedMetricsAndCompaniesIn(
      List<String> identifier, List<String> templateName, List<Long> companyIds);

  @Query("select new com.africinvest.erp.dto.MetricCompanyTemplateInstance(" +
      "metricTemplateInstance.company.id," +
      "metricTemplateInstance.company.name," +
      "metricTemplateInstance.templateData.submission," +
      "metricTemplateInstance.period.identifier, " +
      "metricTemplateInstance.template.name " +
      ") from MetricTemplateInstance as metricTemplateInstance " +
      "where " +
      "metricTemplateInstance.period.identifier in (?1) and " +
      "metricTemplateInstance.template.name in (?2) and " +
      "metricTemplateInstance.company.id in (?3)")
  List<MetricCompanyTemplateInstance> findBySelectedPeriodAndSelectedMetricsAndCompaniesIn(
      List<String> identifier, List<String> templateName, List<Long> companyIds);

  @Query("select new com.africinvest.erp.dto.MetricCompanyTemplateInstance(" +
      "metricTemplateInstance.company.id," +
      "metricTemplateInstance.company.name," +
      "metricTemplateInstance.templateData.submission," +
      "metricTemplateInstance.period.identifier, " +
      "metricTemplateInstance.template.name, " +
      "metricTemplateInstance.company.office.officeName, " +
      "metricTemplateInstance.company.country.genericName, " +
      "metricTemplateInstance.company.africinvestSector.value" +
      ") from MetricTemplateInstance as metricTemplateInstance " +
      "where " +
      "metricTemplateInstance.period.identifier in (?1) and " +
      "metricTemplateInstance.template.name in (?2) and " +
      "metricTemplateInstance.company.id not in (?3)")
  List<MetricCompanyTemplateInstance> findSingleValuedAssociationsBySelectedPeriodAndSelectedMetricsAndCompaniesNotIn(
      List<String> identifier, List<String> templateName, List<Long> companyIds);

  @Query("select new com.africinvest.erp.dto.MetricCompanyTemplateInstance(" +
      "metricTemplateInstance.company.id," +
      "metricTemplateInstance.company.name," +
      "metricTemplateInstance.templateData.submission," +
      "metricTemplateInstance.period.identifier, " +
      "metricTemplateInstance.template.name " +
      ") from MetricTemplateInstance as metricTemplateInstance " +
      "where " +
      "metricTemplateInstance.period.identifier in (?1) and " +
      "metricTemplateInstance.template.name in (?2) and " +
      "metricTemplateInstance.company.id not in (?3)")
  List<MetricCompanyTemplateInstance> findBySelectedPeriodAndSelectedMetricsAndCompaniesNotIn(
      List<String> identifier, List<String> templateName, List<Long> companyIds);

  /*
   * ------------------------------------- Find YEARLY Cross Formula Inputs
   * --------------------------------------------
   */
  // all Params
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.scenario.id = ?3 "
      + "and t.period.periodType = ?4 "
      + "and t.templateData.submission like %?5% " + "and t.period.year between ?6 and ?7")
  List<MetricTemplateInstance> findYearlyByCrossFormula(Long templateId, Long companyId,
      Long scenarioId,
      PeriodTypeEnum periodType, String selectedMetricKey, int yearStart, int yearEnd);

  // exclude periodType
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.scenario.id = ?3 "
      + "and t.templateData.submission like %?4% "
      + "and t.period.year between ?5 and ?6")
  List<MetricTemplateInstance> findYearlyByCrossFormula(Long templateId, Long companyId,
      Long scenarioId,
      String selectedMetricKey, int yearStart, int yearEnd);

  // exclude scenario
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.periodType = ?3 "
      + "and t.templateData.submission like %?4% "
      + "and t.period.year between ?5 and ?6")
  List<MetricTemplateInstance> findYearlyByCrossFormula(Long templateId, Long companyId,
      PeriodTypeEnum periodType,
      String selectedMetricKey, int yearStart, int yearEnd);

  // exclude scenario && periodType
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.templateData.submission like %?3% "
      + "and t.period.year between ?4 and ?5")
  List<MetricTemplateInstance> findYearlyByCrossFormula(Long templateId, Long companyId,
      String selectedMetricKey,
      int yearStart, int yearEnd);

  /*
   * ------------------------------------- Find MONTHLY, QUARTERLY, HALF-YEARLY
   * Cross Formula Inputs --------------------------------------------
   */
  // all Params
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.scenario.id = ?3 "
      + "and t.period.periodType = ?4 "
      + "and t.templateData.submission like %?5% "
      + "and ((t.period.year = ?6 and t.period.value in (?7)) or (t.period.year = ?8 and t.period.value in (?9)) or (t.period.year in (?10)))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      Long scenarioId,
      PeriodTypeEnum periodType, String selectedMetricKey, int leftYear,
      List<String> leftPeriodValues,
      int rightYear, List<String> rightPeriodValues, List<Integer> midYears);

  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.scenario.id = ?3 "
      + "and t.period.periodType = ?4 "
      + "and t.templateData.submission like %?5% "
      + "and ((t.period.year = ?6 and t.period.value in (?7)) or (t.period.year = ?8 and t.period.year in (?9)))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      Long scenarioId,
      PeriodTypeEnum periodType, String selectedMetricKey, int leftYear,
      List<String> leftPeriodValues,
      int rightYear, List<String> rightPeriodValues);

  // exclude periodType
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.scenario.id = ?3 "
      + "and t.templateData.submission like %?4% "
      + "and ((t.period.year = ?5 and t.period.value in (?6)) or (t.period.year = ?7 and t.period.year in (?8)) or (t.period.year in (?9)))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      Long scenarioId,
      String selectedMetricKey, int leftYear, List<String> leftPeriodValues, int rightYear,
      List<String> rightPeriodValues, List<Integer> midYears);

  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.scenario.id = ?3 "
      + "and t.templateData.submission like %?4% "
      + "and ((t.period.year = ?5 and t.period.value in (?6)) or (t.period.year = ?7 and t.period.year in (?8)))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      Long scenarioId,
      String selectedMetricKey, int leftYear, List<String> leftPeriodValues, int rightYear,
      List<String> rightPeriodValues);

  // exclude scenario
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.periodType = ?3 "
      + "and t.templateData.submission like %?4% "
      + "and ((t.period.year = ?5 and t.period.value in (?6)) or (t.period.year = ?7 and t.period.year in (?8)) or (t.period.year in (?9)))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      PeriodTypeEnum periodType, String selectedMetricKey, int leftYear,
      List<String> leftPeriodValues,
      int rightYear, List<String> rightPeriodValues, List<Integer> midYears);

  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.period.periodType = ?3 "
      + "and t.templateData.submission like %?4% "
      + "and (t.period.year = ?5 and t.period.value in (?6)) or (t.period.year = ?7 and t.period.year in (?8))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      PeriodTypeEnum periodType, String selectedMetricKey, int leftYear,
      List<String> leftPeriodValues,
      int rightYear, List<String> rightPeriodValues);

  // exclude scenario && periodType
  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.templateData.submission like %?3% "
      + "and ((t.period.year = ?4 and t.period.value in (?5)) or (t.period.year = ?6 and t.period.year in (?7)) or (t.period.year in (?8)))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      String selectedMetricKey, int leftYear, List<String> leftPeriodValues, int rightYear,
      List<String> rightPeriodValues, List<Integer> midYears);

  @Query("select t from MetricTemplateInstance t where t.templateInstance.template.id = ?1 "
      + "and t.company.id = ?2 " + "and t.templateData.submission like %?3% "
      + "and ((t.period.year = ?4 and t.period.value in (?5)) or (t.period.year = ?6 and t.period.year in (?7)))")
  List<MetricTemplateInstance> findByCrossFormulaAndPeriodValues(Long templateId, Long companyId,
      String selectedMetricKey, int leftYear, List<String> leftPeriodValues, int rightYear,
      List<String> rightPeriodValues);

  @Query("""
      select m from MetricTemplateInstance m
      where m.company.id = ?1 and m.period.identifier = ?2 and m.categoryParam.id = ?3""")
  List<MetricTemplateInstance> findByCompanyIdAndPeriodIdentifierAndCategoryParamId(Long companyId, String identifier, Long categoryId);

  void deleteByTemplate_Id(Long id);

}
