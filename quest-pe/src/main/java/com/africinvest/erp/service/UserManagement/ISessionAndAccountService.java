package com.africinvest.erp.service.UserManagement;

public interface ISessionAndAccountService {

  public boolean validateUniqueUnlockUrl(String uniqueUrl);

  public String UnlockUserAccount(String uniqueUrl, String token);

}
