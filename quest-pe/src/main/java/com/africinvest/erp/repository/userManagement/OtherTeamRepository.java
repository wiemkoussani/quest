package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.OtherTeam;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface OtherTeamRepository extends CrudRepository<OtherTeam, Long>,
    RevisionRepository<OtherTeam, Long, Integer> {

  public List<OtherTeam> findAll();

  public List<OtherTeam> findOtherTeamByEmail(String email);
}
