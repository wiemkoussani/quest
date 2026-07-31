package com.africinvest.erp.domain.accessRights;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import java.util.Set;

public interface OwnedEntity {

  Set<AfricinvestEntity> getOwnersSet();

  Long getId();

}
