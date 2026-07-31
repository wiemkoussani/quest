import { Injectable } from '@angular/core';
import { Cashflow } from '../models/cashflow';
import { TransactionNature } from '../models/transaction-nature.enum';
import { isNil } from 'lodash';
import { noop } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class CashflowInitializerService {
  resetByTransaction: Map<string, any> = new Map();
  validationByTransaction: Map<string, any> = new Map();

  constructor() {}

  public initializeCashflowResetByTransaction() {
    this.resetByTransaction.set(TransactionNature.SUBSHARE, this.resetCashflowFirstSection);
    this.resetByTransaction.set(TransactionNature.SUBPREFSHARE, this.resetCashflowFirstSection);
    this.resetByTransaction.set(TransactionNature.BUYSHARE, this.resetCashflowFirstSection);
    this.resetByTransaction.set(TransactionNature.SELLSHARE, this.resetCashflowSecondSection);
    this.resetByTransaction.set(TransactionNature.RMBTSHARE, this.resetCashflowSecondSection);
    this.resetByTransaction.set(TransactionNature.DISCONVLOAN, this.resetCashflowThirdSection);
    this.resetByTransaction.set(TransactionNature.INT, this.resetCashflowThirdSection);
    this.resetByTransaction.set(TransactionNature.ALLOTSHARERSV, this.resetCashflowFourthSection);
    this.resetByTransaction.set(TransactionNature.ALLOTSHARESPLIT, this.resetCashflowFourthSection);
    this.resetByTransaction.set(TransactionNature.DIV, this.resetCashflowFourthSection);
    this.resetByTransaction.set(TransactionNature.CONV, this.resetCashflowFourthSection);
    this.resetByTransaction.set(TransactionNature.BUYBOND, this.resetCashflowFifthSection);
    this.resetByTransaction.set(TransactionNature.SELLBOND, this.resetCashflowFifthSection);
    this.resetByTransaction.set(TransactionNature.REDBOND, this.resetCashflowSixthSection);
    this.resetByTransaction.set(TransactionNature.FEENEG, this.resetCashflowSixthSection);
    this.resetByTransaction.set(TransactionNature.FEEPOS, this.resetCashflowSixthSection);
    this.resetByTransaction.set(TransactionNature.COUPON, this.resetCashflowSixthSection);
    this.resetByTransaction.set(TransactionNature.VALEQUITY, this.resetCashflowSixthSection);
    this.resetByTransaction.set(TransactionNature.VALLOAN, this.resetCashflowSixthSection);
    this.resetByTransaction.set(TransactionNature.TANT, this.resetCashflowSeventhSection);
    this.resetByTransaction.set(TransactionNature.VARINT, this.resetCashflowEighthSection);
  }

  public initializeCashflowValidationByTransaction() {
    this.validationByTransaction.set(TransactionNature.SUBSHARE, this.validCashflowFirstSection);
    this.validationByTransaction.set(TransactionNature.SUBPREFSHARE, this.validCashflowFirstSection);
    this.validationByTransaction.set(TransactionNature.BUYSHARE, this.validCashflowFirstSection);
    this.validationByTransaction.set(TransactionNature.SELLSHARE, this.validCashflowSecondSection);
    this.validationByTransaction.set(TransactionNature.RMBTSHARE, this.validCashflowSecondSection);
    this.validationByTransaction.set(TransactionNature.DISCONVLOAN, this.validCashflowThirdSection);
    this.validationByTransaction.set(TransactionNature.INT, this.validCashflowThirdSection);
    this.validationByTransaction.set(TransactionNature.ALLOTSHARERSV, this.validCashflowSecondSection);
    this.validationByTransaction.set(TransactionNature.ALLOTSHARESPLIT, this.validCashflowSecondSection);
    this.validationByTransaction.set(TransactionNature.DIV, this.validCashflowSecondSection);
    this.validationByTransaction.set(TransactionNature.CONV, this.validCashflowSecondSection);
    this.validationByTransaction.set(TransactionNature.BUYBOND, this.validCashflowFourthSection);
    this.validationByTransaction.set(TransactionNature.SELLBOND, this.validCashflowFourthSection);
    this.validationByTransaction.set(TransactionNature.REDBOND, this.validCashflowFifthSection);
    this.validationByTransaction.set(TransactionNature.FEENEG, this.validCashflowFifthSection);
    this.validationByTransaction.set(TransactionNature.FEEPOS, this.validCashflowFifthSection);
    this.validationByTransaction.set(TransactionNature.COUPON, this.validCashflowFifthSection);
    this.validationByTransaction.set(TransactionNature.VALEQUITY, this.validCashflowFifthSection);
    this.validationByTransaction.set(TransactionNature.VALLOAN, this.validCashflowFifthSection);
    this.validationByTransaction.set(TransactionNature.TANT, this.validCashflowSixthSection);
    this.validationByTransaction.set(TransactionNature.VARINT, this.validCashflowThirdSection);
  }

  public resetCashflowPropertyByTransaction(transactionNature: string, cashflow: Cashflow) {
    isNil(this.resetByTransaction.get(transactionNature))
      ? noop()
      : this.resetByTransaction.get(transactionNature)(cashflow);
  }

  public validCashflowByTransaction(transactionNature: string, cashflow: Cashflow): boolean {
    return isNil(this.validationByTransaction.get(transactionNature))
      ? this.defaultCashflowValidation(cashflow)
      : this.validationByTransaction.get(transactionNature)(cashflow);
  }

  resetCashflowFirstSection = (cashflow: Cashflow) => {
    cashflow.numberOfCB = 0;
    cashflow.balanceLoan = 0;
    cashflow.pricePerCB = 0;
  };

  resetCashflowSecondSection = (cashflow: Cashflow) => {
    cashflow.numberOfCB = 0;
    cashflow.balanceLoan = 0;
    cashflow.pricePerCB = 0;
    cashflow.averageCostPricePerShare = 0;
    cashflow.nominalValue = 0;
  };

  resetCashflowThirdSection = (cashflow: Cashflow) => {
    cashflow.numberOfCB = 0;
    cashflow.numberOfShares = 0;
    cashflow.pricePerCB = 0;
    cashflow.averageCostPricePerShare = 0;
    cashflow.nominalValue = 0;
    cashflow.pricePerShare = 0;
    cashflow.preMoneyValuation = 0;
    cashflow.postMoneyValuation = 0;
    cashflow.ebitdaMultiple = 0;
    cashflow.priceToBook = 0;
    cashflow.per = 0;
  };

  resetCashflowFourthSection = (cashflow: Cashflow) => {
    cashflow.numberOfCB = 0;
    cashflow.balanceLoan = 0;
    cashflow.pricePerCB = 0;
    cashflow.averageCostPricePerShare = 0;
    cashflow.nominalValue = 0;
    cashflow.preMoneyValuation = 0;
    cashflow.postMoneyValuation = 0;
    cashflow.ebitdaMultiple = 0;
    cashflow.priceToBook = 0;
    cashflow.per = 0;
  };

  resetCashflowFifthSection = (cashflow: Cashflow) => {
    cashflow.pricePerShare = 0;
    cashflow.averageCostPricePerShare = 0;
    cashflow.balanceLoan = 0;
    cashflow.numberOfShares = 0;
    cashflow.nominalValue = 0;
    cashflow.preMoneyValuation = 0;
    cashflow.postMoneyValuation = 0;
    cashflow.ebitdaMultiple = 0;
    cashflow.priceToBook = 0;
    cashflow.per = 0;
  };

  resetCashflowSixthSection = (cashflow: Cashflow) => {
    cashflow.pricePerShare = 0;
    cashflow.averageCostPricePerShare = 0;
    cashflow.numberOfCB = 0;
    cashflow.numberOfShares = 0;
    cashflow.nominalValue = 0;
    cashflow.balanceLoan = 0;
    cashflow.pricePerCB = 0;
    cashflow.preMoneyValuation = 0;
    cashflow.postMoneyValuation = 0;
    cashflow.ebitdaMultiple = 0;
    cashflow.priceToBook = 0;
    cashflow.per = 0;
  };

  resetCashflowSeventhSection = (cashflow: Cashflow) => {
    cashflow.pricePerShare = 0;
    cashflow.averageCostPricePerShare = 0;
    cashflow.numberOfCB = 0;
    cashflow.nominalValue = 0;
    cashflow.balanceLoan = 0;
    cashflow.pricePerCB = 0;
    cashflow.preMoneyValuation = 0;
    cashflow.postMoneyValuation = 0;
    cashflow.ebitdaMultiple = 0;
    cashflow.priceToBook = 0;
    cashflow.per = 0;
  };

  resetCashflowEighthSection = (cashflow: Cashflow) => {
    cashflow.pricePerShare = 0;
    cashflow.averageCostPricePerShare = 0;
    cashflow.numberOfCB = 0;
    cashflow.numberOfShares = 0;
    cashflow.nominalValue = 0;
    cashflow.pricePerCB = 0;
    cashflow.preMoneyValuation = 0;
    cashflow.postMoneyValuation = 0;
    cashflow.ebitdaMultiple = 0;
    cashflow.priceToBook = 0;
    cashflow.per = 0;
  };

  validCashflowFirstSection = (cashflow: Cashflow): boolean => {
    return (
      !isNil(cashflow.pricePerShare) &&
      !isNil(cashflow.averageCostPricePerShare) &&
      !isNil(cashflow.numberOfShares) &&
      !isNil(cashflow.nominalValue)
    );
  };

  validCashflowSecondSection = (cashflow: Cashflow): boolean => {
    return !isNil(cashflow.pricePerShare) && !isNil(cashflow.numberOfShares);
  };

  validCashflowThirdSection = (cashflow: Cashflow): boolean => {
    return !isNil(cashflow.balanceLoan);
  };

  validCashflowFourthSection = (cashflow: Cashflow): boolean => {
    return !isNil(cashflow.numberOfCB) && !isNil(cashflow.pricePerCB);
  };

  validCashflowFifthSection = (cashflow: Cashflow): boolean => {
    return !isNil(cashflow.numberOfCB);
  };

  validCashflowSixthSection = (cashflow: Cashflow): boolean => {
    return !isNil(cashflow.numberOfShares);
  };

  defaultCashflowValidation = (cashflow: Cashflow): boolean => {
    return (
      !isNil(cashflow.numberOfShares) &&
      !isNil(cashflow.pricePerShare) &&
      !isNil(cashflow.nominalValue) &&
      !isNil(cashflow.averageCostPricePerShare) &&
      !isNil(cashflow.balanceLoan) &&
      !isNil(cashflow.numberOfCB) &&
      !isNil(cashflow.pricePerCB)
    );
  };
}
