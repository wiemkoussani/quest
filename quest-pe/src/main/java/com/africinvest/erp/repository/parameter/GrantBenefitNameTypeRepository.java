package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.BenefitNameType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrantBenefitNameTypeRepository extends JpaRepository<BenefitNameType, Long> {

  public List<BenefitNameType> findByActiveTrueOrderBySortRankAsc();

  List<BenefitNameType> findByValueAndActiveTrue(String cellValue);
}
