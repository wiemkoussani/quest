package com.africinvest.erp.repository.accessRights;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccessRightsSectionRepository extends JpaRepository<AccessRightsSection, Long> {

  Set<AccessRightsSection> findByModule(AccessRightsModuleEnum module);

  Optional<AccessRightsSection> findByModuleAndSectionName(AccessRightsModuleEnum module, String sectionName);

}
