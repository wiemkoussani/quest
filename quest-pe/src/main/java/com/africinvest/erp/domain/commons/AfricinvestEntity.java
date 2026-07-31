package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import jakarta.persistence.*;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;


@Entity
@Audited
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Getter
@Setter
@Table(name = "africinvest_entity")
public class AfricinvestEntity implements Serializable {

  protected AfricinvestEntityEnumType entityType;

  protected String entitySubType;

  @Id
  @GeneratedValue(generator = "AfricainvestSequence", strategy = GenerationType.SEQUENCE)
  @SequenceGenerator(name = "AfricainvestSequence", allocationSize = 10)
  protected Long id;

  @OneToOne(mappedBy = "africinvestEntity")
  private AfricinvestEntitySummary summary;

  @OneToOne(mappedBy = "relatedTo", fetch = FetchType.LAZY)
  @NotAudited
  private DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfiguration;


  @PrePersist
  @PreUpdate
  public void updateEntitySubStatus() {
    if (this instanceof InvestorVehicle) {
      this.setEntitySubType("Vehicle");
    } else if (this instanceof Investor) {
      this.setEntitySubType("Investor");
    } else if (this instanceof Company company1) {
      CompanyDynamicStatusEnum companyStatus = company1.getDynamicCompanyStatus();
      if (companyStatus != null) {
        this.setEntitySubType(companyStatus.toString());
      }
    } else if (this instanceof OtherCompany company) {
      this.setEntitySubType(company.getType().getValue());
    }
    if (this instanceof FundRaising) {
      this.setEntitySubType("FUNDRAISING");
    }
  }

  public AfricinvestEntityDto toAfricinvestEntityDto() {
    AfricinvestEntityDto dto = new AfricinvestEntityDto();
    dto.setId(id);
    if (this instanceof Investor) {

      String investorName = this.getSummary().getName();
      dto.setName(investorName);
      dto.setType(AfricinvestEntityEnumType.COMPANY);
      dto.setCategory(AfricinvestEntityCategoryEnum.INVESTOR);
    } else if (this instanceof Company company) {
      dto.setName(company.getShortName());
      dto.setType(AfricinvestEntityEnumType.COMPANY);
      dto.setCategory(company.getCategory());
    } /*else if (this instanceof OtherCompany) {
			dto.setName(((OtherCompany) this).getName());
			dto.setType(AfricinvestEntityEnumType.OTHER_COMPANY);
		} */ else if (this instanceof Contact contact) {
      dto.setName(contact.getFirstName() + " " + contact.getLastName());
      dto.setType(AfricinvestEntityEnumType.CONTACT);
    } else if (this instanceof AIUser user) {
      dto.setName(user.getFirstName() + " " + user.getLastName());
      dto.setType(AfricinvestEntityEnumType.USER);
    } else if (this instanceof Tag tag) {
      dto.setName(tag.getValue());
      dto.setType(AfricinvestEntityEnumType.TAG);
    } else if (this instanceof Fund fund) {
      dto.setName(fund.getShortName());
      dto.setType(AfricinvestEntityEnumType.FUND);
    } else if (this instanceof FundRaising fundRaising) {
      if (fundRaising.getFundName() != null && fundRaising.getInvestor() != null) {
        String investorName = fundRaising.getInvestor().getSummary().getName();
        dto.setName(fundRaising.getFundName().getShortName() + "_" + investorName);
      }
      dto.setType(AfricinvestEntityEnumType.FUNDRAISING);
    }
    // set subtype
    dto.setSubType(this.getEntitySubType());
    return dto;
  }

}
