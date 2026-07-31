import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
} from '@angular/core';
import { SelectItem, TreeNode } from 'primeng/api';
import { isNil, isUndefined } from 'lodash';
import { InvestorCashflowType } from 'src/app/capital-calls-distributions/models/investor-cashflow-type';
import { InvestmentCashflowType } from '../../models/investment-cashflow-type';
import { InvestmentType } from '../../models/investment-type';
import { FinancialType } from 'src/app/financials/models/financial-type';
import { ParameterState } from '../../models/parameter-state';
import { MeetingCategory } from 'src/app/pipeline/models/meeting-category';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { ICApprovalInstrumentType } from '../../models/ic-approval-instrument-type';
import { firstValueFrom, noop } from 'rxjs';
import { ReceivableType } from '../../models/receivable-type';
import { CompanyKeyDateParameter, FundStatusParameter, NotificationStatusEnum, Parameter } from 'models-lib';
import { SearchService } from 'src/app/utils/services/search.service';
import { ParametersService } from '../../services/parameters.service';
import { DelegationParameter } from '../../models/delegationParameter';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { ActionPlanCategoryParameterDto } from '../../models/ActionPlanCategoryParameter';
import { OverlayPanel } from 'primeng/overlaypanel';
import { CommitteeDecisionParameter } from '../../models/committee-decision-parameter';
import { BidirectionalRelationParameterDto } from '../../models/BidirectionalRelationParameterDto';
import { GrantBenefitNameParameter } from '../../models/grant-benefit-name-parameter';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TranslateService } from '@ngx-translate/core';
import { ActionPlanCategoryEnum } from '../../enumerations/ActionPlanCategoryEnum';
import { InvestmentTypeEnum } from '../../enumerations/InvestmentTypeEnum';
import { SubsidiaryParameterDto } from '../../models/SubsidiaryParameterDto';
import { PositionFields } from 'src/app/investment-cashflows/models/PositionFields';
import { CashflowFields } from '../../../investment-cashflows/models/cashflow-fields';
import { CashflowFieldsService } from '../../../investment-cashflows/services/cashflow-fields.service';
import { ConstantNode, evaluate, parse } from 'mathjs';
import { display } from 'html2canvas/dist/types/css/property-descriptors/display';
import { PositionFieldsService } from '../../../investment-cashflows/services/position-fields.service';
import { CashflowListFieldConfiguration } from '../../../investment-cashflows/models/CashflowListFieldConfiguration';

