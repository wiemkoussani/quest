package com.africinvest.erp.service.impl.loan;

import com.africinvest.erp.converters.mappers.CurrencyMapper;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class LoanUtilsService {

  private final CurrencyMapper currencyMapper;

  public void updateLoanPortionLinkedReceivable(LoanPortionDto portion) {
    if (portion.getReceivableDto() != null) {
      portion.getReceivableDto().setPaymentDate(portion.getRepaymentDate().getTime());
      portion.getReceivableDto().setAmount(portion.getTotalRepayment());
      if (portion.getReceivableDto().getCashflow() != null) {
        portion.getReceivableDto().getCashflow().setAmountInFcy(portion.getTotalRepayment());
        portion.getReceivableDto().getCashflow().setDate(portion.getRepaymentDate());
      }
      if (portion.getReceivableDto().getDistribution() != null) {
        portion.getReceivableDto().getDistribution().setAmount(portion.getTotalRepayment());
      }
    }
  }


  public boolean loanHasChanged(Loan originalLoan, LoanDto modifiedLoan) {
    return Double.compare(originalLoan.getAmount(), modifiedLoan.getAmount()) != 0
        || Integer.compare(originalLoan.getDuration(), modifiedLoan.getDuration()) != 0
        || Integer.compare(originalLoan.getPeriodicity(), modifiedLoan.getPeriodicity()) != 0
        || Double.compare(originalLoan.getRatePercentage(), modifiedLoan.getRatePercentage()) != 0
        || originalLoan.getFirstPayDate().compareTo(modifiedLoan.getFirstPayDate()) != 0
        || originalLoan.getSignatureDate().compareTo(modifiedLoan.getSignatureDate()) != 0
        || !originalLoan.getType().equals(modifiedLoan.getType())
        || originalLoan.isCapitalizedInterest() != modifiedLoan.isCapitalizedInterest()
        || originalLoan.isInterestCapitalization() != modifiedLoan.isInterestCapitalization()
        || originalLoan.isRegularPayment() != modifiedLoan.isRegularPayment()
        || originalLoan.isDatesEffectCalculation() != modifiedLoan.isDatesEffectCalculation()
        || loanCurrencyIsChanged(originalLoan.getCurrency(),
        modifiedLoan.getCurrency() != null ? currencyMapper.currencyDtoToCurrency(
            modifiedLoan.getCurrency()) : null)
        || !originalLoan.getGracePeriod().equals(modifiedLoan.getGracePeriod())
        || originalLoan.getSpv() == null && modifiedLoan.getSpv() != null
        || originalLoan.getSpv() != null && modifiedLoan.getSpv() == null
        || originalLoan.getSpv() != null && !originalLoan.getSpv().getId().equals(modifiedLoan.getSpv().getId());
  }

  private boolean loanCurrencyIsChanged(Currency oldCurrency, Currency newCurrency) {
    if (oldCurrency == null && newCurrency == null) {
      return false;
    }
    if (oldCurrency == null) {
      return true;
    }
    if (newCurrency == null) {
      return true;
    } else {
      return !oldCurrency.getId().equals(newCurrency.getId());
    }
  }

}
