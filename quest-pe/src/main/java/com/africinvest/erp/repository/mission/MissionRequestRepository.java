package com.africinvest.erp.repository.mission;

import com.africinvest.erp.domain.mission.MissionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MissionRequestRepository extends JpaRepository<MissionRequest, Long>,
    PagingAndSortingRepository<MissionRequest, Long>,
    JpaSpecificationExecutor<MissionRequest> {

  Page<MissionRequest> findAll(Pageable paging);
}
