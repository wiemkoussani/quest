package com.africinvest.erp.repository.thirdParty;

import com.africinvest.erp.domain.ExternalEvent.ExternalEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface ExternalEventRepository extends JpaRepository<ExternalEvent, Long> {

  @Transactional
  @Modifying
  @Query("delete from ExternalEvent e where e.id = ?1")
  void deleteById(Long id);

  @Query("select e from ExternalEvent e where e.externalCalendarId = ?1")
  List<ExternalEvent> findAllByExternalCalendarId(Long externalId);

  @Query("select e from ExternalEvent e where e.externalCalendarId in ?1")
  List<ExternalEvent> findAllByExternalCalendarIdIn(List<Long> ids);
}
