package com.africinvest.migration.partitions.bloc42;

import com.africinvest.erp.domain.userManagement.OtherTeam;
import com.africinvest.erp.repository.userManagement.OtherTeamRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_241_0__deleteEmptyextendsTeamEmails extends BaseJavaMigration {

  private final OtherTeamRepository otherTeamRepository = SpringUtility.getBean(
      OtherTeamRepository.class
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Long> ids = otherTeamRepository.findAll().stream()
        .filter(team -> team.getName() == null || team.getEmail() == (null) || team.getName().equals("") || team.getEmail().equals(""))
        .map(OtherTeam::getId).collect(Collectors.toList());
    otherTeamRepository.deleteAllById(ids);
  }
}