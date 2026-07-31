package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.ExtraDetails;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.Set;

@EntityView(Investor.class)
public interface InvestorView {

  @IdMapping
  Long getId();

  AfricinvestEntitySummaryView getInvestorEntity();

  String getAdress();

  String getAbout();

  Set<CountryView> getCountries();

  ParameterView getInvestorCategory();

  InvestorStatusEnum getStatus();

  AddressInvestorView getFullAddress();

  @EntityView(AfricinvestEntitySummary.class)
  public interface AfricinvestEntitySummaryView {

    @IdMapping
    Long getId();

    boolean isActive();

    AfricinvestEntityCategoryEnum getCategory();

    String getName();

    AfricinvestEntityEnumType getType();

    String getSubType();

    ExtraDetails getExtraDetails();
  }

  @EntityView(Address.class)
  public interface AddressInvestorView {

    String getAddress();
  }
}