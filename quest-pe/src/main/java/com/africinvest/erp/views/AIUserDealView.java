package com.africinvest.erp.views;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.blazebit.persistence.view.EntityView;

@EntityView(AIUser.class)
public interface AIUserDealView {

  boolean isBackOffice();

  String getFirstName();

  String getLastName();
}