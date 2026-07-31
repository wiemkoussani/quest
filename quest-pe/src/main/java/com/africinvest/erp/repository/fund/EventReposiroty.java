package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Event;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventReposiroty extends CrudRepository<Event, Long>,
    JpaSpecificationExecutor<Event>, RevisionRepository<Event, Long, Integer> {

  public Page<Event> findAll(Pageable pageable);

  @Query("select distinct event from Event as event where event.startDate >= ?1 and event.endDate <= ?2")
  public List<Event> findBetweenDates(Date startDate, Date endDate);

  @Modifying
  @NativeQuery("delete from EVENT_USER where USER_ID = ?1")
  public void deleteUser(Long userId);

  @Query("select distinct event from Event as event join event.users as u  where u.id = ?1 and event.startDate >= ?2 and event.endDate <= ?3")
  public List<Event> findUserEventsBetweenDates(Long userId, Date startDate, Date endDate);

}
