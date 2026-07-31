package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface OtherGovernorateRepository extends JpaRepository<OtherGovernorate, Long> {

  public List<OtherGovernorate> findByActiveTrueOrderBySortRankAsc();

  List<OtherGovernorate> findByNameAndActiveTrue(String cellValue);

  List<OtherGovernorate> findByActive(boolean b);
}
