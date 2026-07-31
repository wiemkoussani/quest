package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.dto.committee.CommitteeMeetingDto;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionShortcutDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
public class FundCashflowDto {

  private Date date;

  private String desciption;

  private CompanyDto company;

  private Date cessionDate;

  private FundNameDto fund;

  private Long id;

  private double amountInLcy;

  private double averageCostPricePerShare;

  private double amountInFcy;

  private double amountInvestedInSPV;

  private double balanceLoan;

  private double exchangeRate;

  private double ebitdaMultiple;

  private ParameterDto exitType;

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

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  private boolean temporary;

  private boolean duplicate;

  private CurrencyDto currency;

  private double multipleSales;

  private Integer yearOfReference =0;

  private LoanPortionShortcutDto selectedLoanPortion;

  private LoanDto loan;

  private ParameterDto cashflowStage;

  private double sharePremium;

  private ParameterDto options;

  private DealNameDto deal;

  private Long permissionLevel = 0L;

  private InstrumentInfoDto instrument;

  private boolean enableAutoConversion;

  private CalculationMethodEnum calculationMethod;

  private MultiCurrencyAmount totalValueOfSharesExitedPerceivedAtTotalValuePerShare= new MultiCurrencyAmount();

  private List<CashflowFieldValuesLiteDto> cashflowFieldValues=new ArrayList<>();

  private SubFundDto subFund;

  private InvestmentScopeEnum investmentScope;

  private CommitteeMeetingDto committeeMeeting;

  private Double forexRateICToFC ;

  private Double forexRateICToCC ;






  public FundCashflowDto(boolean initializeFields) {
    if (initializeFields) {
      initializeNumericFields();
    }
  }

  private void initializeNumericFields() {
    Field[] fields = this.getClass().getDeclaredFields();
    for (Field field : fields) {
      if (!field.getName().equals("id")) {
        field.setAccessible(true);
        try {
          if (Number.class.isAssignableFrom(field.getType())) {
            if (field.getType() == Long.class) {
              field.set(this, 0L);
            } else if (field.getType() == double.class) {
              field.set(this, 0.0);
            }
          } else if (field.getType() == double.class) {
            field.set(this, 0.0);
          } else if (field.getType() == long.class) {
            field.set(this, 0L);
          } else if (field.getType() == MultiCurrencyAmount.class) {
            Object multiCurrencyAmount = field.get(this);
            if (multiCurrencyAmount != null) {
              Field[] subfields = multiCurrencyAmount.getClass().getDeclaredFields();
              for (Field subfield : subfields) {
                subfield.setAccessible(true);
                if (subfield.getType() == BigDecimal.class) {
                  subfield.set(multiCurrencyAmount, BigDecimal.ZERO);
                }
              }
            }
          }
        } catch (IllegalAccessException e) {
          System.err.printf("Unable to initialize field: %s%n", field.getName());
        }
      }
    }
  }
}