@Component({
  selector: 'app-edit-node',
  templateUrl: './edit-node.component.html',
  styleUrls: ['./edit-node.component.css'],
})
export class EditNodeComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  entity: any;
  editedNode: any;
  isEditMode: boolean;
  state: ParameterState;
  cashflowFieldsList: CashflowFields[];
  cashflowFieldListFromTree: any[];
  transactionNatureListFromTree: any[];
  positionFieldListFromTree: any[];
  positionFieldsList: PositionFields[];
  parametersLabelMap: Map<string, string>;
  checkboxParameterMap: Record<string, any>;
  InvestorCashflowCategoryLabelMap: Map<string, string>;
  instruments: SelectItem[] = [];
  types: SelectItem[] = [];
  investorCfTypeTypes: SelectItem[] = [];
  investorCfCategories: SelectItem[] = [];
  investorCfRecallableValues: SelectItem[] = [];
  signs: SelectItem[] = [];
  configState: boolean[] = [];
  configSubmittedlist: boolean[] = [];

  editedCashflowType: any = {
    code: '',
    description: '',
    instrumentCategory: '',
    instrumentType: '',
    type: '',
    sign: '',
    investmentValueExpression: '',
    amountInFcyEquivalent: '',
  };
  referenceNameChecked: string;
  emptyRate: boolean[] = [];
  editedInvestorCashflowType: any = {
    code: '',
    description: '',
    type: '',
    sign: null,
    category: null,
    recallable: 'no',
    defaultRecallableValue: { label: 'Non Recallable', value: 'NON_RECALLABLE' },
  };
  editedPositionField: any = {
    label: '',
    key: '',
    type: 'AMOUNT',
  };
  editedCashflowField: any = {
    label: null,
    key: '',
    disabled: false,
    fieldType: null,
    formula: null,
    options: [],
    autoDerived: false,
    autoDerivedSourceField: null,
    autoDerivedSourcePositionField: null,
    autoDerivationMode: 'LAST_TRANSACTION_NATURE',
    cashflowSelectionCriteria: null,
    derivedFrom: 'CASHFLOW',
    autoDerivedTransactionNature: null,
    derivedValueFromTheSameInstrument: false,
    cashflowListFieldConfigurations: [],
    cashflowListFieldConfigurationsCopy: [],
    cashflowPositionFieldsLinks: [],
    principalField: false,
    invisible: false,
  };
  editedInvestmentType: any = {
    value: '',
    investmentType: null,
  };

  editedCommitteeDecision: any = {
    value: '',
    icon: { value: { response: 'null', comment: '' } },
    rejected: false,
  };
  responseIconList = {
    null: 'fa fa-question response-item',
    YES: 'fa fa-check response-item',
    NO: 'fa fa-times response-item',
    ONGOING: 'fa fa-refresh response-item',
    N_A: 'fa fa-ban response-item',
  };
  responseClassMap = {
    null: 'question',
    YES: 'check',
    NO: 'times',
    ONGOING: 'refresh',
    N_A: 'ban',
  };
  value = { response: 'null', comment: '' };

  pickedActionPlan: any;
  editedActionPlanCategory: any = {
    value: '',
    actionPlanCategoryEnum: null,
  };
  actionPlanCategoryParameters: any[] = [
    {
      label: 'ESG',
      value: ActionPlanCategoryEnum.ESG,
    },
    {
      label: 'Other',
      value: ActionPlanCategoryEnum.OTHER,
    },
  ];
  cashflowSelectionCriteriaList: any[] = [
    {
      label: this.translateService.instant('PARAMETERS.CASHFLOWFIELD.FIRST_TRANSACTION_NATURE_CASHFLOW'),
      value: 'FIRST_TRANSACTION_NATURE_CASHFLOW',
    },
    {
      label: this.translateService.instant('PARAMETERS.CASHFLOWFIELD.LAST_TRANSACTION_NATURE_CASHFLOW'),
      value: 'LAST_TRANSACTION_NATURE_CASHFLOW',
    },
  ];

  editedRate: any;
  editedFTValue: any;
  editedBenefitNameValue: any;
  FTReduced: any;
  editedTemperatureRank: any;
  editedTemperatureValue: any;
  dbCurrencies: any[];
  SavedNode: any;
  rateDate: Date;
  label: any;
  refCurrency: any;
  defaultCurrency: any;
  isModifiableCurrency: boolean = true;
  rejectedCommitteeDecision: boolean = false;
  attributesMap: Map<string, string> = new Map([
    ['Regions', 'name'],
    ['Sector', 'name'],
    ['Offices', 'officeName'],
    ['Currency List', 'name'],
    ['Document Category', 'name'],
    ['Project Regions', 'name'],
  ]);
  editedMTValue: any;
  meeting: any = { identified: false, inPortfolio: false, exited: false, dead: false };
  synonym: 'Other' | 'Planned' | 'Completed';
  editedCompletionIndicatorValue: string;
  editedReceivableOrPayableType: ReceivableType = new ReceivableType();
  checkboxParameterType: string;
  submittedCurrencyForm: boolean;
  submittedDelegationGroupForm: boolean;
  submittedBenefitNameForm: boolean;
  dealCurrencyConfig: any = {};
  delegationGroup: any = {};
  countryRelated: boolean;
  currencyName: any;
  editedParentType: any;
  isGroup1: boolean;
  isGroup2: boolean;
  noGroup: boolean;
  benefitName: string;
  companyKeyDatesCheckboxValues = {
    DEAL: true,
    INVESTOR: true,
    OTHER: true,
    GRANT: true,
  };
  investmentTypeParamaters: any[] = [
    {
      label: 'Initial Investment',
      value: InvestmentTypeEnum.INITIALINV,
    },
    {
      label: 'Co-Investment',
      value: InvestmentTypeEnum.COINV,
    },
    {
      label: 'Cross-Investment',
      value: InvestmentTypeEnum.CROSSINV,
    },
    {
      label: 'Follow-on Investment',
      value: InvestmentTypeEnum.FOLLOWONINV,
    },
  ];
  benefitNameTypeValue: string;

  bidirectionalRelation: { value: string; originalLink: string; reverseLink: string } = {
    value: '',
    originalLink: '',
    reverseLink: '',
  };
  subsidiaryParameter: { value: string; subsidiaryLink: string } = {
    value: '',
    subsidiaryLink: '',
  };

  reservedLabelAttributeByNodesName: Map<string, string[]> = new Map([
    ['COMPANY.OTHER_TYPE', ['Investment Fund', 'Management Company', 'Unspecified Type', 'SICAR']],
    ['COMPANY.DEAL_TYPE', ['Management Company', 'Investment Fund', 'Direct Investment Company']],
  ]);
  translatedData: any;
  instrumentTypes: SelectItem[] = [];
  cashflowFieldTypes = [
    { label: 'Multicurrency', value: 'MULTICURRENCY' },
    { label: 'Number', value: 'NUMBER' },
    { label: 'Date', value: 'DATE' },
    { label: 'Text', value: 'TEXT' },
    { label: 'Radio', value: 'RADIO' },
    { label: 'Dropdown', value: 'SEARCH' },
    { label: 'File', value: 'FILE' },
    { label: 'Cashflow List', value: 'CASHFLOW_LIST' },
  ];

  newOption: string;
  frenchOptionName: string;
  errMsg: string;

  currentTransactionTypeList: any[];
  transactionTypeFilter: any;
  displayLabel: string = '';

  hoveredRowIndex: number | null = null;
  cache: string;

  errFormulaMsg: string;
  displayFormula: string;
  displayInvestmentValueExpression: string;
  amountInFcyEquivalent: string;

  keyNotFound: boolean;
  keyNotFoundmsg = '';

  labelToKey = new Map<string, string>();
  labelToSafeLabel = new Map<string, string>();
  safeLabelToLabel = new Map<string, string>();
  safeLabelToKey = new Map<string, string>();
  keyToLabel = new Map<string, string>();
  keyToSafeLabel = new Map<string, string>();

  constructor(
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    public renderer: Renderer2,
    public elementRef: ElementRef,
    private globalMessageService: GlobalMessageService,
    private cd: ChangeDetectorRef,
    public featureToggleService: FeatureToggleService,
    public searchService: SearchService,
    public parameterService: ParametersService,
    private cashflowFieldsService: CashflowFieldsService,
    private positionFieldsService: PositionFieldsService,
  ) {
    super(sharedService);
    this.state = new ParameterState();
    this.parametersLabelMap = new Map([
      ['EQUITY', 'Equity'],
      ['DEBT', 'Debt'],
      ['INVESTMENT', 'Investment'],
      ['CURRENT_PROCEEDS', 'Current proceeds'],
      ['DISTRIBUTION', 'Distribution of Capital'],
      ['DISTRIBUTION_OF_CURRENT_PROCEEDS', 'Distribution of Current Proceeds'],
      ['DIVESTMENT', 'Divestment'],
      ['VALUATION', 'Valuation'],
      ['CAPITAL_CALL', 'Capital call'],
      ['RESIDUAL_VALUE', 'Residual value'],
      ['FEE', 'Fee'],
      ['OTHER', 'Other'],
      ['ACTION', 'Action'],
      ['LOAN', 'Loan'],
      ['OBLIGATION', 'Obligation'],
    ]);
    this.InvestorCashflowCategoryLabelMap = new Map([
      ['INVESTMENT', 'Investment'],
      ['MANAGEMENT_FEES', 'Management Fees'],
      ['ORG_EXP', 'Org. Exp'],
      ['OP_EXP', 'Op. Exp'],
      ['BROKEN_DEAL_COST', 'Broken Deal Cost'],
      ['VEHICLE_EXPENSES', 'Vehicle Expenses'],
      ['EQUIV_ADD_CONTRIBUTION', 'EQVAdd. Contribution'],
      ['EQUIV_ADD_PAYMENT', 'EQVAdd. Payment'],
      ['EXIT_PROCEEDS', 'Exit Proceeds'],
      ['EXCESS_CASH', 'Excess Cash'],
      ['RECYCLABLE_DIVESTMENT', 'Recyclable Divestment'],
      ['DIVIDENDS', 'Dividends'],
      ['INTEREST', 'Interest'],
    ]);

    this.checkboxParameterMap = {
      FinancialType: { label: 'Reduced', attribute: 'reduced', entity: new FinancialType() },
      IcApprovalInstrumentType: { label: 'Has Fcy', attribute: 'hasFcy', entity: new ICApprovalInstrumentType() },
      CompanyKeyDate: { label: 'Year', attribute: 'yearDate', entity: new CompanyKeyDateParameter() },
      DelegationParameter: {
        label: 'Regional Development Area',
        attribute: 'regionalDevelopmentArea',
        entity: new DelegationParameter(),
      },
      ProjectRegions: [
        { label: 'Group 1', attribute: 'group1', entity: new DelegationParameter() },
        { label: 'Group 2', attribute: 'group2', entity: new DelegationParameter() },
      ],
      FundStatusParameter: {
        label: 'Show Fund in Deal Snapshot',
        attribute: 'displayedInDealSnapshot',
        entity: new FundStatusParameter(),
      },
    };
    this.translateReservedLabelAttributes();
    this.translateService.get('PARAMETERS.MSG').subscribe((res) => {
      this.translatedData = res;
    });
  }

  private translateReservedLabelAttributes() {
    let translatedMap = new Map<string, string[]>();
    this.reservedLabelAttributeByNodesName.forEach((value, key) => {
      let translatedKey = '';
      this.translateService.get(key).subscribe((res) => (translatedKey = res));
      translatedMap.set(translatedKey, value);
    });
    this.reservedLabelAttributeByNodesName = translatedMap;
  }
  configSubmitted = false;

  async ngOnInit() {
    console.log(this.data);
    if (!isNil(this.data) && !this.data.readOnly) {
      this.initializeParameters();
      await this.getAllCashflowFields();
      await this.getAllPositionFields();
      await this.getCashflowFieldListFromTree();
      await this.getTransactionNatureListFromTree();
      this.getPositionFieldListFromTree();

      this.countryRelated = !!(
        (!isNil(this.data.node.parent.parent) && this.data.node.parent.parent.type == 'Country') ||
        this.data.node.node.parent.type == 'Country'
      );
      this.showEditSection(this.data.node);
    }
  }
  async getAllCashflowFields(): Promise<void> {
    try {
      const res = await this.cashflowFieldsService.getActiveCashflowFields().toPromise();
      this.cashflowFieldsList = res;
    } catch (error) {
      console.error(error);
    }
  }
  async getAllPositionFields(): Promise<void> {
    try {
      const res = await this.positionFieldsService.getAllPositionFields().toPromise();
      this.positionFieldsList = res;
      this.positionFieldsList = this.positionFieldsList.filter((positionField) => positionField.active);
    } catch (error) {
      console.error(error);
    }
  }

  initializeParameters() {
    this.isEditMode = this.data.isEditMode;
    this.dbCurrencies = this.data.currencies;
    this.initSignParameter();
    this.initInstrumentCategoryParameter();
    this.initTypeParameter();
    this.initInvestorCfCategoriesParameter();
    this.initInvestorCfTypeTypesParameter();
    this.initInvestorCfRecallableValuesParameter();
  }
  initSignParameter() {
    this.signs.push({ label: '-1', value: -1 }, { label: '0', value: 0 }, { label: '1', value: 1 });
  }
  initInstrumentCategoryParameter() {
    this.instruments.push({ label: 'Equity', value: 'EQUITY' }, { label: 'Debt', value: 'DEBT' });
  }
  initTypeParameter() {
    this.types.push(
      { label: 'Investment', value: 'INVESTMENT' },
      { label: 'Current proceeds', value: 'CURRENT_PROCEEDS' },
      { label: 'Divestment', value: 'DIVESTMENT' },
      { label: 'Valuation', value: 'VALUATION' },
      { label: 'Fee', value: 'FEE' },
      { label: 'Other', value: 'OTHER' },
    );
  }
  initInvestorCfTypeTypesParameter() {
    this.investorCfTypeTypes.push(
      { label: 'Distribution of Capital', value: 'DISTRIBUTION' },
      { label: 'Distribution of Current Proceeds', value: 'DISTRIBUTION_OF_CURRENT_PROCEEDS' },
      { label: 'Capital call', value: 'CAPITAL_CALL' },
      { label: 'Residual value', value: 'RESIDUAL_VALUE' },
    );
  }
  initInvestorCfCategoriesParameter() {
    this.investorCfCategories.push(
      { label: 'Investment', value: 'INVESTMENT' },
      { label: 'Management Fees', value: 'MANAGEMENT_FEES' },
      { label: 'Org. Exp', value: 'ORG_EXP' },
      { label: 'Op. Exp', value: 'OP_EXP' },
      { label: 'Broken Deal Cost', value: 'BROKEN_DEAL_COST' },
      { label: 'Vehicle Expenses', value: 'VEHICLE_EXPENSES' },
      { label: 'EQVAdd. Contribution', value: 'EQUIV_ADD_CONTRIBUTION' },
      { label: 'EQVAdd. Payment', value: 'EQUIV_ADD_PAYMENT' },
      { label: 'Exit Proceeds', value: 'EXIT_PROCEEDS' },
      { label: 'Excess Cash', value: 'EXCESS_CASH' },
      { label: 'Recyclable Divestment', value: 'RECYCLABLE_DIVESTMENT' },
      { label: 'Dividends', value: 'DIVIDENDS' },
      { label: 'Interest', value: 'INTEREST' },
    );
  }
  initInvestorCfRecallableValuesParameter() {
    this.investorCfRecallableValues.push(
      { label: 'Recallable', value: 'RECALLABLE' },
      { label: 'Non Recallable', value: 'NON_RECALLABLE' },
    );
  }

  initInstrumentTypesParameter() {
    if (this.editedCashflowType.instrumentCategory != null && this.editedCashflowType.instrumentCategory != '') {
      if (this.editedCashflowType.instrumentCategory.value == 'EQUITY') {
        this.instrumentTypes = [{ label: 'Action', value: 'ACTION' }];
      } else {
        this.instrumentTypes = [
          { label: 'Obligation', value: 'OBLIGATION' },
          { label: 'Loan', value: 'LOAN' },
        ];
      }
    }
  }

  showEditSection(node) {
    console.log(node);
    this.entity = this.isEditMode ? node.node.data.entity : null;
    this.editedNode = this.isEditMode ? node : null;
    if (node.parent != undefined && node.parent.parent != undefined && node.parent.parent.data.label == 'Forex Rates') {
      this.editRate(node);
    } else if (!this.isEditMode && node.node.data.label == 'Forex Rates') {
      this.addRate();
    } else if (node.node.data.label == 'Configuration') {
      this.editCurrencyConfig(node);
    } else if (node.parent.data.label == 'Financial Type' || node.node.data.label == 'Financial Type') {
      this.checkboxParameterType = 'FinancialType';
      this.editParameterWithCheckbox(node);
    } else if (
      (node.parent.data.labelKey == 'PARAMETERS.IC_APPROVAL_HEADER' && this.isEditMode) ||
      node.node.data.labelKey == 'PARAMETERS.IC_APPROVAL_HEADER'
    ) {
      this.checkboxParameterType = 'IcApprovalInstrumentType';
      this.editParameterWithCheckbox(node);
    } else if (
      node.parent.data.labelKey == 'DEAL.COMPANY_KEY_DATES' ||
      node.node.data.labelKey == 'DEAL.COMPANY_KEY_DATES'
    ) {
      this.checkboxParameterType = 'CompanyKeyDate';
      this.editParameterWithCheckbox(node);
      this.state.displayKeyDateCompanyCategory = true;
      this.getKeyDatesCategories(node.node.data.entity.enabledCompanyCategories);
    } else if (
      (!isNil(node.parent.parent) && node.parent.parent.type == 'Country') ||
      (node.node.parent.type == 'Country' && !this.isEditMode)
    ) {
      this.checkboxParameterType = 'DelegationParameter';
      this.editParameterWithCheckbox(node);
    } else if (node.parent.data.labelKey == 'Project Regions' && !this.isEditMode) {
      this.editProjectRegionsConfig();
    } else if (
      (node.parent.data.labelKey == 'FUND.FUND_STATUS' && this.isEditMode) ||
      node.node.data.labelKey == 'FUND.FUND_STATUS'
    ) {
      this.checkboxParameterType = 'FundStatusParameter';
      this.editParameterWithCheckbox(node);
    } else if (
      ['FUNDRAISING.FUNDRAISING_TEMP', 'DEAL.DEAL_TEMPERATURE', 'FILTER.SCENARIOS'].includes(
        node.parent.data.labelKey,
      ) ||
      ['FUNDRAISING.FUNDRAISING_TEMP', 'DEAL.DEAL_TEMPERATURE', 'FILTER.SCENARIOS'].includes(node.node.data.labelKey)
    ) {
      this.editTemperature(node);
    } else if (
      node.parent.data.label == 'Investment Cashflow Type' ||
      node.node.data.label == 'Investment Cashflow Type'
    ) {
      this.editInvestmentCashflow();
      this.initInstrumentTypesParameter();
    } else if (
      node.parent.data.labelKey == 'DEAL.INVESTMENT_TYPE' ||
      node.node.data.labelKey == 'DEAL.INVESTMENT_TYPE'
    ) {
      this.editInvestmentType();
    } else if (node.parent.data.label == 'Committee Decision' || node.node.data.label == 'Committee Decision') {
      this.editCommitteeDecision();
    } else if (
      node.parent.data.labelKey == 'ESG.ACTION_PLAN_CATEGORY' ||
      node.node.data.labelKey == 'ESG.ACTION_PLAN_CATEGORY'
    ) {
      this.editActionPlanCategory();
    } else if (
      node.parent.data.labelKey == 'TABLE.COMPLETION_INDICATOR' ||
      node.node.data.labelKey == 'TABLE.COMPLETION_INDICATOR'
    ) {
      this.editCompletionIndicator(node);
    } else if (node.parent.data.label == 'Investor Cashflow Type' || node.node.data.label == 'Investor Cashflow Type') {
      this.editInvestorCashflow(node);
    } else if (node.parent.data.label == 'Position Field' || node.node.data.label == 'Position Field') {
      this.editPositionField(node);
    } else if (node.parent.data.label == 'Cashflow Field' || node.node.data.label == 'Cashflow Field') {
      this.editCashflowField(node);
    } else if (
      (this.isEditMode && node.parent.data.labelKey == 'COMMITTEE.MEETING_TPE') ||
      (!this.isEditMode && node.node.data.labelKey) == 'COMMITTEE.MEETING_TPE'
    ) {
      this.editMeetingType(node);
    } else if (
      ['Receivable Type', 'Payable Type'].includes(node.parent.data.label) ||
      ['Receivable Type', 'Payable Type'].includes(node.node.data.label)
    ) {
      this.editReceivableOrPayableType(node);
    } else if (
      node.parent.data.labelKey == 'PARAMETERS.BIDIRECTIONAL_RELATIONS' ||
      node.node.data.labelKey == 'PARAMETERS.BIDIRECTIONAL_RELATIONS'
    ) {
      this.editBidirectionalRelation(node);
    } else if (
      node.parent.data.labelKey == 'USER_MANAGER.SUBSIDIARY' ||
      node.node.data.labelKey == 'USER_MANAGER.SUBSIDIARY'
    ) {
      this.editSubsidaryParameter(node);
    } else if (node.node.label == 'Benefit Name' && !this.isEditMode) {
      this.editBenefitNameConfig();
    } else {
      this.state.displayAddDialog = true;
      this.SavedNode = node;
    }
  }

  editReceivableOrPayableType(node) {
    if (this.isEditMode) {
      this.editedReceivableOrPayableType['type'] = isUndefined(node.node.data.entity['type'])
        ? new Parameter()
        : node.node.data.entity['type'];
      this.editedReceivableOrPayableType.correspondantCashflowType = node.node.data.entity.correspondantCashflowType;
      this.editedReceivableOrPayableType.correspondantInvestorCashflowType =
        node.node.data.entity.correspondantInvestorCashflowType;
      // this.editedInvestorCashflowType.description = node.node.data.entity.description;
      // this.editedInvestorCashflowType.sign = { value: this.entity.sign, label: this.entity.sign.toString() };
      // this.editedInvestorCashflowType.type = { label: this.parametersLabelMap.get(this.entity.type), value: this.entity.type };
      // this.editedInvestorCashflowType.category = { label: this.InvestorCashflowCategoryLabelMap.get(this.entity.category), value: this.entity.category };
    }
    this.state.displayPayableAndReceivableDialog = true;
  }

  isReservedLabelAttribute(nodeName: string, itemLabel: string): boolean {
    return (
      this.reservedLabelAttributeByNodesName.has(nodeName) &&
      this.reservedLabelAttributeByNodesName.get(nodeName).toString().toUpperCase().includes(itemLabel.toUpperCase())
    );
  }
  AddNode(invalidForm: boolean) {
    if (this.isReservedLabelAttribute(this.data.node.node.label, this.label)) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        this.translatedData.RESERVED_ATTRIBUTE,
      );
      return;
    }
    this.state.standardSubmitted = true;
    if (isNil(this.label) || this.label.length == 0) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    let labelAttribute = isUndefined(this.SavedNode.node.data.labelAttribute)
      ? this.getAttributeName(this.SavedNode.node.label)
      : this.SavedNode.node.data.labelAttribute;
    let item: TreeNode = {
      data: {
        entity: { sortRank: this.data.node.node.children ? this.data.node.node.children.length + 1 : 1 },
        label: this.label,
        editable: true,
        addable: this.canAdd(this.SavedNode),
        deletable: true,
        labelAttribute,
      },
      children: [],
    };
    item.data.entity[labelAttribute] = this.label;
    this.dataChangeEvent.emit(item);
    this.closeEvent.emit();
  }

  getAttributeName(label: string) {
    let attributeName = this.attributesMap.get(label);
    return isUndefined(attributeName) ? 'value' : attributeName;
  }

  canAdd(node: any): boolean {
    let aux: boolean = false;
    if (
      node.parent != undefined &&
      node.parent.data.label == 'Regions' &&
      node.parent.data.label == 'Project Regions'
    ) {
      aux = true;
    }
    if (node.parent != undefined) {
      let firstParent: any = node.parent;
      if (firstParent.data.label == 'Sector') {
        aux = true;
      } else if (firstParent.parent != undefined) {
        let secondParent: any = firstParent.parent;
        if (secondParent.data.label == 'Sector') {
          aux = true;
        }
      }
    }
    if (
      node.node.data.label == 'Regions' ||
      node.node.data.label == 'Sector' ||
      node.node.data.label == 'Meeting Type' ||
      node.node.data.label == 'Ic Approval Instrument Type' ||
      node.node.data.label == 'Project Regions'
    ) {
      aux = true;
    }
    let currNode1 = node;
    let k = 0;
    while (currNode1.parent != null) {
      currNode1 = currNode1.parent;
      k++;
      console.log(k);
      if (currNode1.data.label == 'Regions' && k < 4) {
        aux = true;
        break;
      }
    }

    let currNode2 = node;
    let x = 0;
    while (currNode2.parent != null) {
      currNode2 = currNode2.parent;
      x++;
      console.log(x);
      if (currNode2.data.label == 'Project Regions' && x < 1) {
        aux = true;
        break;
      }
    }

    if (
      node.node.data.label == 'Document Category' ||
      node.node.data.label == 'Work Category' ||
      node.node.data.label == 'Meeting Type'
    )
      aux = true;
    else {
      let currNode = node;
      while (currNode.parent != null) {
        currNode = currNode.parent;
        if (
          currNode.data.label == 'Document Category' ||
          currNode.data.label == 'Work Category' ||
          currNode.data.label == 'Meeting Type'
        ) {
          aux = true;
          break;
        }
      }
    }
    return aux;
  }

  addRate() {
    this.dbCurrencies.map((ccy) => {
      ccy.value = 0;
    });
    this.cd.detectChanges();
    this.state.displayAddRateDialog = true;
  }
  editCompletionIndicator(node: any) {
    this.editedCompletionIndicatorValue = this.isEditMode ? node.node.data.entity.value : '';
    this.synonym = this.isEditMode ? node.node.data.entity.synonym : null;
    if (isNil(this.synonym)) {
      this.synonym = 'Other';
    }
    this.state.completionIndicator = true;
  }
  editInvestmentCashflow() {
    if (this.isEditMode) {
      this.editedCashflowType = this.entity;
      this.editedCashflowType.sign = { value: this.entity.sign, label: this.entity.sign.toString() };
      this.editedCashflowType.type = { label: this.parametersLabelMap.get(this.entity.type), value: this.entity.type };
      this.editedCashflowType.instrumentCategory = {
        label: this.parametersLabelMap.get(this.entity.instrumentCategory),
        value: this.entity.instrumentCategory,
      };
      this.editedCashflowType.instrumentType = {
        label: this.parametersLabelMap.get(this.entity.instrumentType),
        value: this.entity.instrumentType,
      };
      if (this.editedCashflowType.investmentValueExpression) {
        this.displayInvestmentValueExpression = this.transformFormulaKeysToLabels(
          this.getFormulaWithSafeKeys(this.editedCashflowType.investmentValueExpression),
        );
      }
      if (this.editedCashflowType.amountInFcyEquivalent) {
        this.amountInFcyEquivalent = this.transformFormulaKeysToLabels(
          this.getFormulaWithSafeKeys(this.editedCashflowType.amountInFcyEquivalent),
        );
      }
    }
    this.state.displayCashflowTypeDialog = true;
  }

  editInvestmentType() {
    if (this.isEditMode) {
      this.editedInvestmentType = this.entity;
      console.log(
        this.investmentTypeParamaters.find((element) => element.value == this.editedInvestmentType.investmentType),
      );

      this.editedParentType = this.investmentTypeParamaters.find(
        (element) => element.value == this.editedInvestmentType.investmentType,
      );
    }
    this.state.displayInvestmentTypeDialog = true;
  }

  editCommitteeDecision() {
    if (this.isEditMode) {
      this.editedCommitteeDecision.value = this.entity.value;
      this.rejectedCommitteeDecision = this.entity.rejected;
      this.editedCommitteeDecision.icon = isNil(this.entity.icon.value)
        ? { value: { response: this.entity.icon, comment: '' } }
        : { value: { response: this.entity.icon.value, comment: '' } };
      this.value = this.editedCommitteeDecision.icon.value;
    }
    this.state.displayCommitteeDecisionDialog = true;
  }

  editActionPlanCategory() {
    if (this.isEditMode) {
      this.editedActionPlanCategory = this.entity;

      this.pickedActionPlan = this.actionPlanCategoryParameters.find(
        (element) => element.value == this.editedActionPlanCategory.actionPlanCategoryEnum,
      );
    }
    this.state.displayActionPlanCategoryDialog = true;
  }

  editBidirectionalRelation(node) {
    console.log(node);
    if (this.isEditMode) {
      this.bidirectionalRelation.value = node.node.data.entity.value;
      this.bidirectionalRelation.originalLink = node.node.data.entity.originalLink;
      this.bidirectionalRelation.reverseLink = node.node.data.entity.reverseLink;
    }
    this.state.displayBidirectionalRelationDialog = true;
  }
  editSubsidaryParameter(node) {
    console.log(node);
    if (this.isEditMode) {
      this.subsidiaryParameter.value = node.node.data.entity.value;
      this.subsidiaryParameter.subsidiaryLink = node.node.data.entity.subsidiaryLink;
    }
    this.state.displaySubsidiaryParameterDialog = true;
  }

  editTemperature(node: any) {
    this.editedTemperatureValue = this.isEditMode ? node.node.data.entity.value : '';
    this.editedTemperatureRank = this.isEditMode ? node.node.data.entity.rank : null;
    this.state.displayTemperatureDialog = true;
  }
  editParameterWithCheckbox(node: any) {
    console.log(node);
    this.editedFTValue = this.isEditMode
      ? this.countryRelated
        ? node.node.data.entity.name
        : node.node.data.entity.value
      : '';
    this.FTReduced = this.isEditMode
      ? node.node.data.entity[this.checkboxParameterMap[this.checkboxParameterType].attribute]
      : this.checkboxParameterType == 'IcApprovalInstrumentType';
    this.state.displayFinancialTypeDialog = true;
  }
  viewRevision() {
    console.log(this.data);
    if (
      this.data.entityName == 'CompanyKeyDate' ||
      this.data.entityName == 'InstrumentType' ||
      this.data.entityName == 'FinancialType'
    ) {
      this.state.displayFinancialTypeDialog = true;
      this.checkboxParameterType =
        this.data.entityName == 'CompanyKeyDate'
          ? 'CompanyKeyDate'
          : this.data.entityName == 'InstrumentType'
          ? 'IcApprovalInstrumentType'
          : 'FinancialType';
      this.editedFTValue = this.data.node.value;
      this.FTReduced = this.data.node.yearDate ? true : this.data.node.hasFcy ? true : !!this.data.node.reduced;
    } else if (this.data.entityName == 'CashflowType') {
      this.editedCashflowType = this.data.node;
      this.editedCashflowType.sign = { value: this.data.node.sign, label: this.data.node.sign.toString() };
      this.editedCashflowType.type = {
        label: this.parametersLabelMap.get(this.data.node.type),
        value: this.data.node.type,
      };
      this.editedCashflowType.instrumentCategory = {
        label: this.parametersLabelMap.get(this.data.node.instrumentCategory),
        value: this.data.node.instrumentCategory,
      };
      this.state.displayCashflowTypeDialog = true;
    } else if (this.data.entityName == 'MeetingCategory') {
      this.editedMTValue = this.data.node.label;
      this.meeting.identified = this.data.node.identified;
      this.meeting.inPortfolio = this.data.node.inPortfolio;
      this.meeting.exited = this.data.node.exited;
      this.meeting.dead = this.data.node.dead;
      this.state.displayMeetingTypeDialog = true;
    } else if (this.data.entityName == 'InvestorCashflowType') {
      this.state.displayInvestorCashflowTypeDialog = true;
      this.editedInvestorCashflowType.code = this.data.node.code;
      this.editedInvestorCashflowType.description = this.data.node.description;
      this.editedInvestorCashflowType.sign = { value: this.data.node.sign, label: this.data.node.sign.toString() };
      this.editedInvestorCashflowType.type = {
        label: this.parametersLabelMap.get(this.data.node.type),
        value: this.data.node.type,
      };
      this.editedInvestorCashflowType.category = {
        label: this.InvestorCashflowCategoryLabelMap.get(this.data.node.category),
        value: this.data.node.category,
      };
      this.editedInvestorCashflowType.recallable = this.data.node.recallable === true ? 'yes' : 'no';
      this.editedInvestorCashflowType.defaultRecallableValue = this.data.node.recallable
        ? this.investorCfRecallableValues.filter((opt) => opt.value == this.data.node.defaultRecallableValue)[0]
        : null;
    } else if (this.data.entityName == 'PayableType' || this.data.entityName == 'ReceivableType') {
      this.editedReceivableOrPayableType['type'] = this.data.node;
      this.editedReceivableOrPayableType.correspondantCashflowType = this.data.correspondantCashflowType;
      this.state.displayPayableAndReceivableDialog = true;
    } else if (this.data.entityName == 'Forex') {
      this.currencyName = this.data.node.currency.name;
      this.editedRate = this.data.node.rate;
      this.state.displayRateDialog = true;
      this.editedNode.node.data.entity = this.data.node;
    }
  }
  editInvestorCashflow(node) {
    if (this.isEditMode) {
      this.editedInvestorCashflowType.code = node.node.data.entity.code;
      this.editedInvestorCashflowType.description = node.node.data.entity.description;
      this.editedInvestorCashflowType.sign = { value: this.entity.sign, label: this.entity.sign.toString() };
      this.editedInvestorCashflowType.type = {
        label: this.parametersLabelMap.get(this.entity.type),
        value: this.entity.type,
      };
      this.editedInvestorCashflowType.category = {
        label: this.InvestorCashflowCategoryLabelMap.get(this.entity.category),
        value: this.entity.category,
      };
      this.editedInvestorCashflowType.recallable =
        typeof node.node.data.entity.recallable === 'boolean'
          ? node.node.data.entity.recallable
            ? 'yes'
            : 'no'
          : node.node.data.entity.recallable;
      this.editedInvestorCashflowType.defaultRecallableValue = this.editedInvestorCashflowType.recallable
        ? this.investorCfRecallableValues.filter((opt) => opt.value == node.node.data.entity.defaultRecallableValue)[0]
        : null;
    }
    this.state.displayInvestorCashflowTypeDialog = true;
  }
  editPositionField(node) {
    if (this.isEditMode) {
      this.editedPositionField.label = node.node.data.entity.label;
      this.editedPositionField.key = node.node.data.entity.labelKey;
      this.editedPositionField.type = node.node.data.entity.positionType;
    }
    this.state.displayPositionField = true;
  }
  editCashflowField(node) {
    if (this.isEditMode) {
      this.editedCashflowField.label = node.node.data.entity.label;
      this.editedCashflowField.key = node.node.data.entity.labelKey;
      const type = this.cashflowFieldTypes.find((type) => type.value === node.node.data.entity.fieldType);
      this.editedCashflowField.fieldType = type ? type.label : '';
      const cashflowSelectionCriteria = this.cashflowSelectionCriteriaList.find(
        (ele) => ele.value === node.node.data.entity.cashflowSelectionCriteria,
      );
      this.editedCashflowField.cashflowSelectionCriteria = cashflowSelectionCriteria;

      this.editedCashflowField.disabled = node.node.data.entity.disabled;
      this.editedCashflowField.principalField = node.node.data.entity.principalField;
      this.editedCashflowField.invisible = !node.node.data.entity.visible;
      this.editedCashflowField.autoDerived = node.node.data.entity.autoDerived;
      this.editedCashflowField.autoDerivedSourceField = node.node.data.entity.autoDerivedSourceField;
      if (!isNil(this.editedCashflowField.autoDerivedSourceField)) {
        this.editedCashflowField.autoDerivedSourceField = {
          ...this.editedCashflowField.autoDerivedSourceField,
          translatedLabel: this.translateService.instant(this.editedCashflowField.autoDerivedSourceField?.labelKey),
        };
      }
      this.editedCashflowField.autoDerivedSourcePositionField = node.node.data.entity.autoDerivedSourcePositionField;
      if (!isNil(this.editedCashflowField.autoDerivedSourcePositionField)) {
        this.editedCashflowField.autoDerivedSourcePositionField = {
          ...this.editedCashflowField.autoDerivedSourcePositionField,
          translatedLabel: this.translateService.instant(
            this.editedCashflowField.autoDerivedSourcePositionField?.labelKey,
          ),
        };
      }

      this.editedCashflowField.autoDerivationMode = node.node.data.entity.autoDerivationMode;
      this.editedCashflowField.derivedFrom = node.node.data.entity.derivedFrom;
      this.editedCashflowField.autoDerivedTransactionNature = node.node.data.entity.autoDerivedTransactionNature;
      this.editedCashflowField.cashflowListFieldConfigurations = this.replaceAllConfigKeysWithLabelsInDisplayLabel(
        node.node.data.entity.cashflowListFieldConfigurations,
      );
      this.editedCashflowField.cashflowListFieldConfigurationsCopy =
        this.editedCashflowField.cashflowListFieldConfigurations.map((config) => ({
          ...config,
        }));
      this.editedCashflowField.derivedValueFromTheSameInstrument =
        node.node.data.entity.derivedValueFromTheSameInstrument;

      this.editedCashflowField.autoDerivationSelectionField = node.node.data.entity.autoDerivationSelectionField;
      if (!isNil(this.editedCashflowField.autoDerivationSelectionField)) {
        this.editedCashflowField.autoDerivationSelectionField = {
          ...this.editedCashflowField.autoDerivationSelectionField,
          translatedLabel: this.translateService.instant(
            this.editedCashflowField.autoDerivationSelectionField?.labelKey,
          ),
        };
      }

      this.editedCashflowField.formula = node.node.data.entity.formula;
      if (this.editedCashflowField.formula) {
        this.displayFormula = this.transformFormulaKeysToLabels(
          this.getFormulaWithSafeKeys(this.editedCashflowField.formula),
        );
      }

      this.editedCashflowField.options = node.node.data.entity.options;
    }
    this.state.displayCashflowField = true;
  }

  editMeetingType(node: any) {
    this.editedMTValue = this.isEditMode ? node.node.data.entity.label : '';
    this.meeting.identified = this.isEditMode ? node.node.data.entity.identified : false;
    this.meeting.inPortfolio = this.isEditMode ? node.node.data.entity.inPortfolio : false;
    this.meeting.exited = this.isEditMode ? node.node.data.entity.exited : false;
    this.meeting.dead = this.isEditMode ? node.node.data.entity.dead : false;
    this.state.displayMeetingTypeDialog = true;
  }

  validSave() {
    return !isNil(this.rateDate) && !this.emptyRate.includes(true);
  }
  onClear(field: string) {
    switch (field) {
      case 'Instrument Category': {
        this.editedCashflowType.instrumentCategory = null;
        break;
      }
      case 'Cashflow Field Type': {
        this.editedCashflowField.fieldType = null;
        break;
      }
      case 'Type': {
        this.editedCashflowType['type'] = null;
        break;
      }
      case 'Sign': {
        this.editedCashflowType.sign = null;
        break;
      }
      case 'Category': {
        this.editedCashflowType.category = null;
        break;
      }
      case 'Investment Type': {
        this.editedCommitteeDecision = null;
        break;
      }
      case 'Committee Decision': {
        this.editedInvestmentType = null;
        break;
      }
      case 'Action Plan Category': {
        this.pickedActionPlan = null;
        break;
      }
      case 'Instrument Type': {
        this.editedCashflowType.instrumentType = null;
        break;
      }
    }
  }
  saveNewRate() {
    this.state.currencyRateSubmitted = true;
    if (!this.validSave()) {
      return;
    }
    let item: TreeNode = {
      data: {
        entity: { active: true },
        label: this.rateDate,
        addable: false,
        date: true,
        deletable: true,
        editable: false,
      },
      children: [],
    };
    this.dbCurrencies.map((currency) => {
      let ccy: TreeNode = { data: { entity: { active: true }, editable: true } };
      if (currency.value == null || currency.value == undefined) {
        ccy.data.entity.rate = 0;
        currency.value = 0;
      } else {
        ccy.data.entity.rate = currency.value;
      }
      ccy.label = `${currency.name} ${currency.value}`;
      ccy.data.label = `${currency.name} ${currency.value}`;
      ccy.data.entity.currency = currency;
      item.children.push(ccy);
    });
    this.dataChangeEvent.emit(item);
    this.closeEvent.emit();
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  saveRate() {
    this.state.rateSubmitted = true;
    if (isNil(this.editedRate)) {
      return;
    }
    this.editedNode.node.data.entity.rate = this.editedRate;
    this.editedNode.node.data.label = this.editedNode.node.label = `${this.currencyName} ${this.editedRate}`;
    this.state.displayRateDialog = false;
    this.dataChangeEvent.emit(this.editedNode);
    this.closeEvent.emit();
  }

  saveParameterWithCheckbox(form, invalidLabel: boolean) {
    this.state.financialTypeSubmitted = true;
    if (isNil(this.editedFTValue) || this.editedFTValue.length == 0) {
      return;
    }
    if (invalidLabel) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    let checkboxParameter: any;
    checkboxParameter = this.isEditMode
      ? this.editedNode.node.data.entity
      : this.checkboxParameterMap[this.checkboxParameterType].entity;
    checkboxParameter.value = this.editedFTValue;
    this.countryRelated ? (checkboxParameter.name = this.editedFTValue) : noop();
    checkboxParameter[this.checkboxParameterMap[this.checkboxParameterType].attribute] = this.FTReduced;
    if (this.state.displayKeyDateCompanyCategory) {
      this.addKeyDatesCategories(checkboxParameter);
    }
    if (this.isEditMode) {
      this.editedNode.node.data.entity = checkboxParameter;
      this.editedNode.node.data.label = this.editedNode.node.label = this.editedFTValue;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: this.checkboxParameterType == 'IcApprovalInstrumentType',
          deletable: true,
          labelAttribute: 'value',
        },
        children: [],
      };
      item.data.entity = checkboxParameter;
      item.data.entity.sortRank = this.data.node.node.children.length + 1;
      item.data.label = item.label = this.editedFTValue;

      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  saveCurrencyConfig() {
    this.submittedCurrencyForm = true;
    if (!this.isModifiableCurrency && isNil(this.defaultCurrency)) {
      return;
    }
    if (!isNil(this.defaultCurrency)) {
      this.defaultCurrency.defaultCurrency = true;
      this.editedNode.node.data.entity.defaultCurrency = this.defaultCurrency;
    }
    this.dealCurrencyConfig.editable = this.isModifiableCurrency;
    this.editedNode.node.data.dealCurrencyConfig = this.dealCurrencyConfig;
    this.refCurrency.reference = true;
    this.editedNode.node.data.entity.referenceCurrency = this.refCurrency;
    this.dataChangeEvent.emit(this.editedNode);
    this.submittedCurrencyForm = false;
    this.closeEvent.emit();
  }

  saveBenefitNameParameter(form) {
    console.log(form);
    this.submittedBenefitNameForm = true;
    let benefitNameParameter: GrantBenefitNameParameter = new GrantBenefitNameParameter();
    benefitNameParameter.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    benefitNameParameter.value = this.editedBenefitNameValue;
    benefitNameParameter.active = true;
    benefitNameParameter.type = this.benefitNameTypeValue;
    benefitNameParameter.sortRank = this.data.node.node.children.length + 1;

    if (this.isEditMode) {
      console.log(this.editedNode);
      // t his.editedNode.node.data.entity = checkboxParameter;
      // this.editedNode.node.data.label = this.editedNode.node.label = this.editedFTValue;
      // this.dataChangeEvent.emit(this.editedNode);
      // this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'value',
        },
      };
      item.data.label = item.label = this.editedBenefitNameValue;
      item.data.entity = benefitNameParameter;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
      console.log(item);
    }
    console.log(this.editedNode);
  }

  saveDelegationGroup(form) {
    console.log(form);
    this.submittedDelegationGroupForm = true;
    let delegationParameter: DelegationParameter = new DelegationParameter();
    delegationParameter.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    delegationParameter.value = this.editedFTValue.value;
    delegationParameter.name = this.editedFTValue;
    delegationParameter.active = true;
    delegationParameter.group1 = this.isGroup1 != undefined;
    delegationParameter.group2 = this.isGroup2 != undefined;
    delegationParameter.nogroup = this.noGroup != undefined;
    delegationParameter.sortRank = this.data.node.node.children.length + 1;

    if (this.isEditMode) {
      console.log(this.editedNode);
      // t his.editedNode.node.data.entity = checkboxParameter;
      // this.editedNode.node.data.label = this.editedNode.node.label = this.editedFTValue;
      // this.dataChangeEvent.emit(this.editedNode);
      // this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'value',
        },
      };
      item.data.label = item.label = this.editedFTValue;
      item.data.entity = delegationParameter;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
      console.log(item);
    }
    console.log(this.editedNode);
  }
  saveCompletionIndicator(form, invalidLabel: boolean) {
    this.state.completionIndicatorSubmitted = true;
    if (isNil(this.editedCompletionIndicatorValue) || this.editedCompletionIndicatorValue.length == 0) {
      return;
    }
    if (invalidLabel) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (this.isEditMode) {
      this.editedNode.node.data.entity.value = this.editedCompletionIndicatorValue;
      this.editedNode.node.data.label = this.editedCompletionIndicatorValue;
      this.editedNode.node.data.entity.synonym = this.synonym;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'value',
        },
        children: [],
      };
      item.data.entity.value = this.editedCompletionIndicatorValue;
      item.data.label = this.editedCompletionIndicatorValue;
      item.data.entity.synonym = this.synonym;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  saveTemperature(form, invalidLabel: boolean) {
    this.state.temperatureSubmitted = true;
    if (
      isNil(this.editedTemperatureValue) ||
      this.editedTemperatureValue.length == 0 ||
      isNil(this.editedTemperatureRank)
    ) {
      return;
    }
    if (invalidLabel) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (this.isEditMode) {
      this.editedNode.node.data.entity.value = this.editedTemperatureValue;
      this.editedNode.node.data.label = this.editedTemperatureValue;
      this.editedNode.node.data.entity.rank = this.editedTemperatureRank;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'value',
        },
        children: [],
      };
      item.data.entity.value = this.editedTemperatureValue;
      item.data.entity.rank = this.editedTemperatureRank;
      item.data.label = this.editedTemperatureValue;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }
  saveInvestmentType(invalidInvestmentType: boolean) {
    if (invalidInvestmentType) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Inputs may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.state.displayInvestmentTypeDialog = true;
    console.log(this.editedInvestmentType);

    if (isNil(this.editedInvestmentType.value) || isNil(this.editedParentType)) return;
    let investmentType: InvestmentType = new InvestmentType();
    investmentType.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    investmentType.value = this.editedInvestmentType.value;
    investmentType.investmentType = this.editedParentType.value;

    if (this.isEditMode) {
      this.editedNode.node.data.entity = investmentType;
      this.editedNode.node.data.label = this.editedInvestmentType.value;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'code',
        },
        children: [],
      };
      item.data.entity = investmentType;
      item.data.label = this.editedInvestmentType.value;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  saveCommitteeDecision(invalidCommitteeDecision: boolean) {
    if (invalidCommitteeDecision) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Inputs may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.state.displayCommitteeDecisionDialog = true;
    console.log(this.editedCommitteeDecision);

    if (isNil(this.editedCommitteeDecision.value) || isNil(this.editedCommitteeDecision.icon)) return;
    let committeeDecision: CommitteeDecisionParameter = new CommitteeDecisionParameter();
    committeeDecision.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    committeeDecision.value = this.editedCommitteeDecision.value;
    committeeDecision.icon = isNil(this.editedCommitteeDecision.icon.value.response)
      ? this.editedCommitteeDecision.icon.value
      : this.editedCommitteeDecision.icon.value.response;
    committeeDecision.rejected = this.rejectedCommitteeDecision;

    if (this.isEditMode) {
      this.editedNode.node.data.entity = committeeDecision;
      this.editedNode.node.data.label = this.editedCommitteeDecision.value;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      console.log(this.data);
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'code',
        },
        children: [],
      };
      item.data.entity = committeeDecision;
      item.data.label = this.editedCommitteeDecision.value;

      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  saveBidirectionalRelation(brLabel: boolean, ogLink: boolean, reversedLink: boolean) {
    if (brLabel && ogLink && reversedLink) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Inputs may contain code injection',
        'Code Injection',
      );
      return;
    }

    if (
      this.bidirectionalRelation.value == '' ||
      this.bidirectionalRelation.originalLink == '' ||
      this.bidirectionalRelation.reverseLink == ''
    ) {
      return;
    }

    let bidirectionalRelationToSave: BidirectionalRelationParameterDto = new BidirectionalRelationParameterDto();
    bidirectionalRelationToSave.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    bidirectionalRelationToSave.value = this.bidirectionalRelation.value;
    bidirectionalRelationToSave.originalLink = this.bidirectionalRelation.originalLink;
    bidirectionalRelationToSave.reverseLink = this.bidirectionalRelation.reverseLink;

    if (this.isEditMode) {
      this.editedNode.node.data.entity = bidirectionalRelationToSave;
      this.editedNode.node.data.label = this.bidirectionalRelation.value;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'code',
        },
        children: [],
      };
      item.data.entity = bidirectionalRelationToSave;
      item.data.label = this.bidirectionalRelation.value;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }
  saveSubsidiaryParameter(brLabel: boolean, ogLink: boolean, reversedLink: boolean) {
    if (brLabel && ogLink && reversedLink) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Inputs may contain code injection',
        'Code Injection',
      );
      return;
    }

    if (this.subsidiaryParameter.value == '' || this.subsidiaryParameter.subsidiaryLink == '') {
      return;
    }

    let subsidiaryParameterToSave: SubsidiaryParameterDto = new SubsidiaryParameterDto();
    subsidiaryParameterToSave.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    subsidiaryParameterToSave.value = this.subsidiaryParameter.value;
    subsidiaryParameterToSave.subsidiaryLink = this.subsidiaryParameter.subsidiaryLink;

    if (this.isEditMode) {
      this.editedNode.node.data.entity = subsidiaryParameterToSave;
      this.editedNode.node.data.label = this.subsidiaryParameter.value;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'code',
        },
        children: [],
      };
      item.data.entity = subsidiaryParameterToSave;
      item.data.label = this.subsidiaryParameter.value;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  saveActionPlanCategory(actionPlanCategoryInput: boolean) {
    if (actionPlanCategoryInput) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Inputs may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (
      !this.editedActionPlanCategory ||
      !this.editedActionPlanCategory.value ||
      this.editedActionPlanCategory.value == '' ||
      !this.pickedActionPlan ||
      !this.pickedActionPlan.value
    ) {
      return;
    }
    this.state.displayActionPlanCategoryDialog = true;

    if (isNil(this.editedActionPlanCategory.value) || isNil(this.pickedActionPlan)) return;
    let actionPlanCategory: ActionPlanCategoryParameterDto = new ActionPlanCategoryParameterDto();
    actionPlanCategory.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    actionPlanCategory.value = this.editedActionPlanCategory.value;
    actionPlanCategory.actionPlanCategoryEnum = this.pickedActionPlan.value;

    if (this.isEditMode) {
      this.editedNode.node.data.entity = actionPlanCategory;
      this.editedNode.node.data.label = this.editedActionPlanCategory.value;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'code',
        },
        children: [],
      };
      item.data.entity = actionPlanCategory;
      item.data.label = this.editedActionPlanCategory.value;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  saveCashflowType(invalidCashflow: boolean) {
    this.state.cashflowTypeSubmitted = true;
    this.keyNotFound = false;

    let formulaWithSafeLabels;
    if (!isNil(this.displayInvestmentValueExpression) && this.displayInvestmentValueExpression != '') {
      formulaWithSafeLabels = this.getFormulaWithSafeLabels(this.displayInvestmentValueExpression);
      if (this.isFormulaValid(this.displayInvestmentValueExpression)) {
        this.editedCashflowType.investmentValueExpression = this.transformFormulaLabelsToKeys(formulaWithSafeLabels);
      }
    } else {
      this.editedCashflowType.investmentValueExpression = '';
    }
    if (!isNil(this.amountInFcyEquivalent) && this.amountInFcyEquivalent != '') {
      formulaWithSafeLabels = this.getFormulaWithSafeLabels(this.amountInFcyEquivalent);
      if (this.isFormulaValid(this.amountInFcyEquivalent)) {
        this.editedCashflowType.amountInFcyEquivalent = this.transformFormulaLabelsToKeys(formulaWithSafeLabels);
      }
    } else {
      this.editedCashflowType.amountInFcyEquivalent = '';
    }
    if (this.isInvalidCashflow(invalidCashflow) || this.isCashflowTypeIncomplete()) {
      return;
    }
    const investmentCashflow = this.buildInvestmentCashflow();
    if (this.isEditMode) {
      this.updateExistingNode(investmentCashflow);
    } else {
      this.addNewNode(investmentCashflow);
    }
    this.closeEvent.emit();
  }

  private isInvalidCashflow(invalidCashflow: boolean): boolean {
    if (invalidCashflow) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return true;
    }
    return false;
  }

  private isCashflowTypeIncomplete(): boolean {
    return (
      isNil(this.editedCashflowType.code) ||
      isNil(this.editedCashflowType.description) ||
      this.editedCashflowType.code.length === 0 ||
      this.editedCashflowType.description.length === 0 ||
      isNil(this.editedCashflowType.instrumentCategory) ||
      isNil(this.editedCashflowType.type) ||
      isNil(this.editedCashflowType.sign) ||
      (!isNil(this.displayInvestmentValueExpression) &&
        this.displayInvestmentValueExpression != '' &&
        !this.isFormulaValid(this.displayInvestmentValueExpression)) ||
      (!isNil(this.displayInvestmentValueExpression) &&
        this.displayInvestmentValueExpression != '' &&
        this.keyNotFound) ||
      (!isNil(this.amountInFcyEquivalent) &&
        this.amountInFcyEquivalent != '' &&
        !this.isFormulaValid(this.amountInFcyEquivalent)) ||
      (!isNil(this.amountInFcyEquivalent) && this.amountInFcyEquivalent != '' && this.keyNotFound)
    );
  }

  private buildInvestmentCashflow(): InvestmentCashflowType {
    const investmentCashflow = new InvestmentCashflowType();

    investmentCashflow.code = this.editedCashflowType.code;
    investmentCashflow.description = this.editedCashflowType.description;
    investmentCashflow.instrumentCategory = this.editedCashflowType.instrumentCategory.value;
    investmentCashflow.instrumentType = this.editedCashflowType.instrumentType
      ? this.editedCashflowType.instrumentType.value
      : null;
    investmentCashflow.type = this.editedCashflowType.type.value;
    investmentCashflow.sign = this.editedCashflowType.sign.value;
    investmentCashflow.investmentValueExpression = this.editedCashflowType.investmentValueExpression;
    investmentCashflow.amountInFcyEquivalent = this.editedCashflowType.amountInFcyEquivalent;
    investmentCashflow.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    investmentCashflow.active = this.isEditMode ? this.editedNode.node.data.entity.active : true;
    investmentCashflow.sortRank = this.isEditMode
      ? this.editedNode.node.data.entity.sortRank
      : this.data.node.node.children.length + 1;
    return investmentCashflow;
  }

  private updateExistingNode(investmentCashflow: InvestmentCashflowType): void {
    this.editedNode.node.data.entity = investmentCashflow;
    this.editedNode.node.data.label = this.editedCashflowType.code;
    this.dataChangeEvent.emit(this.editedNode);
  }

  private addNewNode(investmentCashflow: InvestmentCashflowType): void {
    const item: TreeNode = {
      data: {
        entity: { sortRank: this.data.node.node.children.length + 1 },
        label: '',
        editable: true,
        addable: false,
        deletable: true,
        labelAttribute: 'code',
      },
      children: [],
    };
    item.data.entity = investmentCashflow;
    item.data.label = this.editedCashflowType.code;
    this.dataChangeEvent.emit(item);
  }
  isFormulaValid(formula: string): boolean {
    if (isNil(formula) || formula == '') {
      this.keyNotFound = true;
      return true;
    }
    let safeFormula = this.getFormulaWithSafeLabels(formula);

    try {
      const transformedFormula = this.transformFormulaLabelsToKeys(safeFormula);
      parse(transformedFormula);

      return true;
    } catch (err) {
      this.errFormulaMsg = err.message;
      return false;
    }
  }
  getFormulaWithSafeLabels(formula: string) {
    let safeFormula = formula;

    let labels = Array.from(this.labelToKey.keys());
    labels.sort((a, b) => b.length - a.length);

    labels.forEach((label) => {
      const safe = this.labelToSafeLabel.get(label);

      while (safeFormula.includes(label)) {
        safeFormula = safeFormula.replace(label, safe);
      }
    });

    return safeFormula;
  }
  getFormulaWithSafeKeys(formula: string) {
    let safeFormula = formula;

    let keys = Array.from(this.labelToKey.values());
    keys.sort((a, b) => b.length - a.length);

    keys.forEach((key) => {
      const safe = this.keyToSafeLabel.get(key);

      while (safeFormula.includes(key)) {
        safeFormula = safeFormula.replace(key, safe);
      }
    });

    return safeFormula;
  }
  saveCashflowField(invalidCashflowField: boolean) {
    this.state.CashflowFieldSubmitted = true;
    this.keyNotFound = false;

    if (invalidCashflowField) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    let formulaWithSafeLabels;
    if (!isNil(this.displayFormula) && this.displayFormula != '') {
      formulaWithSafeLabels = this.getFormulaWithSafeLabels(this.displayFormula);
      if (this.isFormulaValid(this.displayFormula)) {
        this.editedCashflowField.formula = this.transformFormulaLabelsToKeys(formulaWithSafeLabels);
      }
    } else {
      this.editedCashflowField.formula = '';
    }

    if (
      isNil(this.editedCashflowField.label) ||
      this.editedCashflowField.label == '' ||
      isNil(this.editedCashflowField.key) ||
      this.editedCashflowField.key == '' ||
      isNil(this.editedCashflowField.fieldType) ||
      this.editedCashflowField.fieldType == '' ||
      (!isNil(this.displayFormula) && this.displayFormula != '' && !this.isFormulaValid(this.displayFormula)) ||
      (!isNil(this.displayFormula) && this.displayFormula != '' && this.keyNotFound) ||
      (this.editedCashflowField.fieldType == 'Radio' && this.editedCashflowField.options.length == 0) ||
      (this.editedCashflowField.fieldType == 'Cashflow List' &&
        this.editedCashflowField.cashflowListFieldConfigurations.length == 0) ||
      this.cashflowLabelAlreadyExists(this.editedCashflowField.label) ||
      this.cashflowLabelKeyAlreadyExists(this.editedCashflowField.key) ||
      !this.isValidKey(this.editedCashflowField.key)
    ) {
      return;
    }

    if (this.editedCashflowField.autoDerived) {
      if (this.editedCashflowField.derivedFrom == 'CASHFLOW') {
        if (this.editedCashflowField.autoDerivedSourceField == null) return;
        if (this.editedCashflowField.autoDerivationMode == 'LAST_TRANSACTION_NATURE') {
          if (
            this.editedCashflowField.autoDerivedTransactionNature == null ||
            this.editedCashflowField.cashflowSelectionCriteria == null
          )
            return;
        }
        if (this.editedCashflowField.autoDerivationMode == 'EXPLICIT_SELECTION') {
          if (this.editedCashflowField.autoDerivationSelectionField == null) return;
        }
      } else if (this.editedCashflowField.derivedFrom == 'POSITION_BEFORE') {
        if (this.editedCashflowField.autoDerivedSourcePositionField == null) return;
      }
    }

    let cashflowField: CashflowFields = new CashflowFields();
    cashflowField.label = this.editedCashflowField.label;
    cashflowField.labelKey = this.editedCashflowField.key;
    const type = this.cashflowFieldTypes.find((type) => type.label === this.editedCashflowField.fieldType);
    cashflowField.fieldType = type ? type.value : '';
    const cashflowSelectionCriteria = this.cashflowSelectionCriteriaList.find(
      (ele) => ele.label === this.editedCashflowField.cashflowSelectionCriteria?.label,
    );
    cashflowField.cashflowSelectionCriteria = cashflowSelectionCriteria ? cashflowSelectionCriteria.value : null;
    cashflowField.disabled = this.editedCashflowField.disabled;
    cashflowField.principalField = this.editedCashflowField.principalField;
    cashflowField.visible = !this.editedCashflowField.invisible;
    cashflowField.autoDerived = this.editedCashflowField.autoDerived;
    cashflowField.formula = this.editedCashflowField.formula;
    cashflowField.options = this.editedCashflowField.options;
    cashflowField.autoDerivationMode =
      this.editedCashflowField.derivedFrom == 'CASHFLOW' ? this.editedCashflowField.autoDerivationMode : null;
    cashflowField.derivedFrom = this.editedCashflowField.derivedFrom;
    cashflowField.autoDerivedSourceField = this.editedCashflowField.autoDerivedSourceField;
    cashflowField.autoDerivedSourcePositionField = this.editedCashflowField.autoDerivedSourcePositionField;
    cashflowField.autoDerivedTransactionNature = this.editedCashflowField.autoDerivedTransactionNature;
    cashflowField.cashflowListFieldConfigurations = this.replaceAllConfigLabelsWithKeysInDisplayLabel(
      this.editedCashflowField.cashflowListFieldConfigurations,
    );
    cashflowField.derivedValueFromTheSameInstrument = this.editedCashflowField.derivedValueFromTheSameInstrument;
    cashflowField.autoDerivationSelectionField = this.editedCashflowField.autoDerivationSelectionField;
    cashflowField.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    cashflowField.active = this.isEditMode ? this.editedNode.node.data.entity.active : true;
    cashflowField.sortRank = this.isEditMode
      ? this.editedNode.node.data.entity.sortRank
      : this.data.node.node.children.length + 1;
    if (this.isEditMode) {
      cashflowField.cashflowPositionFieldsLinks = this.editedNode.node.data.entity.cashflowPositionFieldsLinks;
      this.editedNode.node.data.entity = cashflowField;
      this.editedNode.node.data.label = this.editedCashflowField.label;

      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'label',
        },
        children: [],
      };
      item.data.entity = cashflowField;
      item.data.label = this.editedCashflowField.label;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }
  savePositionField(invalidPositionField: boolean) {
    this.state.PositionFieldSubmitted = true;
    if (invalidPositionField) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (
      isNil(this.editedPositionField.label) ||
      this.editedPositionField.label == '' ||
      isNil(this.editedPositionField.key) ||
      this.editedPositionField.key == '' ||
      isNil(this.editedPositionField.type) ||
      this.editedPositionField.type == '' ||
      !this.isValidKey(this.editedPositionField.key) ||
      this.positionLabelAlreadyExists(this.editedPositionField.label) ||
      this.positionLabelKeyAlreadyExists(this.editedPositionField.key)
    ) {
      return;
    }

    let positionField: PositionFields = new PositionFields();
    positionField.label = this.editedPositionField.label;
    positionField.labelKey = this.editedPositionField.key;
    positionField.positionType = this.editedPositionField.type;
    positionField.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    positionField.active = this.isEditMode ? this.editedNode.node.data.entity.active : true;
    positionField.sortRank = this.isEditMode
      ? this.editedNode.node.data.entity.sortRank
      : this.data.node.node.children.length + 1;
    if (this.isEditMode) {
      positionField.positionLinks = this.editedNode.node.data.entity.positionLinks;
      this.editedNode.node.data.entity = positionField;
      this.editedNode.node.data.label = this.editedPositionField.label;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'label',
        },
        children: [],
      };
      item.data.entity = positionField;
      item.data.label = this.editedPositionField.label;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }
  saveInvestorCashflowType(invalidCashflow: boolean) {
    this.state.investorCashflowTypeSubmitted = true;
    if (invalidCashflow) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (
      isNil(this.editedInvestorCashflowType.code) ||
      isNil(this.editedInvestorCashflowType.description) ||
      this.editedInvestorCashflowType.code.length == 0 ||
      this.editedInvestorCashflowType.description.length == 0 ||
      isNil(this.editedInvestorCashflowType.sign) ||
      isNil(this.editedInvestorCashflowType.category) ||
      this.editedInvestorCashflowType.isRecallable == 'yes'
        ? isNil(this.editedInvestorCashflowType.defaultRecallableValue)
        : false
    ) {
      return;
    }
    let invCashflowType: InvestorCashflowType = new InvestorCashflowType();
    invCashflowType.code = this.editedInvestorCashflowType.code;
    invCashflowType.description = this.editedInvestorCashflowType.description;
    invCashflowType.type = this.editedInvestorCashflowType.type.value;
    invCashflowType.sign = this.editedInvestorCashflowType.sign.value;
    invCashflowType.recallable = this.editedInvestorCashflowType.recallable == 'yes';
    invCashflowType.defaultRecallableValue = invCashflowType.recallable
      ? this.editedInvestorCashflowType.defaultRecallableValue.value
      : null;
    invCashflowType.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    invCashflowType.active = this.isEditMode ? this.editedNode.node.data.entity.active : true;
    invCashflowType.sortRank = this.isEditMode
      ? this.editedNode.node.data.entity.sortRank
      : this.data.node.node.children.length + 1;
    invCashflowType.category = this.editedInvestorCashflowType.category.value;
    if (this.isEditMode) {
      this.editedNode.node.data.entity = invCashflowType;
      this.editedNode.node.data.label = this.editedInvestorCashflowType.code;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'code',
        },
        children: [],
      };
      item.data.entity = invCashflowType;
      item.data.label = this.editedInvestorCashflowType.code;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  saveMeetingType(form, invalidLabel: boolean) {
    this.state.meetingTypeSubmitted = true;
    if (isNil(this.editedMTValue) || this.editedMTValue.length == 0) {
      return;
    }
    if (invalidLabel) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    let meetingType: MeetingCategory = new MeetingCategory();
    meetingType.label = this.editedMTValue;
    meetingType.identified = this.meeting.identified;
    meetingType.inPortfolio = this.meeting.inPortfolio;
    meetingType.exited = this.meeting.exited;
    meetingType.dead = this.meeting.dead;
    meetingType.id = this.isEditMode ? this.editedNode.node.data.entity.id : null;
    if (this.isEditMode) {
      meetingType.meetingTypes = [...this.editedNode.node.data.entity.meetingTypes];
      this.editedNode.node.data.entity = meetingType;
      this.editedNode.node.data.label = this.editedNode.node.label = this.editedMTValue;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: true,
          deletable: true,
          labelAttribute: 'label',
        },
        children: [],
      };
      item.data.entity = meetingType;
      item.data.label = item.label = this.editedMTValue;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  editRate(node) {
    this.currencyName = node.node.data.entity.currency.name;
    this.editedRate = node.node.data.entity.rate;
    this.state.displayRateDialog = true;
  }

  editCurrencyConfig(node) {
    this.parameterService.getFieldsConfigurationByKey('DEAL_CURRENCY').subscribe((res) => {
      this.dealCurrencyConfig = isNil(res) ? { key: 'DEAL_CURRENCY', editable: true } : res;
      this.isModifiableCurrency = this.dealCurrencyConfig.editable;
    });
    this.refCurrency = node.node.data.entity.referenceCurrency;
    if (!isNil(node.node.data.entity.defaultCurrency)) {
      this.defaultCurrency = node.node.data.entity.defaultCurrency;
    }
    this.state.displayCurrencyConfigDialog = true;
  }

  saveReceivableOrPayableType(invalidType: boolean) {
    this.state.receivableOrPayableTypeSubmitted = true;
    if (invalidType) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Type may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (
      isNil(this.editedReceivableOrPayableType['type'].value) ||
      this.editedReceivableOrPayableType['type'].value.length == 0
    ) {
      return;
    }
    if (this.isEditMode) {
      this.editedNode.node.data.entity = this.editedReceivableOrPayableType;
      this.editedNode.node.data.label = this.editedReceivableOrPayableType['type'].value;
      this.dataChangeEvent.emit(this.editedNode);
      this.closeEvent.emit();
    } else {
      let item: TreeNode = {
        data: {
          entity: { sortRank: this.data.node.node.children.length + 1 },
          label: '',
          editable: true,
          addable: false,
          deletable: true,
          labelAttribute: 'type',
        },
        children: [],
      };
      item.data.entity.value = this.editedReceivableOrPayableType['type'];
      item.data.entity = this.editedReceivableOrPayableType;
      item.data.label = this.editedReceivableOrPayableType['type'].value;
      this.dataChangeEvent.emit(item);
      this.closeEvent.emit();
    }
  }

  changeIsRejectedValue() {
    this.editedCommitteeDecision.rejected = !this.editedCommitteeDecision.rejected;
  }
  showResponse(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  responseResult(response: string, overlaypanel?: OverlayPanel) {
    overlaypanel.hide();
    this.value.response = response;
    this.editedCommitteeDecision.icon.value = response;
  }
  cancel() {
    this.closeEvent.emit();
  }

  private editProjectRegionsConfig() {
    this.state.displayProjectRegionsDialog = true;
  }

  private editBenefitNameConfig() {
    this.state.displayGrantBenefitNameDialog = true;
  }

  addKeyDatesCategories(entity: any) {
    let keyDates: string[] = [];
    Object.keys(this.companyKeyDatesCheckboxValues).forEach((key) => {
      if (this.companyKeyDatesCheckboxValues[key] === true) {
        keyDates.push(key.toString());
      }
    });
    entity.enabledCompanyCategories = keyDates;
  }

  getKeyDatesCategories(categories: string[]) {
    if (this.isEditMode) {
      Object.keys(this.companyKeyDatesCheckboxValues).forEach((key) => {
        if (!categories.includes(key.toString())) this.companyKeyDatesCheckboxValues[key] = false;
      });
    }
  }

  updateInstrumentTypes() {
    this.editedCashflowType.instrumentType = null;
    if (this.editedCashflowType.instrumentCategory != null) {
      if (this.editedCashflowType.instrumentCategory.value == 'EQUITY') {
        this.instrumentTypes = [{ label: 'Action', value: 'ACTION' }];
      } else {
        this.instrumentTypes = [
          { label: 'Obligation', value: 'OBLIGATION' },
          { label: 'Loan', value: 'LOAN' },
        ];
      }
    }
  }

  getChoiceLabel(choice: any) {
    return choice;
  }
  getChoiceForDisplayLabel(choice: any) {
    return `\${${choice}}`;
  }

  getPositionFieldListFromTree() {
    this.positionFieldListFromTree = [];

    let tree = this.data.tree;
    let positionSubTree = tree.filter((node) => node?.label == 'Position');
    if (positionSubTree.length > 0) {
      let positionFieldSubTree = positionSubTree[0].children.filter((node) => node?.label == 'Position Field');
      if (positionFieldSubTree.length > 0) {
        this.positionFieldListFromTree = positionFieldSubTree[0].children.map((node) => {
          return node.data.entity;
        });
      }
    }
    this.positionFieldListFromTree = this.positionFieldListFromTree.map((item) => ({
      ...item,
      translatedLabel: item.labelKey != null ? this.translateService.instant(item.labelKey) : '',
    }));
  }
  async getTransactionNatureListFromTree() {
    this.transactionNatureListFromTree = [];

    let tree = this.data.tree;
    let cashflowSubTree = tree.filter((node) => node?.label == 'Cashflow');
    if (cashflowSubTree.length > 0) {
      let cashflowFieldSubTree = cashflowSubTree[0].children.filter(
        (node) => node?.label == 'Investment Cashflow Type',
      );
      if (cashflowFieldSubTree.length > 0) {
        this.transactionNatureListFromTree = cashflowFieldSubTree[0].children.map((node) => {
          return node.data.entity;
        });
      }
    }
  }
  async getCashflowFieldListFromTree() {
    this.cashflowFieldListFromTree = [];

    let tree = this.data.tree;
    let cashflowSubTree = tree.filter((node) => node?.label == 'Cashflow');
    if (cashflowSubTree.length > 0) {
      let cashflowFieldSubTree = cashflowSubTree[0].children.filter((node) => node?.label == 'Cashflow Field');
      if (cashflowFieldSubTree.length > 0) {
        this.cashflowFieldListFromTree = cashflowFieldSubTree[0].children.map((node) => {
          return node.data.entity;
        });
      }
    }
    let index = 0;
    for (const cashflowField of this.cashflowFieldListFromTree) {
      index++;
      const key = cashflowField.labelKey;
      if (key != null) {
        const label = await this.translateService.get(key).toPromise();
        const safeLabel = `__L${index}__`;

        this.labelToKey.set(label, key);
        this.labelToSafeLabel.set(label, safeLabel);
        this.safeLabelToLabel.set(safeLabel, label);
        this.safeLabelToKey.set(safeLabel, key);
        this.keyToLabel.set(key, label);
        this.keyToSafeLabel.set(key, safeLabel);
      }
    }
    this.cashflowFieldListFromTree = this.cashflowFieldListFromTree.map((item) => ({
      ...item,
      translatedLabel: item.labelKey != null ? this.translateService.instant(item.labelKey) : '',
    }));
    console.log(this.cashflowFieldListFromTree);
  }

  findChoices(searchText: string) {
    let filtredCashflowFieldsList;
    let filtredCashflowFieldsListLabels;
    if (this.editedCashflowField.fieldType == 'Date') {
      filtredCashflowFieldsList = this.cashflowFieldListFromTree.filter((field) => field.fieldType == 'DATE');
    } else if (
      this.editedCashflowField.fieldType == 'Number' ||
      this.editedCashflowField.fieldType == 'Multicurrency'
    ) {
      filtredCashflowFieldsList = this.cashflowFieldListFromTree.filter(
        (field) => field.fieldType == 'MULTICURRENCY' || field.fieldType == 'NUMBER',
      );
    }
    filtredCashflowFieldsList = filtredCashflowFieldsList.filter((item) =>
      item.label.toLowerCase().includes(searchText.toLowerCase()),
    );
    filtredCashflowFieldsListLabels = filtredCashflowFieldsList.map((item) => {
      return item.labelKey;
    });
    return filtredCashflowFieldsListLabels;
  }
  findChoicesDisplayLabel(searchText: string) {
    let cashflowKeys: string[] = [];

    this.cashflowFieldListFromTree.forEach((item) => {
      cashflowKeys.push(item.labelKey);
    });
    cashflowKeys = cashflowKeys.filter((key) => {
      let label = this.translateService.instant(key);
      return label.toLowerCase().includes(searchText.toLowerCase());
    });

    return cashflowKeys;
  }
  findChoicesInvestmentType(searchText: string) {
    let filtredCashflowFieldsList;
    let filtredCashflowFieldsListLabels;

    filtredCashflowFieldsList = this.cashflowFieldListFromTree.filter((field) => {
      return field.fieldType == 'MULTICURRENCY' || field.fieldType == 'NUMBER';
    });

    filtredCashflowFieldsList = filtredCashflowFieldsList.filter((item) =>
      item.label.toLowerCase().includes(searchText.toLowerCase()),
    );
    filtredCashflowFieldsListLabels = filtredCashflowFieldsList.map((item) => {
      return item.labelKey;
    });
    return filtredCashflowFieldsListLabels;
  }

  addOption() {
    if (this.newOption != '' && this.frenchOptionName != '') {
      this.editedCashflowField.options.push({
        id: null,
        optionName: this.newOption,
        order: this.editedCashflowField.options.length,
        frenchOptionName: this.frenchOptionName,
      });
      this.errMsg = '';
      this.newOption = '';
      this.frenchOptionName = '';
    }
  }
  addConfig() {
    this.configSubmitted = true;
    if (
      this.currentTransactionTypeList != null &&
      this.currentTransactionTypeList.length > 0 &&
      this.transactionTypeFilter != null &&
      this.displayLabel != ''
    ) {
      this.editedCashflowField.cashflowListFieldConfigurationsCopy.push({
        id: null,
        currentTransactionTypeList: this.currentTransactionTypeList,
        transactionTypeFilter: this.transactionTypeFilter,
        displayLabel: this.displayLabel,
      });
      this.editedCashflowField.cashflowListFieldConfigurations.push({
        id: null,
        currentTransactionTypeList: this.currentTransactionTypeList,
        transactionTypeFilter: this.transactionTypeFilter,
        displayLabel: this.displayLabel,
      });
      this.displayLabel = '';
      this.currentTransactionTypeList = [];
      this.transactionTypeFilter = null;
      this.configSubmitted = false;
    }
  }
  updateconfig(i) {
    this.configSubmittedlist[i] = true;
    if (
      this.editedCashflowField?.cashflowListFieldConfigurationsCopy[i]?.currentTransactionTypeList != null &&
      this.editedCashflowField?.cashflowListFieldConfigurationsCopy[i]?.currentTransactionTypeList.length > 0 &&
      this.editedCashflowField?.cashflowListFieldConfigurationsCopy[i]?.transactionTypeFilter != null &&
      this.editedCashflowField?.cashflowListFieldConfigurationsCopy[i]?.displayLabel != ''
    ) {
      this.configState[i] = false;
      this.editedCashflowField.cashflowListFieldConfigurations[i] = {
        ...this.editedCashflowField.cashflowListFieldConfigurationsCopy[i],
      };
      this.configSubmittedlist[i] = false;
    }
  }
  cancelUpdate(i) {
    this.configState[i] = false;
    this.configSubmittedlist[i] = false;

    this.editedCashflowField.cashflowListFieldConfigurationsCopy[i] = {
      ...this.editedCashflowField.cashflowListFieldConfigurations[i],
    };
  }

  showPositionButton(index: number) {
    this.hoveredRowIndex = index;
  }

  hidePositionButton() {
    this.hoveredRowIndex = null;
  }

  delete(index) {
    this.editedCashflowField.options.splice(index, 1);
  }
  openupdate(i) {
    this.configState[i] = true;
  }

  deleteconfig(index) {
    this.editedCashflowField.cashflowListFieldConfigurations.splice(index, 1);
    this.editedCashflowField.cashflowListFieldConfigurationsCopy.splice(index, 1);
  }

  moveUp(index: number) {
    if (index > 0) {
      [this.editedCashflowField.options[index], this.editedCashflowField.options[index - 1]] = [
        this.editedCashflowField.options[index - 1],
        this.editedCashflowField.options[index],
      ];
      this.updateOrders();
    }
  }

  moveDown(index: number) {
    if (index < this.editedCashflowField.options.length - 1) {
      [this.editedCashflowField.options[index], this.editedCashflowField.options[index + 1]] = [
        this.editedCashflowField.options[index + 1],
        this.editedCashflowField.options[index],
      ];
      this.updateOrders();
    }
  }

  updateOrders() {
    this.editedCashflowField.options.forEach((option, index) => {
      option.order = index;
    });
  }

  updateCache(val, index) {
    this.cache = val;
    if (val == '') this.delete(index);
  }

  updateValue(index, lang: string) {
    lang === 'en'
      ? (this.editedCashflowField.options[index].optionName = this.cache)
      : (this.editedCashflowField.options[index].frenchOptionName = this.cache);
  }

  cashflowLabelAlreadyExists(label: string) {
    let exists = this.cashflowFieldListFromTree.some((f) => f.label === label);
    if (exists && this.isEditMode && this.editedNode.node.data.entity.label == label) {
      return false;
    }
    return exists;
  }
  cashflowLabelKeyAlreadyExists(labelKey: string) {
    let exists = this.cashflowFieldListFromTree.some((f) => f.labelKey === labelKey);
    if (exists && this.isEditMode && this.editedNode.node.data.entity.labelKey == labelKey) {
      return false;
    }
    return exists;
  }

  positionLabelAlreadyExists(label: string) {
    let exists = this.positionFieldListFromTree.some((f) => f.label === label);
    if (exists && this.isEditMode && this.editedNode.node.data.entity.label == label) {
      return false;
    }
    return exists;
  }
  positionLabelKeyAlreadyExists(labelKey: string) {
    let exists = this.positionFieldListFromTree.some((f) => f.labelKey === labelKey);
    if (exists && this.isEditMode && this.editedNode.node.data.entity.labelKey == labelKey) {
      return false;
    }
    return exists;
  }

  transformFormulaLabelsToKeys(safeFormula: string): string {
    try {
      const node = parse(safeFormula);
      this.keyNotFound = false;
      const transformed = node.transform((n: any) => {
        if (n.isSymbolNode) {
          let label = n.name;
          if (this.safeLabelToKey.has(label)) {
            return parse(this.safeLabelToKey.get(label));
          }
          this.keyNotFound = true;
          this.keyNotFoundmsg = ' operand not found ';
        }
        return n;
      });
      return transformed.toString().replace(/__/g, ' ');
    } catch (err) {
      return safeFormula;
    }
  }
  transformFormulaKeysToLabels(safeFormula: string): string {
    try {
      const node = parse(safeFormula);
      const transformed = node.transform((n: any) => {
        if (n.isSymbolNode) {
          let fieldName = n.name;
          if (this.safeLabelToLabel.has(fieldName)) {
            return new ConstantNode(this.safeLabelToLabel.get(fieldName));
          }
        }

        return n;
      });
      return transformed.toString().replace(/"/g, '');
    } catch (err) {
      console.error('Erreur de parsing de la formule:', err);
      return safeFormula;
    }
  }

  isValidKey(key: string): boolean {
    const regex = /^[a-zA-Z0-9._]+$/;
    return regex.test(key);
  }
  getCashflowFieldListFromTreeWithSameType() {
    const type = this.cashflowFieldTypes.find((type) => type.label === this.editedCashflowField.fieldType);
    return this.cashflowFieldListFromTree.filter((field) => field.fieldType == type.value ?? '');
  }
  getPositionFieldListFromTreeWithSameType() {
    const type = this.cashflowFieldTypes.find((type) => type.label === this.editedCashflowField.fieldType);
    const positionType = type?.value === 'MULTICURRENCY' ? 'AMOUNT' : type?.value === 'NUMBER' ? 'QUANTITY' : '';
    return this.positionFieldListFromTree.filter((field) => field.positionType == positionType);
  }
  getCashflowFieldListFromTreeWithCashflowListType() {
    return this.cashflowFieldListFromTree.filter((field) => field.fieldType == 'CASHFLOW_LIST');
  }

  log(text: string) {
    console.log(text);
  }
  replaceAllConfigLabelsWithKeysInDisplayLabel(configs: CashflowListFieldConfiguration[]) {
    if (!isNil(configs)) {
      configs.forEach((config) => {
        config.displayLabel = this.replaceLabelsWithKeysInDisplayLabel(config.displayLabel);
      });
    }
    return configs;
  }
  replaceAllConfigKeysWithLabelsInDisplayLabel(configs: CashflowListFieldConfiguration[]) {
    if (!isNil(configs)) {
      configs.forEach((config) => {
        config.displayLabel = this.replaceKeysWithLabelsInDisplayLabel(config.displayLabel);
      });
    }
    return configs;
  }
  replaceLabelsWithKeysInDisplayLabel(template: string): string {
    if (isNil(template)) {
      return;
    }
    return template.replace(/\$\{([^}]+)\}/g, (_, label) => {
      return `\${${this.labelToKey.get(label) ?? label}}`;
    });
  }

  replaceKeysWithLabelsInDisplayLabel(template: string): string {
    if (isNil(template)) {
      return;
    }
    return template.replace(/\$\{([^}]+)\}/g, (_, key) => {
      return `\${${this.keyToLabel.get(key) ?? key}}`;
    });
  }
}
