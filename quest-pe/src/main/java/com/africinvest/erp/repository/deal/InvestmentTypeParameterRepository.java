package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.enumerations.DealTypeEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvestmentTypeParameterRepository extends
    JpaRepository<InvestmentTypeParameter, Long> {

  public List<InvestmentTypeParameter> findByActiveTrueOrderBySortRankAsc();

  List<InvestmentTypeParameter> findByValue(String value);

  List<InvestmentTypeParameter> findByValueAndActiveTrue(String value);

  InvestmentTypeParameter findInvestmentTypeParameterByInvestmentType(DealTypeEnum parentType);

  InvestmentTypeParameter findInvestmentTypeParameterByInvestmentTypeAndActiveTrue(
      DealTypeEnum parentType);

}
