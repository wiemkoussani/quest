package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanySummaryGridProjection implements OwnedEntity {

  private Long id;
  private AfricinvestEntityCategoryEnum category;
  private CompanyDynamicStatusEnum dynamicCompanyStatus;
  private String name;
  private String shortName;
  private Address fullAddress;
  private Parameter type;
  private Investor investor;
  private Set<AIUser> companyOwners;
  private boolean hasGrant;
  private boolean confidential;
  private String rib;
  private String uniqueIdentifier;
  private Date issuanceDate;

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (companyOwners != null) {
      owners.addAll(companyOwners);
    }
    return owners;
  }
}
