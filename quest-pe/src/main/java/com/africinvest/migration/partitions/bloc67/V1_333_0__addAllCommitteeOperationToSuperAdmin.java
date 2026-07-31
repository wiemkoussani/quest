package com.africinvest.migration.partitions.bloc67;

import com.africinvest.erp.domain.committee.CommitteeOperation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.committee.CommitteeOperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

public class V1_333_0__addAllCommitteeOperationToSuperAdmin extends BaseJavaMigration {

  private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);
  private final CommitteeOperationRepository committeeOperationRepository = SpringUtility.getBean(CommitteeOperationRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Role> roles = roleRepository.findByRole("Super Admin");
    if (roles.isEmpty()) {
      throw new RuntimeException("Super Admin role not found");
    } else if (roles.size() > 1) {
      throw new RuntimeException("Multiple Super Admin roles found");
    }
    List<CommitteeOperation> committeeOperations = (List<CommitteeOperation>) committeeOperationRepository.findAll();
    Role role = roles.get(0);
    role.setCommitteeOperations(new HashSet<>(committeeOperations));
    roleRepository.save(role);

  }


}
