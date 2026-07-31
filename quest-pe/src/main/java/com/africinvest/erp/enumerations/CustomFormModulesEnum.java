package com.africinvest.erp.enumerations;

import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.shareholding.Shareholding;
import java.util.Arrays;

public enum CustomFormModulesEnum {
  CONTACT("FORM_BUILDER.CONTACT", Contact.class.getCanonicalName(), AccessRightsModuleEnum.CONTACT),
  DEAL("FORM_BUILDER.DEAL", Deal.class.getCanonicalName(), AccessRightsModuleEnum.PIPELINE),
  FUND("FORM_BUILDER.FUND", Fund.class.getCanonicalName(), AccessRightsModuleEnum.FUND),
  INVESTOR("FORM_BUILDER.INVESTOR", Investor.class.getCanonicalName(), AccessRightsModuleEnum.INVESTOR),
  COMPANY("FORM_BUILDER.COMPANIES", Company.class.getCanonicalName(), AccessRightsModuleEnum.COMPANY),
  STAKEHOLDER("FORM_BUILDER.STAKEHOLDER", Stakeholder.class.getCanonicalName(), null),
  SHAREHOLDER("FORM_BUILDER.SHAREHOLDER", Shareholding.class.getCanonicalName(), null),
  COMMITTEE_MEMBER("FORM_BUILDER.COMMITTEE_MEMBER", CommitteeMember.class.getCanonicalName(), null),
  LOAN("FORM_BUILDER.LOAN", Loan.class.getCanonicalName(), null),
  ESG("FORM_BUILDER.ESG", FicheESG.class.getCanonicalName(), null);
  private final String visibilityKey;
  private final String canonicalName;
  private final AccessRightsModuleEnum accessRightsModuleEnum;

  CustomFormModulesEnum(String visibilityKey, String canonicalName, AccessRightsModuleEnum accessRightsModuleEnum) {
    this.visibilityKey = visibilityKey;
    this.canonicalName = canonicalName;
    this.accessRightsModuleEnum = accessRightsModuleEnum;
  }

  public String getCanonicalName() {
    return this.canonicalName;
  }

  public String getVisibilityKey() {
    return this.visibilityKey;
  }

  public AccessRightsModuleEnum getAccessRightsModuleEnum() {
    return accessRightsModuleEnum;
  }

  public static CustomFormModulesEnum getByAccessRightsModule(AccessRightsModuleEnum accessRightsModule) {
    if (accessRightsModule == null) {
      return null;
    }
    return Arrays.stream(CustomFormModulesEnum.values())
        .filter(module -> accessRightsModule.equals(module.getAccessRightsModuleEnum()))
        .findFirst()
        .orElse(null);
  }
}
