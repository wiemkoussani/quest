package com.africinvest.erp.domain.accessRights;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import java.util.List;

public interface OwnedEntityDealOrFundRelated extends OwnedEntity {

  List<Deal> getDeals();

  List<Fund> getFunds();

}
