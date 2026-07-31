package com.africinvest.erp.service.impl.accessRights;

import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import java.util.List;

public interface IAccessRightsUtils {

  List<Long> getOwnerIds(AccessRightsModuleEnum module, Long entityId);
}
