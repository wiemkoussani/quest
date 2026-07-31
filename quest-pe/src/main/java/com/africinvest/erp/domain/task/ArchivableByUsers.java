package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Collection;

public interface ArchivableByUsers {

  Collection<AIUser> getArchivedByUsers();

  void setArchived(Boolean archived);

}
