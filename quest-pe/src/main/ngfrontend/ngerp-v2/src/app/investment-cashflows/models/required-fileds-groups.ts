import { TransactionNature } from './transaction-nature.enum';
export class RequiredFieldsGroups {
  FIRST_GROUP: string[] = [
    TransactionNature.DISCONVLOAN,
    TransactionNature.INT,
    TransactionNature.BUYBOND,
    TransactionNature.SELLBOND,
    TransactionNature.REDBOND,
    TransactionNature.TANT,
    TransactionNature.FEENEG,
    TransactionNature.FEEPOS,
    TransactionNature.VARINT,
    TransactionNature.COUPON,
    TransactionNature.VALEQUITY,
    TransactionNature.VALLOAN,
  ];

  SECOND_GROUP: string[] = [
    TransactionNature.SELLSHARE,
    TransactionNature.RMBTSHARE,
    TransactionNature.DISCONVLOAN,
    TransactionNature.DIV,
    TransactionNature.INT,
    TransactionNature.ALLOTSHARERSV,
    TransactionNature.ALLOTSHARESPLIT,
    TransactionNature.CONV,
    TransactionNature.BUYBOND,
    TransactionNature.SELLBOND,
    TransactionNature.REDBOND,
    TransactionNature.TANT,
    TransactionNature.FEENEG,
    TransactionNature.FEEPOS,
    TransactionNature.VARINT,
    TransactionNature.COUPON,
    TransactionNature.VALEQUITY,
    TransactionNature.VALLOAN,
  ];

  THIRD_GROUP: string[] = [
    TransactionNature.RBTCONVLOAN,
    TransactionNature.BUYBOND,
    TransactionNature.SELLBOND,
    TransactionNature.REDBOND,
    TransactionNature.NONCONVPREM,
  ];

  FOURTH_GROUP: string[] = [
    TransactionNature.DISCONVLOAN,
    TransactionNature.INT,
    TransactionNature.BUYBOND,
    TransactionNature.SELLBOND,
    TransactionNature.REDBOND,
    TransactionNature.FEENEG,
    TransactionNature.FEEPOS,
    TransactionNature.VARINT,
    TransactionNature.COUPON,
    TransactionNature.VALEQUITY,
    TransactionNature.VALLOAN,
  ];

  FIFTH_GROUP: string[] = [
    TransactionNature.RBTCONVLOAN,
    TransactionNature.SUBSHARE,
    TransactionNature.BUYSHARE,
    TransactionNature.SUBPREFSHARE,
    TransactionNature.NONCONVPREM,
  ];

  SIXTH_GROUP: string[] = [
    TransactionNature.DISCONVLOAN,
    TransactionNature.RBTCONVLOAN,
    TransactionNature.INT,
    TransactionNature.VARINT,
    TransactionNature.NONCONVPREM,
  ];

  SEVENTH_GROUP: string[] = [
    TransactionNature.RBTCONVLOAN,
    TransactionNature.BUYBOND,
    TransactionNature.SELLBOND,
    TransactionNature.NONCONVPREM,
  ];

  EIGHTH_GROUP: string[] = [
    TransactionNature.DISCONVLOAN,
    TransactionNature.DIV,
    TransactionNature.INT,
    TransactionNature.ALLOTSHARERSV,
    TransactionNature.ALLOTSHARESPLIT,
    TransactionNature.CONV,
    TransactionNature.BUYBOND,
    TransactionNature.SELLBOND,
    TransactionNature.REDBOND,
    TransactionNature.TANT,
    TransactionNature.FEENEG,
    TransactionNature.FEEPOS,
    TransactionNature.VARINT,
    TransactionNature.COUPON,
    TransactionNature.VALEQUITY,
    TransactionNature.VALLOAN,
  ];

  EXIT_GROUP: string[] = [
    TransactionNature.SELLSHARE,
    TransactionNature.RMBTSHARE,
    TransactionNature.RBTCONVLOAN,
    TransactionNature.SELLBOND,
    TransactionNature.NONCONVPREM,
  ];

  VALUATION_GROUP: string[] = [TransactionNature.VALEQUITY, TransactionNature.VALLOAN];

  constructor() {}
}
