package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoModelDTO;
import com.africinvest.erp.dto.fund.FundModelDTO;
import com.africinvest.erp.dto.loan.LoanModelDTO;
import com.africinvest.erp.dto.parameter.InvestmentCashflowTypeModelDTO;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO representing a fund cashflow, combining legacy static fields
 * and dynamic cashflow field values.
 *
 * <p>
 * The static fields still exist for backward compatibility and will be removed
 * once all cashflow data is migrated to the dynamic model.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FundCashflowModelDTO {

    // --- Static fields (to be removed after migration to full dynamic model) ---
    private double amountInFcy;
    private double amountInLcy;
    private double exchangeRate;
    private Long numberOfShares;
    private double pricePerShare;
    private Long nominalValue;
    private double averageCostPricePerShare;
    private double balanceLoan;
    private Long numberOfCB;
    private double pricePerCB;
    private ParameterModelDTO exitType;
    private ParameterModelDTO valuationMethod;
    private double preMoneyValuation;
    private double postMoneyValuation;
    private double ebitdaMultiple;
    private Integer yearOfReference;
    private double per;
    private double priceToBook;
    private double amountInvestedInSPV;
    private LoanModelDTO loan;
    private ParameterModelDTO cashflowStage;
    private double realized;
    private ParameterModelDTO options;
    private CalculationMethodEnum calculationMethod;
    private InstrumentInfoModelDTO instrument;
    private FundModelDTO fund;
    private InvestmentCashflowTypeModelDTO transactionNature;



    //transaction nature w l fund
    /**
     * Dynamic cashflow field values associated with this cashflow record.
     */
    private Set<CashflowFieldValueModelDTO> cashflowFieldValues;

}

