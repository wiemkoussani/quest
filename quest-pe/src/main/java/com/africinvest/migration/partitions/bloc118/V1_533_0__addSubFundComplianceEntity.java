package com.africinvest.migration.partitions.bloc118;

import com.africinvest.erp.domain.complianceRule.ComplianceEntity;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.domain.complianceRule.ComplianceOperator;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityFieldRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceOperatorRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

public class V1_533_0__addSubFundComplianceEntity extends BaseJavaMigration {

  private final ComplianceEntityRepository complianceEntityRepository = SpringUtility.getBean(
      ComplianceEntityRepository.class);
  private final ComplianceEntityFieldRepository complianceEntityFieldRepository = SpringUtility.getBean(
          ComplianceEntityFieldRepository.class);
  private final ComplianceOperatorRepository complianceOperatorRepository = SpringUtility.getBean(
          ComplianceOperatorRepository.class);

  Map<String, String> fieldTypeMap = new LinkedHashMap<>();


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    fieldTypeMap.put("releaseYear", "java.lang.Integer");
    fieldTypeMap.put("releasedAmount", "java.lang.Double");
    fieldTypeMap.put("reimbursedAmount", "java.lang.Double");
    fieldTypeMap.put("usageEndDate", "java.util.Date");
    fieldTypeMap.put("repaymentStartDate", "java.util.Date");
    fieldTypeMap.put("alertLaunchStartDate", "java.util.Date");
    fieldTypeMap.put("regulatoryMinEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("regulatoryEffectiveEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("regulatoryEffectiveEmploymentRatio", "java.math.BigDecimal");
    fieldTypeMap.put("regulatoryRemainingToInvestAmount", "java.math.BigDecimal");
    fieldTypeMap.put("fiscalMinEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("fiscalEffectiveEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("fiscalEffectiveEmploymentRatio", "java.math.BigDecimal");
    fieldTypeMap.put("fiscalRemainingToInvestAmount", "java.math.BigDecimal");
    fieldTypeMap.put("offCatalogMaxEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("offCatalogEffectiveEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("offCatalogEffectiveEmploymentRatio", "java.math.BigDecimal");
    fieldTypeMap.put("offCatalogRemainingAvailableAmount", "java.math.BigDecimal");
    fieldTypeMap.put("freeMaxEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("freeEffectiveEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("freeEffectiveEmploymentRatio", "java.math.BigDecimal");
    fieldTypeMap.put("freeRemainingAvailableAmount", "java.math.BigDecimal");
    fieldTypeMap.put("ocaMaxEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("ocaEffectiveEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("ocaEffectiveEmploymentRatio", "java.math.BigDecimal");
    fieldTypeMap.put("ocaRemainingAvailableAmount", "java.math.BigDecimal");
    fieldTypeMap.put("ocaCatalogMaxEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("ocaCatalogEffectiveEmploymentAmount", "java.math.BigDecimal");
    fieldTypeMap.put("ocaCatalogEffectiveEmploymentRatio", "java.math.BigDecimal");
    fieldTypeMap.put("ocaCatalogRemainingAvailableAmount", "java.math.BigDecimal");

    ComplianceEntity subFundComplianceEntity= addSubFundComplianceEntity();
    generateComplianceEntityFields(subFundComplianceEntity);


  }

  private ComplianceEntity addSubFundComplianceEntity() {
    ComplianceEntity subFundComplianceEntity=
            complianceEntityRepository.findByClassPath("com.africinvest.erp.domain.fund.SubFund");
    if(subFundComplianceEntity==null)
    {
      subFundComplianceEntity= new ComplianceEntity();
      subFundComplianceEntity.setClassPath("com.africinvest.erp.domain.fund.SubFund");
      subFundComplianceEntity.setName("SubFund");
      subFundComplianceEntity.setShowEntity(true);
      subFundComplianceEntity.setExtendsAfricinvestEntity(false);
      subFundComplianceEntity.setNameAttribute("releaseYear");
      subFundComplianceEntity.setNameAttributeOfTypeString(false);
      subFundComplianceEntity.setComparisonFields(new ArrayList<>(Collections.singleton("id")));
      subFundComplianceEntity.setComplianceEntityFields(new HashSet<>());
      complianceEntityRepository.save(subFundComplianceEntity);
    }
    return subFundComplianceEntity;
  }

  private void generateComplianceEntityFields(ComplianceEntity subFundComplianceEntity) {
    Set<String> existedFielNames=subFundComplianceEntity.getComplianceEntityFields().stream()
            .map(complianceEntityField -> complianceEntityField.getFieldName()).collect(Collectors.toSet());
    List<ComplianceEntityField> fieldsToBeSaved=new ArrayList<>();
    Set<ComplianceOperator> operators=complianceOperatorRepository.
            findByNameIn(List.of("equal","notEqual","greaterThan","greaterThanOrEqualTo"
            ,"lessThan","lessThanOrEqualTo","between","not between")).stream().collect(Collectors.toSet());
    for (String fieldName :fieldTypeMap.keySet())
    {
      if(!existedFielNames.contains(fieldName))
      {
        ComplianceEntityField complianceEntityField=new ComplianceEntityField();
        complianceEntityField.setCollection(false);
        complianceEntityField.setEntityName("releaseYear");
        complianceEntityField.setFieldName(fieldName);
        complianceEntityField.setFieldOfEntityType(false);
        complianceEntityField.setFieldType(fieldTypeMap.get(fieldName));
        complianceEntityField.setFieldTypeExtendsAfricinvest(false);
        complianceEntityField.setNamedEntityWithAfricinvest(false);
        complianceEntityField.setNamedEntityWithString(false);
        complianceEntityField.setSearchTerm(fieldName);
        complianceEntityField.setShowField(true);
        complianceEntityField.setFieldOwner(subFundComplianceEntity);
        complianceEntityField.setAlertRoleField(false);
        complianceEntityField.setFieldOperators(operators);
        fieldsToBeSaved.add(complianceEntityField);
      }
    }
    complianceEntityFieldRepository.saveAll(fieldsToBeSaved);

  }


}
