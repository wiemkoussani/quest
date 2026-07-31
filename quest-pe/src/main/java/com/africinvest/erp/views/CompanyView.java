package com.africinvest.erp.views;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.views.DealView.AddressView;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;

@EntityView(Company.class)
public interface CompanyView {

  @IdMapping
  Long getId();

  AfricinvestEntityCategoryEnum getCategory();

  AddressView getFullAddress();

  ParameterView getType();

  String getName();

  String getShortName();

  @Mapping("investor")
  InvestorCompanyView getRelatedInvestor();

  AIUserCompanyView getCompanyOwner();

  @EntityView(AIUser.class)
  public interface AIUserCompanyView {

    @IdMapping
    Long getId();

    String getFirstName();

    String getLastName();
  }

  @EntityView(Investor.class)
  public interface InvestorCompanyView {

    @IdMapping
    Long getId();

    String getShortName();
  }


}