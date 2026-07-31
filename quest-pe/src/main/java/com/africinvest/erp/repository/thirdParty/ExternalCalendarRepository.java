package com.africinvest.erp.repository.thirdParty;

import com.africinvest.erp.domain.thirdParty.ExternalCalendar;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ExternalCalendarRepository extends JpaRepository<ExternalCalendar, Long>, JpaSpecificationExecutor<ExternalCalendar> {

  @Query("select ec from ExternalCalendar as ec where ec.id=?1")
  ExternalCalendar findBy_Id(Long id);

  @Query("select CASE WHEN COUNT(ec) > 0 THEN true ELSE false END from ExternalCalendar as ec where ec.name=?1")
  boolean existsByName(String name);


  @Query("select e.id from ExternalCalendar e where e.thirdPartyConfiguration.id = ?1")
  List<Long> findAllByThirdPartyConfiguration_Id(Long thirdPartyConfigurationId);


  @Transactional
  @Modifying
  @Query("delete from ExternalCalendar e where e.id in ?1")
  int deleteAllByIdIn(List<Long> thirdPartyConfigurationId);
}
