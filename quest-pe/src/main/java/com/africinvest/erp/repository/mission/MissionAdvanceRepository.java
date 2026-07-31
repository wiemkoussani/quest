package com.africinvest.erp.repository.mission;

import com.africinvest.erp.domain.mission.MissionAdvance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MissionAdvanceRepository extends JpaRepository<MissionAdvance, Long> {

}
