package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.fund.Fund;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class FundExtraDetails extends ExtraDetails implements Serializable {
    String fundType;
    String fundStatus;
    String currency;

    public FundExtraDetails(Fund fund) {
        if(fund != null)
        {
            if(fund.getFundType() != null && fund.getFundType().getValue() != null) this.fundType = fund.getFundType().getValue();
            if(fund.getFundStatus() != null && fund.getFundStatus().getValue() != null) this.fundStatus = fund.getFundStatus().getValue();
            if(fund.getCurrency() != null && fund.getCurrency().getName() != null) this.currency = fund.getCurrency().getName();
        }
    }
}
