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

public class V1_534_0__addAlertRoleFieldsToComplianceEntities extends BaseJavaMigration {

  private final ComplianceEntityRepository complianceEntityRepository = SpringUtility.getBean(
      ComplianceEntityRepository.class);
  private final ComplianceEntityFieldRepository complianceEntityFieldRepository = SpringUtility.getBean(
          ComplianceEntityFieldRepository.class);

  Map<String, String> searchTermToFieldNameMap = new LinkedHashMap<>();
  Map<ComplianceEntity, List<String>> complianceEntityToFieldsSearchTermMap = new LinkedHashMap<>();



  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    searchTermToFieldNameMap.put("fund.fundOwners", "Fund Owners");
    searchTermToFieldNameMap.put("dynamicTeam.teamMembers.concreteUser", "Fund Team");
    searchTermToFieldNameMap.put("fund.dynamicTeam.teamMembers.concreteUser", "Fund Team");

    ComplianceEntity subFundComplianceEntity= getSubFundComplianceEntity();
    ComplianceEntity fundComplianceEntity= getFundComplianceEntity();

    complianceEntityToFieldsSearchTermMap.put(subFundComplianceEntity,
            new ArrayList<>(List.of("fund.fundOwners","fund.dynamicTeam.teamMembers.concreteUser")));
    complianceEntityToFieldsSearchTermMap.put(fundComplianceEntity,
            new ArrayList<>(List.of("dynamicTeam.teamMembers.concreteUser")));

    List<ComplianceEntityField> fieldsToBeSaved=new ArrayList<>();


    Map<String, Boolean> subFundAlreadyExistFields=new HashMap<>();
    subFundComplianceEntity.getComplianceEntityFields().forEach(complianceEntityField ->
    {
      if(Boolean.TRUE.equals(complianceEntityField.getShowField()))
      {
        String searchTerm =complianceEntityField.getSearchTerm();
        if(!subFundAlreadyExistFields.containsKey(searchTerm))
        {
          subFundAlreadyExistFields.put(searchTerm,true);

        }
        else
        {
          complianceEntityField.setShowField(false);
          fieldsToBeSaved.add(complianceEntityField);
        }
        complianceEntityToFieldsSearchTermMap.get(subFundComplianceEntity).remove(searchTerm);
      }

    });

    Map<String, Boolean> fundAlreadyExistFields=new HashMap<>();
    fundComplianceEntity.getComplianceEntityFields().forEach(complianceEntityField ->
    {
      if(Boolean.TRUE.equals(complianceEntityField.getShowField()))
      {
        String searchTerm =complianceEntityField.getSearchTerm();
        if(!fundAlreadyExistFields.containsKey(searchTerm))
        {
          fundAlreadyExistFields.put(searchTerm,true);

        }
        else
        {
          complianceEntityField.setShowField(false);
          fieldsToBeSaved.add(complianceEntityField);
        }
        complianceEntityToFieldsSearchTermMap.get(fundComplianceEntity).remove(searchTerm);
      }

    });

    generateAlertRoleComplianceEntityFields(fieldsToBeSaved);
    complianceEntityFieldRepository.saveAll(fieldsToBeSaved);




  }

  private ComplianceEntity getSubFundComplianceEntity() {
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
  private ComplianceEntity getFundComplianceEntity() {
    ComplianceEntity fundComplianceEntity=
            complianceEntityRepository.findByClassPath("com.africinvest.erp.domain.fund.Fund");
    if(fundComplianceEntity==null)
    {
      fundComplianceEntity= new ComplianceEntity();
      fundComplianceEntity.setClassPath("com.africinvest.erp.domain.fund.SubFund");
      fundComplianceEntity.setName("Fund");
      fundComplianceEntity.setShowEntity(true);
      fundComplianceEntity.setExtendsAfricinvestEntity(true);
      fundComplianceEntity.setNameAttribute("name");
      fundComplianceEntity.setNameAttributeOfTypeString(true);
      fundComplianceEntity.setComparisonFields(new ArrayList<>(Collections.singleton("id")));
      fundComplianceEntity.setComplianceEntityFields(new HashSet<>());
      complianceEntityRepository.save(fundComplianceEntity);
    }
    return fundComplianceEntity;
  }

  private void generateAlertRoleComplianceEntityFields( List<ComplianceEntityField> fieldsToBeSaved) {

    for (ComplianceEntity complianceEntity:complianceEntityToFieldsSearchTermMap.keySet())
    {
      List<String> fieldsSearchTermList=complianceEntityToFieldsSearchTermMap.get(complianceEntity);
      fieldsSearchTermList.forEach(searchTerm -> {
        ComplianceEntityField complianceEntityField=new ComplianceEntityField();
        complianceEntityField.setCollection(true);
        complianceEntityField.setEntityName(complianceEntity.getNameAttribute());
        complianceEntityField.setFieldName(searchTermToFieldNameMap.get(searchTerm));
        complianceEntityField.setFieldOfEntityType(true);
        complianceEntityField.setFieldType("com.africinvest.erp.domain.userManagement.AIUser");
        complianceEntityField.setFieldTypeExtendsAfricinvest(true);
        complianceEntityField.setNamedEntityWithAfricinvest(false);
        complianceEntityField.setNamedEntityWithString(false);
        complianceEntityField.setSearchTerm(searchTerm);
        complianceEntityField.setShowField(true);
        complianceEntityField.setFieldOwner(complianceEntity);
        complianceEntityField.setAlertRoleField(true);
        fieldsToBeSaved.add(complianceEntityField);

      });
    }



  }


}
