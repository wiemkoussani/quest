package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.SubFundDto;

import java.util.Date;
import java.util.List;

public interface ISubFundService {
    void addMissingSubFunds(List<SubFund> subFunds, Date constitutionDate,Date preLiquidationOpeningDate, boolean isAutoUpdateSubFunds);

    void removeSubFundsBeforeConstitutionDate(List<SubFund> subFunds, Date constitutionDate, boolean isAutoUpdateSubFunds);

    void removeSubFundsAfterPreLiquidationOpeningDate(List<SubFund> subFunds, Date preLiquidationOpeningDate, boolean isAutoUpdateSubFunds);

    ResultListWrapper<SubFundDto> getSubFundsPageByFund(Long fundId, int page, int itemPerPage, SpecificationConfig specificationConfig, Date date);

    ResultListWrapper<SubFundDto> getSubFundsPage(int page, int itemPerPage, SpecificationConfig specificationConfig, Date date, boolean applyAccessRights,long ruleId);

    List<SubFundDto> getSubFundsListByFundId(Long fundId);

    List<SubFundDto> getAllSubFundsList();

    void getLatestSubFundsStateForAllFunds(List<SubFundDto> subFundDtoList, Date date);

}
