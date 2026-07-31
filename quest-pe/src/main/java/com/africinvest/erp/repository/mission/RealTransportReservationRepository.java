package com.africinvest.erp.repository.mission;

import com.africinvest.erp.domain.mission.RealTransportReservation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface RealTransportReservationRepository extends
    JpaRepository<RealTransportReservation, Long>,
    PagingAndSortingRepository<RealTransportReservation, Long> {

  @Modifying
  @Query("delete from RealTransportReservation where id in ?1")
  void deleteByIds(List<Long> ids);
}
