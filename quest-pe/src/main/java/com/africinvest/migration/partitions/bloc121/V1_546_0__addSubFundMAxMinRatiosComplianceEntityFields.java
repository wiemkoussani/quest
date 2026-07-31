package com.africinvest.migration.partitions.bloc121;

import com.africinvest.erp.domain.complianceRule.ComplianceEntity;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.domain.complianceRule.ComplianceOperator;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityFieldRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceOperatorRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

public class V1_546_0__addSubFundMAxMinRatiosComplianceEntityFields extends BaseJavaMigration {

  private final ComplianceEntityRepository complianceEntityRepository = SpringUtility.getBean(
      ComplianceEntityRepository.class);
  private final ComplianceEntityFieldRepository complianceEntityFieldRepository = SpringUtility.getBean(
          ComplianceEntityFieldRepository.class);
  private final ComplianceOperatorRepository complianceOperatorRepository = SpringUtility.getBean(
          ComplianceOperatorRepository.class);

  Map<String, ParameterTypeEnum> fieldParamTypeMap = new LinkedHashMap<>();
  Map<String, String> fieldSearchTermeMap = new LinkedHashMap<>();



  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    fieldParamTypeMap.put("regulatoryMinEmploymentRatio", ParameterTypeEnum.EMPLOYMENT_RATIO);
    fieldParamTypeMap.put("fiscalMinEmploymentRatio",ParameterTypeEnum.TAX_RATIO);
    fieldParamTypeMap.put("offCatalogMaxEmploymentRatio",ParameterTypeEnum.OFF_CATALOG_MAX_EMPLOYMENT_RATIO);
    fieldParamTypeMap.put("freeMaxEmploymentRatio", ParameterTypeEnum.FREE_MAX_EMPLOYMENT_RATIO);
    fieldParamTypeMap.put("ocaMaxEmploymentRatio", ParameterTypeEnum.OCA_MAX_EMPLOYMENT_RATIO);
    fieldParamTypeMap.put("ocaCatalogMaxEmploymentRatio", ParameterTypeEnum.OCA_CATALOG_MAX_EMPLOYMENT_RATIO);

    fieldSearchTermeMap.put("regulatoryMinEmploymentRatio", "fund.employmentRatio");
    fieldSearchTermeMap.put("fiscalMinEmploymentRatio", "fund.taxRatio");
    fieldSearchTermeMap.put("offCatalogMaxEmploymentRatio", "fund.offCatalogMaxEmploymentRatioParam");
    fieldSearchTermeMap.put("freeMaxEmploymentRatio",  "fund.freeMaxEmploymentRatioParam");
    fieldSearchTermeMap.put("ocaMaxEmploymentRatio",  "fund.ocaMaxEmploymentRatioParam");
    fieldSearchTermeMap.put("ocaCatalogMaxEmploymentRatio",  "fund.ocaCatalogMaxEmploymentRatioParam");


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
                    .filter(ComplianceEntityField::getShowField)
            .map(ComplianceEntityField::getFieldName).collect(Collectors.toSet());
    List<ComplianceEntityField> fieldsToBeSaved=new ArrayList<>();
    Set<ComplianceOperator> operators= new HashSet<>(complianceOperatorRepository.
            findByNameIn(List.of("equal", "notEqual", "in", "not in")));
    for (String fieldName : fieldParamTypeMap.keySet())
    {
      if(!existedFielNames.contains(fieldName))
      {
        ComplianceEntityField complianceEntityField=new ComplianceEntityField();
        complianceEntityField.setCollection(false);
        complianceEntityField.setEntityName("releaseYear");
        complianceEntityField.setFieldName(fieldName);
        complianceEntityField.setFieldOfEntityType(true);
        complianceEntityField.setFieldType("com.africinvest.erp.domain.parameter.Parameter");
        complianceEntityField.setFieldTypeExtendsAfricinvest(false);
        complianceEntityField.setNamedEntityWithAfricinvest(false);
        complianceEntityField.setNamedEntityWithString(true);
        complianceEntityField.setSearchTerm(fieldSearchTermeMap.get(fieldName));
        complianceEntityField.setShowField(true);
        complianceEntityField.setFieldOwner(subFundComplianceEntity);
        complianceEntityField.setAlertRoleField(false);
        complianceEntityField.setFieldOperators(operators);
        complianceEntityField.getEntityFieldTypes().add("com.africinvest.erp.domain.parameter.Parameter");
        complianceEntityField.getParameterTypes().add(fieldParamTypeMap.get(fieldName));
        fieldsToBeSaved.add(complianceEntityField);
      }
    }
    complianceEntityFieldRepository.saveAll(fieldsToBeSaved);

  }


}
