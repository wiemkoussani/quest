package com.africinvest.erp.repository.accessRights;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Privilege;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface PrivilegeRepository extends JpaRepository<Privilege, Long>, RevisionRepository<Privilege, Long, Integer> {


  List<Privilege> findByViewSectionsContainingOrEditSectionsContaining(AccessRightsSection viewSubModule,
      AccessRightsSection editSubModule);
}
