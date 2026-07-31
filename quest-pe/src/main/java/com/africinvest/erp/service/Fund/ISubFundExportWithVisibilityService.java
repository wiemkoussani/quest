package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundExportFto;
import com.africinvest.erp.dto.fund.SubFundExportDto;

import java.util.Date;

public interface ISubFundExportWithVisibilityService {
    DocumentDto exportSubFunds(
            SpecificationConfig specificationConfig, SubFundExportDto subFundExportDto, Date date,Long fundId);
}
