package com.africinvest.erp.repository.mission;


import com.africinvest.erp.domain.mission.TransportReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface TransportReservationRepository extends JpaRepository<TransportReservation, Long>,
    PagingAndSortingRepository<TransportReservation, Long>, JpaSpecificationExecutor<TransportReservation> {

  Page<TransportReservation> findAll(Specification<TransportReservation> specification,
      Pageable pageable);
}
