package com.africinvest.migration.partitions.bloc1_9;

import com.africinvest.erp.dto.formBuilder.CustomFieldSetDto;
import com.africinvest.erp.dto.formBuilder.CustomFormDto;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_30_1__InitStaticFieldsets extends BaseJavaMigration {

  private final FormBuilderService formBuilderService = SpringUtility.getBean(
      FormBuilderService.class);

  @Override
  //
  public void migrate(Context context) throws Exception {
    initContactProfileForm();
    initContactKYCForm();
    initFundProfileForm();
    initCompanyProfileForm();
    initInvestorProfileForm();
    initInvestorKYCForm();

  }

  public void initContactProfileForm() {
    List<CustomFieldSetDto> contactProfileFieldsets = new ArrayList<>();
    final CustomFieldSetDto contactInformationFieldset = new CustomFieldSetDto();
    contactInformationFieldset.setStaticFieldset(true);
    contactInformationFieldset.setHtmlId("Contact: Information");
    contactInformationFieldset.setFieldsetName("Contact information");
    contactInformationFieldset.setOrder(0);
    contactProfileFieldsets.add(contactInformationFieldset);

    final CustomFieldSetDto contactAffiliationFieldset = new CustomFieldSetDto();
    contactAffiliationFieldset.setStaticFieldset(true);
    contactAffiliationFieldset.setHtmlId("Contact: Affiliation");
    contactAffiliationFieldset.setFieldsetName("Affiliation");
    contactAffiliationFieldset.setOrder(1);
    contactProfileFieldsets.add(contactAffiliationFieldset);

    final CustomFieldSetDto contactDetailsFieldset = new CustomFieldSetDto();
    contactDetailsFieldset.setStaticFieldset(true);
    contactDetailsFieldset.setHtmlId("Contact: Details");
    contactDetailsFieldset.setFieldsetName("Contact details");
    contactDetailsFieldset.setOrder(2);
    contactProfileFieldsets.add(contactDetailsFieldset);

    CustomFormDto contactProfileFormDto = formBuilderService.getCustomFormByEntityScope(
        SubModuleScopeEnum.CONTACT_PROFILE);
    if (contactProfileFormDto == null) {
      contactProfileFormDto = new CustomFormDto();
      contactProfileFormDto.setEntityScope(SubModuleScopeEnum.CONTACT_PROFILE);
    }
    contactProfileFormDto.getFieldSets().addAll(contactProfileFieldsets);

    formBuilderService.manageCustomForm(contactProfileFormDto);
  }

  public void initContactKYCForm() {
    List<CustomFieldSetDto> contactKYCFieldsets = new ArrayList<>();
    final CustomFieldSetDto contactKYCFieldset = new CustomFieldSetDto();
    contactKYCFieldset.setStaticFieldset(true);
    contactKYCFieldset.setHtmlId("Contact KYC");
    contactKYCFieldset.setFieldsetName("KYC");
    contactKYCFieldset.setOrder(0);
    contactKYCFieldsets.add(contactKYCFieldset);

    CustomFormDto contactKYCFormDto = formBuilderService.getCustomFormByEntityScope(
        SubModuleScopeEnum.CONTACT_KYC);
    if (contactKYCFormDto == null) {
      contactKYCFormDto = new CustomFormDto();
      contactKYCFormDto.setEntityScope(SubModuleScopeEnum.CONTACT_KYC);
    }
    contactKYCFormDto.getFieldSets().addAll(contactKYCFieldsets);

    formBuilderService.manageCustomForm(contactKYCFormDto);
  }

  public void initFundProfileForm() {
    List<CustomFieldSetDto> fundProfileFieldsets = new ArrayList<>();

    final CustomFieldSetDto fundProfileFieldset = new CustomFieldSetDto();
    fundProfileFieldset.setStaticFieldset(true);
    fundProfileFieldset.setHtmlId("Fund: Profile");
    fundProfileFieldset.setFieldsetName("Profile");
    fundProfileFieldset.setOrder(0);
    fundProfileFieldsets.add(fundProfileFieldset);

    final CustomFieldSetDto fundMainTermsFieldset = new CustomFieldSetDto();
    fundMainTermsFieldset.setStaticFieldset(true);
    fundMainTermsFieldset.setHtmlId("Fund: Main Terms");
    fundMainTermsFieldset.setFieldsetName("Main Terms");
    fundMainTermsFieldset.setOrder(1);
    fundProfileFieldsets.add(fundMainTermsFieldset);

    final CustomFieldSetDto fundFeesFieldset = new CustomFieldSetDto();
    fundFeesFieldset.setStaticFieldset(true);
    fundFeesFieldset.setHtmlId("Fund: Fees");
    fundFeesFieldset.setFieldsetName("Fees");
    fundFeesFieldset.setOrder(2);
    fundProfileFieldsets.add(fundFeesFieldset);

    final CustomFieldSetDto fundDatesFieldset = new CustomFieldSetDto();
    fundDatesFieldset.setStaticFieldset(true);
    fundDatesFieldset.setHtmlId("Fund: Dates");
    fundDatesFieldset.setFieldsetName("Dates");
    fundDatesFieldset.setOrder(3);
    fundProfileFieldsets.add(fundDatesFieldset);

    CustomFormDto fundProfileFormDto = formBuilderService.getCustomFormByEntityScope(
        SubModuleScopeEnum.FUND_PROFILE);
    if (fundProfileFormDto == null) {
      fundProfileFormDto = new CustomFormDto();
      fundProfileFormDto.setEntityScope(SubModuleScopeEnum.FUND_PROFILE);
    }
    fundProfileFormDto.getFieldSets().addAll(fundProfileFieldsets);

    formBuilderService.manageCustomForm(fundProfileFormDto);
  }

  public void initCompanyProfileForm() {
    List<CustomFieldSetDto> companyProfileFieldsets = new ArrayList<>();

    final CustomFieldSetDto companyMainInfoFieldset = new CustomFieldSetDto();
    companyMainInfoFieldset.setStaticFieldset(true);
    companyMainInfoFieldset.setHtmlId("Company: main form");
    companyMainInfoFieldset.setFieldsetName("Main Information");
    companyMainInfoFieldset.setOrder(0);
    companyProfileFieldsets.add(companyMainInfoFieldset);

    final CustomFieldSetDto companyRegionFieldset = new CustomFieldSetDto();
    companyRegionFieldset.setStaticFieldset(true);
    companyRegionFieldset.setHtmlId("Company: region form");
    companyRegionFieldset.setFieldsetName("Region");
    companyRegionFieldset.setOrder(1);
    companyProfileFieldsets.add(companyRegionFieldset);

    final CustomFieldSetDto companyActivityFieldset = new CustomFieldSetDto();
    companyActivityFieldset.setStaticFieldset(true);
    companyActivityFieldset.setHtmlId("Company: activity form");
    companyActivityFieldset.setFieldsetName("Activity");
    companyActivityFieldset.setOrder(2);
    companyProfileFieldsets.add(companyActivityFieldset);

    final CustomFieldSetDto companyMaintermsFieldset = new CustomFieldSetDto();
    companyMaintermsFieldset.setStaticFieldset(true);
    companyMaintermsFieldset.setHtmlId("Company: mainterms form");
    companyMaintermsFieldset.setFieldsetName("Main terms");
    companyMaintermsFieldset.setOrder(3);
    companyProfileFieldsets.add(companyMaintermsFieldset);

    CustomFormDto companyProfileFormDto = formBuilderService.getCustomFormByEntityScope(
        SubModuleScopeEnum.COMPANY_PROFILE);
    if (companyProfileFormDto == null) {
      companyProfileFormDto = new CustomFormDto();
      companyProfileFormDto.setEntityScope(SubModuleScopeEnum.COMPANY_PROFILE);
    }
    companyProfileFormDto.getFieldSets().addAll(companyProfileFieldsets);

    formBuilderService.manageCustomForm(companyProfileFormDto);
  }

  public void initInvestorProfileForm() {
    List<CustomFieldSetDto> InvestorProfileFieldsets = new ArrayList<>();

    final CustomFieldSetDto investorMainPofileFieldset = new CustomFieldSetDto();
    investorMainPofileFieldset.setStaticFieldset(true);
    investorMainPofileFieldset.setHtmlId("Investor: main profile");
    investorMainPofileFieldset.setFieldsetName("Profile");
    investorMainPofileFieldset.setOrder(0);
    InvestorProfileFieldsets.add(investorMainPofileFieldset);

    CustomFormDto investorProfileFormDto = formBuilderService.getCustomFormByEntityScope(
        SubModuleScopeEnum.INVESTOR_PROFILE);
    if (investorProfileFormDto == null) {
      investorProfileFormDto = new CustomFormDto();
      investorProfileFormDto.setEntityScope(SubModuleScopeEnum.INVESTOR_PROFILE);
    }
    investorProfileFormDto.getFieldSets().addAll(InvestorProfileFieldsets);

    formBuilderService.manageCustomForm(investorProfileFormDto);
  }

  public void initInvestorKYCForm() {
    List<CustomFieldSetDto> InvestorKYCFieldsets = new ArrayList<>();

    final CustomFieldSetDto investorKYCPofileFieldset = new CustomFieldSetDto();
    investorKYCPofileFieldset.setStaticFieldset(true);
    investorKYCPofileFieldset.setHtmlId("Investor: KYC profile");
    investorKYCPofileFieldset.setFieldsetName("Profile");
    investorKYCPofileFieldset.setOrder(0);
    InvestorKYCFieldsets.add(investorKYCPofileFieldset);

    CustomFormDto investorKYCFormDto = formBuilderService.getCustomFormByEntityScope(
        SubModuleScopeEnum.INVESTOR_KYC);
    if (investorKYCFormDto == null) {
      investorKYCFormDto = new CustomFormDto();
      investorKYCFormDto.setEntityScope(SubModuleScopeEnum.INVESTOR_KYC);
    }
    investorKYCFormDto.getFieldSets().addAll(InvestorKYCFieldsets);

    formBuilderService.manageCustomForm(investorKYCFormDto);
  }
}
