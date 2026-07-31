package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.dto.cashflow.CashflowFieldValuesDto;
import com.africinvest.erp.dto.committee.CommitteeMeetingCashflowDto;
import com.africinvest.erp.dto.company.CompanyLiteDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.document.DocumentLiteDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoLiteDto;
import com.africinvest.erp.dto.loan.LoanLiteDto;
import com.africinvest.erp.dto.loan.LoanPortionShortcutDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Setter
@Getter
@NoArgsConstructor
public class FundCashflowLiteDto {
    private double amountInLcy;

    private double averageCostPricePerShare;

    private double amountInFcy;

    private double amountInvestedInSPV;

    private double balanceLoan;

    private CompanyLiteDto company;

    private Date cessionDate;

    private Date date;

    private String desciption;

    private double exchangeRate;

    private double ebitdaMultiple;

    private ParameterDto exitType;

    private FundNameDto fund;

    private Long id;

    private Long nominalValue;

    private Long numberOfCB;

    private Long numberOfShares;

    private double pricePerShare;

    private double per;

    private double pricePerCB;

    private double priceToBook;

    private double partialExitCashflow;

    private double preMoneyValuation;

    private double postMoneyValuation;

    private double partCedeeEquity;

    private double partNonCedeeEquity;

    private double partCedeeDebt;

    private double partNonCedeeDebt;

    private double realized;

    private double stockAction;

    private InvestementCashflowTypeDto transactionNature;

    private double unrealizadCashflow;

    private ParameterDto valuationMethod;

  private List<DocumentLiteDto> documents = new ArrayList<DocumentLiteDto>();

    private boolean temporary;

    private boolean duplicate;

    private CurrencyDto currency;

    private double multipleSales;

    private Integer yearOfReference =0;

    private LoanPortionShortcutDto selectedLoanPortion;

    private LoanLiteDto loan;

    private ParameterDto cashflowStage;

    private double sharePremium;

    private ParameterDto options;

    private DealNameDto deal;

    private Long permissionLevel = 0L;

    private InstrumentInfoLiteDto instrument;

    private boolean enableAutoConversion;

    private CalculationMethodEnum calculationMethod;

    private MultiCurrencyAmount totalValueOfSharesExitedPerceivedAtTotalValuePerShare= new MultiCurrencyAmount();

    private List<CashflowFieldValuesLiteDto> cashflowFieldValues=new ArrayList<>();

    private SubFundDto subFund;

    private InvestmentScopeEnum investmentScope;

    private CommitteeMeetingCashflowDto committeeMeeting;

    private Double forexRateICToFC ;

    private Double forexRateICToCC ;




}
