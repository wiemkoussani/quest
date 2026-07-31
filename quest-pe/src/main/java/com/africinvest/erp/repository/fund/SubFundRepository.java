package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface SubFundRepository extends JpaRepository<SubFund, Long>, JpaSpecificationExecutor<SubFund>, GenericDeleteRepository<SubFund, Long> {

    List<SubFund>findByFund_IdAndActiveTrueOrderByReleaseYearAsc(Long fundId);
    List<SubFund> findByActiveTrueOrderByFund_NameAscReleaseYearAsc();

    SubFund findByFundAndActiveTrueAndReleaseYear(Fund fund, Integer releaseYear);

}
