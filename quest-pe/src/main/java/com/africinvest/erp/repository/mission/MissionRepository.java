package com.africinvest.erp.repository.mission;

import com.africinvest.erp.domain.mission.Mission;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;


public interface MissionRepository extends JpaRepository<Mission, Long>,
    PagingAndSortingRepository<Mission, Long>,
    JpaSpecificationExecutor<Mission> {

  Page<Mission> findAll(Pageable paging);


  @Query("select  mission from  Mission as mission where mission.label LIKE %?1% ")
  List<Mission> findMissionByLabelLike(String word);

}
