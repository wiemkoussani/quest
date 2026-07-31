package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import java.util.List;

public interface IAfricinvestEntityDealService {

  List<Deal> getDealsWithActiveAccess(Long fundId, AccessRightsDealSpecification accessRightsDealSpecification);

  List<Object> getDealGlobalSearch(String searchTerm, boolean includeAccessRights);

}
