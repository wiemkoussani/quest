package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.UnlockRequestStatusEnum;
import java.util.Map;
import java.util.Set;

public interface IUnlockRequestHistoryService {

  UnlockRequestHistory createUnlockRequestHistory(GrantStatusEnum status);

  UnlockRequestHistory save(UnlockRequestHistory unlockRequestHistory);

  void setUnlockRequestHistoryToRelatedGrant(Map<FtiGrant, GrantTypeEnum> mapGrantType, UnlockRequestHistory unlockRequestHistory);

  UnlockRequestHistory getLastUnlockRequestHistory(FtiGrant grant);

  UnlockRequestStatusEnum getProcessStatusFromGrant(FtiGrant grant, GrantStatusEnum status);

  void setUnlockRequestHistoryToRelatedGrant(FtiGrant grant, Set<UnlockRequestHistory> unlockRequestHistorySet);

}
