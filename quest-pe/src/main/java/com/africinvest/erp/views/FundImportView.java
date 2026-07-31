package com.africinvest.erp.views;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(Fund.class)
public interface FundImportView {

  @IdMapping
  Long getId();

  String getName();


}