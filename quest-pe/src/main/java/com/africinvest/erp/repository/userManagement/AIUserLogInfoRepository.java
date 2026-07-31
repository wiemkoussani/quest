package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.AIUserLogInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface AIUserLogInfoRepository extends CrudRepository<AIUserLogInfo, Long> {

  @Query("select log from AIUserLogInfo as log where log.loggedUser.id = ?1 order by log.logDate desc")
  public Page<AIUserLogInfo> findLogInfoPageByUser(Long userId, Pageable pageable);

  @Query("select count(log) from AIUserLogInfo as log where log.loggedUser.id = ?1")
  public Long countByUser(Long userId);

  public void deleteByLoggedUser_Id(Long id);
}
