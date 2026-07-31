package com.africinvest.migration.partitions.bloc93;

import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.formBuilder.CustomSectionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_427_0__updateCustomSectionTable extends BaseJavaMigration {

  private final CustomSectionRepository customSectionRepository = SpringUtility.getBean(CustomSectionRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    final String SHAREHOLDERS_AND_GOVERNANCE = "DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE";
    CustomSection esgSection = customSectionRepository.findByCustomFormModuleNameAndSectionNameAndIsDynamicSectionFalse(CustomFormModulesEnum.ESG, "ESG Snapshot");
    if (esgSection != null) {
      esgSection.setVisibilityKey("ESG.ESGFIRSTTAP");
      esgSection.setSectionName("ESG.ESGFIRSTTAP");
    }

    CustomSection stakeholderSection = customSectionRepository.findByCustomFormModuleNameAndSectionNameAndIsDynamicSectionFalse(CustomFormModulesEnum.STAKEHOLDER, "Stakeholders");
    if (stakeholderSection != null) {
      stakeholderSection.setVisibilityKey("DEAL.STAKEHOLDERS");
      stakeholderSection.setSectionName("DEAL.STAKEHOLDERS");
    }
    CustomSection shareholderSection = customSectionRepository.findByCustomFormModuleNameAndSectionNameAndIsDynamicSectionFalse(CustomFormModulesEnum.SHAREHOLDER, "Shareholders And Governance");
    if (shareholderSection != null) {
      shareholderSection.setVisibilityKey(SHAREHOLDERS_AND_GOVERNANCE);
      shareholderSection.setSectionName(SHAREHOLDERS_AND_GOVERNANCE);
    }

    CustomSection section = customSectionRepository.findByCustomFormModuleNameAndSectionNameAndIsDynamicSectionFalse(CustomFormModulesEnum.COMMITTEE_MEMBER, "Shareholders And Governance");
    if (section != null) {
      section.setVisibilityKey(SHAREHOLDERS_AND_GOVERNANCE);
      section.setSectionName(SHAREHOLDERS_AND_GOVERNANCE);
    }
    CustomSection loanSection = customSectionRepository.findByCustomFormModuleNameAndSectionNameAndIsDynamicSectionFalse(CustomFormModulesEnum.LOAN, "Loan");
    if (loanSection != null) {
      loanSection.setVisibilityKey("LOANS.LOANS");
      loanSection.setSectionName("LOANS.LOANS");
    }
  }
}