export class ParameterState {
  displayCashflowTypeDialog: boolean = false;
  referenceNameChecked: string;
  standardSubmitted: boolean = false;
  rateSubmitted: boolean = false;
  financialTypeSubmitted: boolean = false;
  temperatureSubmitted: boolean = false;
  cashflowTypeSubmitted: boolean = false;
  currencyRateSubmitted: boolean = false;
  completionIndicatorSubmitted: boolean = false;
  delegationGroupSubmitted: boolean = false;
  benefitNameSubmitted: boolean = false;
  emptyRate: boolean[] = [];
  investorCashflowTypeSubmitted: boolean;
  PositionFieldSubmitted: boolean;
  CashflowFieldSubmitted: boolean;
  investmentTypeDialogSubmitted: boolean;
  committeeDecisionDialogSubmitted: boolean;
  displayInvestorCashflowTypeDialog: boolean;
  displayPositionField:boolean;
  displayCashflowField:boolean;
  displayRateDialog: boolean;
  displayFinancialTypeDialog: boolean;
  displayTemperatureDialog: boolean;
  displayAddRateDialog: boolean;
  displayAddDialog: boolean;
  displayMeetingTypeDialog: boolean;
  meetingTypeSubmitted: boolean;
  completionIndicator: boolean;
  displayPayableAndReceivableDialog: boolean;
  receivableOrPayableTypeSubmitted;
  displayCurrencyConfigDialog: boolean;
  displayDefaultValueDialog: boolean;
  displayInvestmentTypeDialog: boolean;
  displayCommitteeDecisionDialog: boolean;
  displayActionPlanCategoryDialog: boolean;
  actionPlanCategorySubmitted: boolean;
  displayBidirectionalRelationDialog: boolean;
  displayProjectRegionsDialog: boolean;
  displayGrantBenefitNameDialog: boolean = false;
  displayKeyDateCompanyCategory: boolean;
  displaySubsidiaryParameterDialog: boolean;

  constructor() {}
}
