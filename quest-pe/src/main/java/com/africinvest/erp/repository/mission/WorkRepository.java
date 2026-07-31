package com.africinvest.erp.repository.mission;

import com.africinvest.erp.domain.mission.Work;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface WorkRepository extends JpaRepository<Work, Long>,
    PagingAndSortingRepository<Work, Long> {

  @Query("select distinct work from Work as work where work.mission.id=?3 and ( (work.startDate >= ?1 and work.startDate <= ?2) or (work.endDate >= ?1 and work.endDate <= ?2))")
  List<Work> findBetweenDatesByMission(Date startDate, Date endDate, Long missionId);
}
