package com.africinvest.migration.partitions.bloc9_3;

import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_97_0__migrateOldWorkflowTransitionItems extends BaseJavaMigration {

  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository = SpringUtility.getBean(
      CompanyKeyDateParameterRepository.class);


  @Override
  public void migrate(Context context) throws Exception {

    List<TransitionItem> transitionItems = new ArrayList<>();
    CompanyKeyDateParameter identificationYear = companyKeyDateParameterRepository.findByActiveTrueAndValue(
        "Year of Identification");

    CompanyKeyDateParameter incoorporateDate = companyKeyDateParameterRepository.findByActiveTrueAndValue(
        "Incorporation Date");

    CompanyKeyDateParameter dateOfStartActivity = companyKeyDateParameterRepository.findByActiveTrueAndValue(
        "Year of start activity");

    List<TransitionItem> identificationYearTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_identificationYear);
    identificationYearTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_identificationYear);
      transitionItem.getCompanyKeyDateMandatoryFields().add(identificationYear);
    });
    transitionItems.addAll(identificationYearTransitionItems);

    List<TransitionItem> dateOfStartOfActivityTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_dateOfStartOfActivity);
    dateOfStartOfActivityTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_dateOfStartOfActivity);
      transitionItem.getCompanyKeyDateMandatoryFields().add(dateOfStartActivity);
    });
    transitionItems.addAll(dateOfStartOfActivityTransitionItems);

    List<TransitionItem> incoorporateDateTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_incorporationDate);
    incoorporateDateTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_incorporationDate);
      transitionItem.getCompanyKeyDateMandatoryFields().add(incoorporateDate);
    });
    transitionItems.addAll(incoorporateDateTransitionItems);

    transitionItemRepository.saveAll(transitionItems);


  }
}
