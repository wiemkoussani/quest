package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.UserProfile;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface UserProfileRepository extends CrudRepository<UserProfile, Long>,
    RevisionRepository<UserProfile, Long, Integer> {

  public List<UserProfile> findAll();
}
