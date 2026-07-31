package com.africinvest.erp.repository.mission;


import com.africinvest.erp.domain.mission.OtherReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface OtherReservationRepository extends JpaRepository<OtherReservation, Long>,
    PagingAndSortingRepository<OtherReservation, Long>, JpaSpecificationExecutor<OtherReservation> {

  Page<OtherReservation> findAll(Specification<OtherReservation> specification,
      Pageable pageable);
}
