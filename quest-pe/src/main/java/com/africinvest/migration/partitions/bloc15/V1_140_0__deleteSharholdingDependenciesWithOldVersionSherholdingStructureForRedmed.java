package com.africinvest.migration.partitions.bloc15;

import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_140_0__deleteSharholdingDependenciesWithOldVersionSherholdingStructureForRedmed extends
    BaseJavaMigration {

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);
  private final ShareholdingRepository shareholdingRepository = SpringUtility.getBean(
      ShareholdingRepository.class);

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  @Override
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (client.equals("redmed")) {
      List<Long> ContactsIds = africinvestEntitySummaryRepository.findByType(
              AfricinvestEntityEnumType.CONTACT).stream().map(contact -> contact.getId())
          .collect(Collectors.toList());
      shareholdingRepository.deleteAllByShareholderIdIn(ContactsIds);
    }

  }
}
