package com.africinvest.erp.views;

import com.africinvest.erp.domain.crm.Contact;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(Contact.class)
public interface ContactImportView {

  @IdMapping
  Long getId();

  String getFirstName();

  String getLastName();


}