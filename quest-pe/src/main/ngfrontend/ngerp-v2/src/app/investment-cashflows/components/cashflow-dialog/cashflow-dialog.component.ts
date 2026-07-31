import {
  ChangeDetectorRef,
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';
import { InvestmentCashflowsService } from '../../services/investment-cashflows.service';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { CashflowValidation } from 'src/app/investment-cashflows/models/cashflow-validation';
import { CASHFLOWS_CONFIG } from '../../cashflow-config';
import { WindowConfigService, WindowService } from 'window-lib';
import { HttpResponse } from '@angular/common/http';
import { CashflowInitializerService } from '../../services/cashflow-initializer.service';
import { firstValueFrom, noop } from 'rxjs';
import { CashflowParameters } from '../../models/cashflow-parameters';
import { ComponentState } from '../../models/component-state';
import { CashflowFieldsState } from '../../models/cashflow-fields-state';
import { CashflowFieldsConfigurationsMap } from '../../models/cashflow-fields-map';
import { InvestmentCashflowType } from 'src/app/parameters/models/investment-cashflow-type';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { LoansService } from 'src/app/loans/services/loans.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { LOANS_DIALOG_CONFIG } from 'src/app/loans/loans-config';
import { LoanPortionSelectComponent } from 'src/app/loans/components/loan-portion-select/loan-portion-select.component';
import { OverlayPanel } from 'primeng/overlaypanel';
import { LoanConfiguration } from 'src/app/loans/models/loan-configuration';
import { AuditComponent, LanguageService } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { InstrumentsService } from '../../../instruments/services/instruments.service';
import { CurrencyConverter } from '../../models/CurrencyConverter';
import { PositionFieldsComponent } from '../position-fields/position-fields.component';
import { PositionService } from '../../services/position.service';
import { MultiCurrencyAmount } from '../../models/multi-currency-amount';
import { CalculationMethod } from '../../models/calculation-method.enum';
import { CashflowValues } from '../../models/cashflow-values';
import { Position } from '../../models/position';
import { CashflowFieldsService } from '../../services/cashflow-fields.service';
import { CashflowFields } from '../../models/cashflow-fields';
import { boolean, evaluate, parse } from 'mathjs';
import { CashflowFieldSingularValue } from '../../models/CashflowFieldSingularValue';
import { CashflowFieldValues } from '../../models/CashflowFieldValues';
import { FieldOption } from 'models-lib';
import { CommitteeService } from '../../../committee-meeting/services/committee.service';
import { CompanyService } from '../../../company/services/company.service';
import { FundLiberationService } from '../../../fund-liberation/services/fund-liberation.service';
import { SubFund } from '../../../fund-liberation/models/SubFund';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-cashflow-dialog',
  templateUrl: './cashflow-dialog.component.html',
  styleUrls: ['./cashflow-dialog.component.css'],
  providers: [InvestmentCashflowsService, LoansService],
})
class CashflowDialogComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @ViewChild('PositionContainer', { read: ViewContainerRef, static: true }) positionContainer: ViewContainerRef;
  positionComponentRef: ComponentRef<PositionFieldsComponent> | null = null;

  cashflowParameters: CashflowParameters = new CashflowParameters();
  state: ComponentState = new ComponentState();
  cashflowData: Cashflow = new Cashflow();
  cashflowFieldValuesMap = new Map<string, CashflowFieldSingularValue[]>();
  cashflowValidation: CashflowValidation = new CashflowValidation();

  cashflowFieldsByTransactionType: any[];
  cashlowFieldsState: CashflowFieldsState = new CashflowFieldsState();
  cashlowFieldsStateMap = new Map<string, any>();
  cashflowFieldsConfiguration: Map<string, string>;
  changed: boolean;
  config: LoanConfiguration;
  deals: any;
  companiesList: any[] = [];
  instrumentsList = [];
  investmentCashflowTypes = [];
  fundSuggestions: any[] = [];
  dealFunds: any[] = [];
  calculationMethodList: any[] = [
    { label: 'Average Acquisition Method', value: CalculationMethod.AVERAGE_ACQUISITION_METHOD },
    { label: 'Share Price – Acquisition Price Method', value: CalculationMethod.SHARE_PRICE_ACQUISITION_PRICE_METHOD },
  ];
  investmentScopeList: any[] = [
    { label: 'Catalogue', value: 'CATALOGUE' },
    { label: 'Hors Catalogue', value: 'HORS_CATALOGUE' },
    { label: 'Libre', value: 'LIBRE' },
  ];
  investmentScopeListCopy: any[] = [
    { label: 'Catalogue', value: 'CATALOGUE' },
    { label: 'Hors Catalogue', value: 'HORS_CATALOGUE' },
    { label: 'Libre', value: 'LIBRE' },
  ];
  subFundList: any[];
  subFundListCopy: any[];

  selectedCalculationMethod: any;
  selectedInvestmentScope: any;
  disableCalculationMethod: boolean = false;
  test: any;

  checkboxvalue = true;
  displayInstrumentCurrencyNotSpecifiedWarning = false;
  displayCompanyCurrencyNotSpecifiedWarning = false;
  displayFundCurrencyNotSpecifiedWarning = false;

  positionBefore: Position = new Position();
  instrumentPositionBefore: Position = new Position();
  protected readonly CurrencyConverter = CurrencyConverter;
  cashflowFieldsList: any[];
  cashflowFieldsMap = new Map<string, CashflowFields>();

  cashflowValidationMap = new Map<string, boolean>();
  documentsMap = new Map<string, any[]>();
  sector: string;
  companyGroupIndustry: any[];
  dealCommitees: any[];
  cashflowList: Cashflow[] = [];
  cashflowListByInstrument: Cashflow[] = [];
  forexRateICToFCLabel: string;
  forexRateICToCCLabel: string;
  fundCurrency: string;
  instrumentCurrency: string;
  companyCurrency: string;

  relatedTo: any;
  constructor(
    private sharedAuditService: SharedAuditService,
    private investmentCashflowsService: InvestmentCashflowsService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    public featureToggleService: FeatureToggleService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private cashflowInitializerService: CashflowInitializerService,
    private loanService: LoansService,
    private moduleLoadService: ModuleLoadService,
    private instrumentService: InstrumentsService,
    private changeDetectorRef: ChangeDetectorRef,
    private cashflowFieldsService: CashflowFieldsService,
    public positionService: PositionService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private languageService: LanguageService,
    private committeeService: CommitteeService,
    private companyService: CompanyService,
    public fundLiberationService: FundLiberationService,
    private translate: TranslateService,
  ) {
    super(sharedAuditService);
    this.cashflowFieldsConfiguration = CashflowFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  }

  async ngOnInit() {
    this.getCompaniesList();
    await this.getAllCashflowFields();
    this.initData();
    this.getCashflowParameters();
    this.loadPositionContainer();
    if (this.data?.cashflow?.company?.id) {
      this.getDealCommitees(this.data.cashflow.fund.id, this.data.cashflow.company.id);
      this.getCashflowList(this.data.cashflow.fund.id, this.data.cashflow.company.id);
      this.getSector(this.data.cashflow.company.id);
    }
    if (this.data?.cashflow?.instrument?.id) {
      this.getCashflowListByInstrument(this.data?.cashflow?.instrument?.id);
    }
    if (this.data?.cashflow?.fund?.id) {
      await this.getSubFundList(this.data?.cashflow?.fund?.id);
    }
    this.intializeForexRates(this.data?.cashflow);
  }

  async getCashflowList(fundId: number, companyId: number) {
    try {
      this.cashflowList = await firstValueFrom(
        this.investmentCashflowsService.getFundCashflowListBydeal(fundId, companyId),
      );
      this.cashflowFieldsService.cashflowList = this.cashflowList.map((cashflow) => {
        return { ...cashflow, displayLabel: '' };
      });
    } catch (error) {
      console.error(`error when loading cashflow list ${error}`);
    }
  }
  async getCashflowListByInstrument(instrumentId: number) {
    try {
      this.cashflowListByInstrument = await firstValueFrom(
        this.investmentCashflowsService.getFundCashflowListByInstrument(instrumentId),
      );
    } catch (error) {
      console.error(`error when loading cashflow list ${error}`);
    }
  }

  async getDealCommitees(fundId: number, companyId: number) {
    try {
      this.dealCommitees = await firstValueFrom(this.committeeService.getCommitteesByDealId(fundId, companyId));
      this.dealCommitees = this.dealCommitees.map((c) => ({
        ...c,
        committeeTypeDisplay: `${c.committeeType.value} - ${this.formatDate(c.date)}`,
      }));
      console.log(this.dealCommitees);
    } catch (error) {
      console.error(`error when loading deal Committes ${error}`);
    }
  }
  formatDate(date: Date | number | string): string {
    if (!date) {
      return '';
    }

    const d = new Date(date);

    const day = String(d.getDate()).padStart(2, '0');
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const year = d.getFullYear();

    return `${day}/${month}/${year}`;
  }

  async getAllCashflowFields(): Promise<void> {
    try {
      const res = await this.cashflowFieldsService.getActiveCashflowFields().toPromise();
      this.cashflowFieldsList = res;
      this.cashflowFieldsList.forEach((cashflowField) => {
        this.cashflowFieldsMap.set(cashflowField.labelKey, cashflowField);
      });
      this.cashflowFieldsService.cashflowFieldsMap = this.cashflowFieldsMap;
    } catch (error) {
      console.error(error);
    }
  }
  initCashflowValues() {
    if (this.cashflowData?.instrument?.id != null && this.cashflowData.date != null) {
    }
    this.cashflowFieldsList.forEach(async (cashflowField) => {
      if (
        cashflowField.autoDerived &&
        cashflowField.autoDerivationMode == 'LAST_TRANSACTION_NATURE' &&
        this.cashlowFieldsStateMap.get(cashflowField.label)?.displayed &&
        this.cashflowData?.instrument?.id != null
      ) {
        let values: CashflowFieldSingularValue[] = await firstValueFrom(
          this.investmentCashflowsService.getCashflowAutoDerivedValue(
            this.cashflowData.instrument.id,
            this.cashflowData.fund.id,
            this.cashflowData.company.id,
            this.cashflowData.date,
            cashflowField.autoDerivedTransactionNature.code,
            cashflowField.autoDerivedSourceField.labelKey,
            cashflowField.derivedValueFromTheSameInstrument,
            cashflowField.cashflowSelectionCriteria,
          ),
        );
        values.forEach((value) => {
          value.id = null;
        });
        if (this.cashflowData.id == null) {
          this.cashflowFieldValuesMap.set(cashflowField.labelKey, values);
        }
      }
    });
  }
  initCashflowValuesFromPosition() {
    this.cashflowFieldsList.forEach(async (cashflowField) => {
      if (
        cashflowField.autoDerived &&
        cashflowField.derivedFrom == 'POSITION_BEFORE' &&
        this.cashlowFieldsStateMap.get(cashflowField.label)?.displayed &&
        cashflowField.autoDerivedSourcePositionField != null
      ) {
        let amount = cashflowField.autoDerivedSourcePositionField.positionType == 'AMOUNT';
        let positionValue;
        if (!cashflowField.derivedValueFromTheSameInstrument) {
          positionValue = this.getValueFromPosition(
            this.positionBefore,
            cashflowField.autoDerivedSourcePositionField.labelKey,
            amount,
          );
        } else {
          positionValue = this.getValueFromPosition(
            this.instrumentPositionBefore,
            cashflowField.autoDerivedSourcePositionField.labelKey,
            amount,
          );
        }

        let cashflowValue = new CashflowFieldSingularValue();
        cashflowValue.id = null;
        if (amount) cashflowValue.amountValue = positionValue;
        else cashflowValue.value = positionValue;

        if (this.cashflowData.id == null) {
          this.cashflowFieldValuesMap.set(cashflowField.labelKey, [cashflowValue]);
        }
      }
    });
  }
  calculateAutoDeductedFields(cashflow: Cashflow, key: string) {
    let cashflowFieldValuesMap = new Map();
    cashflow.cashflowFieldValues.forEach((fieldValue) => {
      let field = fieldValue.cashflowField;
      if (field.active) {
        cashflowFieldValuesMap.set(field.labelKey, fieldValue.values);
      }
    });
    this.cashflowFieldsList.forEach(async (cashflowField) => {
      if (
        cashflowField.autoDerived &&
        cashflowField.autoDerivationMode == 'EXPLICIT_SELECTION' &&
        this.cashlowFieldsStateMap.get(cashflowField.label)?.displayed &&
        cashflowField.autoDerivationSelectionField?.labelKey === key &&
        !isNil(cashflowField.autoDerivedSourceField)
      ) {
        if (cashflowField.fieldType == 'MULTICURRENCY') {
          let valueIc = this.cashflowFieldsService.getFieldValue(
            cashflow,
            cashflowField.autoDerivedSourceField,
            cashflowFieldValuesMap.get(cashflowField.autoDerivedSourceField.labelKey),
            'INSTRUMENT',
          );
          this.setFieldValue(cashflowField.labelKey, valueIc, 'INSTRUMENT');
          let valueCc = this.cashflowFieldsService.getFieldValue(
            cashflow,
            cashflowField.autoDerivedSourceField,
            cashflowFieldValuesMap.get(cashflowField.autoDerivedSourceField.labelKey),
            'COMPANY',
          );
          this.setFieldValue(cashflowField.labelKey, valueCc, 'COMPANY');
          let valueFc = this.cashflowFieldsService.getFieldValue(
            cashflow,
            cashflowField.autoDerivedSourceField,
            cashflowFieldValuesMap.get(cashflowField.autoDerivedSourceField.labelKey),
            'FUND',
          );
          this.setFieldValue(cashflowField.labelKey, valueFc, 'FUND');
        } else {
          let value = this.cashflowFieldsService.getFieldValue(
            cashflow,
            cashflowField.autoDerivedSourceField,
            cashflowFieldValuesMap.get(cashflowField.autoDerivedSourceField.labelKey),
            cashflowField.autoDerivedSourceField.fieldType,
          );
          this.setFieldValue(cashflowField.labelKey, value, cashflowField.fieldType);
        }
      }
    });
  }
  loadPositionContainer() {
    this.moduleLoadService
      .loadModule(PositionFieldsComponent)
      .then(() => {
        const profileFactory = this.componentFactoryResolver.resolveComponentFactory(PositionFieldsComponent);
        const positionComponent: ComponentRef<PositionFieldsComponent> = profileFactory.create(
          this.positionContainer.parentInjector,
        );

        this.positionComponentRef = positionComponent;

        positionComponent.instance.data = { isGlobal: false };
        positionComponent.instance.cashflowData = this.data.cashflow;
        // positionComponent.instance.cashflowData = this.cashflowData;
        this.positionContainer.insert(positionComponent.hostView);
      })
      .catch((err) => console.error(err));
  }
  initCalculationMethod() {
    if (this.cashflowData.fund != null && this.cashflowData.company != null) {
      this.investmentCashflowsService
        .getCashflowCalculationMethod(this.cashflowData.fund.id, this.cashflowData.company.id)
        .subscribe((res) => {
          res = res.replace(/^"|"$/g, '');
          this.calculationMethodList.forEach((method) => {
            if (method.value == res) {
              this.selectedCalculationMethod = method;
              this.disableCalculationMethod = true;
            }
          });
        });
    }
  }

  initData() {
    !isNil(this.data.receivableRelated) ? (this.state.receivableRelated = this.data.receivableRelated) : noop();
    !isNil(this.data.loanRelated) ? (this.state.loanRelated = this.data.loanRelated) : noop();
    !isNil(this.data.loanValuationRelated)
      ? (this.state.loanValuationRelated = this.data.loanValuationRelated)
      : noop();
    this.state.dealRelated = this.data.dealRelated;
    this.investmentCashflowsService.getCashflowFields().subscribe((res) => {
      this.cashflowFieldsByTransactionType = res;
      if (this.data.readOnly) {
        this.initializeFromCashflow();
      } else {
        isNil(this.data.cashflow) ? this.initializeNewCashflow() : this.initializeCashflow();
      }
      this.getInstrumentsList();
    });
    this.data.duplicateDocuments ? this.duplicateDocuments() : noop();
    if (this.data.fund != null) {
      this.dealFunds.push(this.data.fund);
      if (this.data.cofunds != null) {
        this.dealFunds.push(...this.data.cofunds);
      }
    }
  }

  getCompaniesList() {
    this.searchService.getCompanyListCashflowValidated(this.data?.cashflow?.fund?.id).subscribe((res) => {
      this.companiesList = res;
    });
  }

  getInstrumentsList() {
    if (this.cashflowData?.company?.id) {
      this.instrumentService.getInstrumentsByCompanyID(this.cashflowData.company.id).subscribe((res) => {
        this.instrumentsList = res;
      });
    }
  }

  getCashflowParameters() {
    this.investmentCashflowsService.getParameters(this.data.isValuation).subscribe((res) => {
      this.cashflowParameters.investmentCashflowTypes = res['investmentCashflowType'];
      this.investmentCashflowTypes = res['investmentCashflowType'];
      this.cashflowParameters.exitTypes = res['exitType'];
      this.cashflowParameters.valuationMethods = res['valuationMethod'];
      this.cashflowParameters.currencies = res['currencies'];
      this.cashflowParameters.cashflowStages = res['cashflowStages'];
      this.cashflowParameters.options = res['options'];
      this.selectDefaultValues();
    });
  }

  selectDefaultValues() {
    if (isNil(this.cashflowData.id)) {
      this.cashflowParameters.investmentCashflowTypes.forEach((transactionNature) => {
        if (transactionNature.defaultValue) {
          this.cashflowData.transactionNature = transactionNature;
        }
      });
      this.cashflowParameters.cashflowStages.forEach((cashflowStage) => {
        if (cashflowStage.defaultValue) {
          this.cashflowData.cashflowStage = cashflowStage;
        }
      });
      this.cashflowParameters.valuationMethods.forEach((valuationMethod) => {
        if (valuationMethod.defaultValue) {
          this.cashflowData.valuationMethod = valuationMethod;
        }
      });
    }
  }

  initializeNewCashflow() {
    this.state.isNewCashflow = true;
    let now = new Date();
    now.setHours(0, 0, 0, 0);
    this.cashflowData.date = now;
  }
  cashflowFieldValuesMapSetValue(labelKey: string, type: string, value: any) {
    let field = this.cashflowFieldsMap.get(labelKey);
    if (field?.active) {
      let values = [];
      let singularValue: CashflowFieldSingularValue = new CashflowFieldSingularValue();

      if (type == 'MULTICURRENCY') {
        singularValue.amountValue = value;
      } else {
        singularValue.value = value;
      }
      values.push(singularValue);
      this.cashflowFieldValuesMap.set(labelKey, values);
    }
  }

  initializeCashflowDataMap(cashflow: Cashflow) {
    cashflow.cashflowFieldValues.forEach((fieldValue) => {
      let field = fieldValue.cashflowField;
      if (field.active) {
        this.cashflowFieldValuesMap.set(field.labelKey, fieldValue.values);
      }
    });
    this.cashflowFieldsList.forEach((field) => {
      if (!this.cashflowFieldValuesMap.has(field.labelKey)) {
        if (field.fieldType === 'NUMBER') {
          this.cashflowFieldValuesMapSetValue(field.labelKey, field.fieldType, 0);
        } else if (field.fieldType === 'MULTICURRENCY') {
          this.cashflowFieldValuesMapSetValue(field.labelKey, field.fieldType, new MultiCurrencyAmount());
        } else {
          this.cashflowFieldValuesMapSetValue(field.labelKey, field.fieldType, '');
        }
      }
      if (field.fieldType === 'FILE') {
        this.documentsMap.set(field.labelKey, this.getFieldValue(field.labelKey, 'FILE'));
      }
    });
  }

  async getSector(companyId: number) {
    let company = await firstValueFrom(this.companyService.getCompanyGroupIndustry(companyId));
    this.companyGroupIndustry = company.companyGroupIndustry;
    let predominantSecondarySectorId = company.predominantSecondarySectorId;

    if (this.companyGroupIndustry?.length == 1) {
      this.sector = this.companyGroupIndustry[0].name;
    } else if (predominantSecondarySectorId != null) {
      let predominantSectorList = this.companyGroupIndustry.filter((industry) => {
        return industry.id == predominantSecondarySectorId;
      });
      if (predominantSectorList?.length > 0) {
        this.sector = predominantSectorList[0].name;
      }
    } else {
      this.sector = '';
    }
  }
  async getSubFundList(fundId: number) {
    try {
      let res = await firstValueFrom(this.fundLiberationService.getSubFundsListByFundId(fundId));
      this.subFundList = res.map((subFund) => ({
        ...subFund,
        releaseYear: String(subFund.releaseYear),
      }));
      this.subFundListCopy = res.map((subFund) => ({
        ...subFund,
        releaseYear: String(subFund.releaseYear),
      }));
      console.log(this.subFundList);
    } catch (error) {
      console.error('error when loading SubFundList', error);
    }
  }

  initializeFromCashflow() {
    this.state.isNewCashflow = false;
    this.cashflowData = Object.assign(new Cashflow(), this.data.cashflow);
    this.filterSubFundsAndScopes();
    this.selectedInvestmentScope = this.investmentScopeList.find(
      (scope) => scope.value === this.cashflowData.investmentScope,
    );

    if (this.cashflowData.committeeMeeting) {
      this.cashflowData.committeeMeeting = {
        ...this.cashflowData.committeeMeeting,
        committeeTypeDisplay: `${this.cashflowData.committeeMeeting?.committeeType?.value} - ${this.formatDate(
          this.cashflowData.committeeMeeting?.date,
        )}`,
      };
    }

    this.initializeCashflowDataMap(this.cashflowData);
    let now = new Date();
    now.setHours(0, 0, 0, 0);
    isNil(this.cashflowData.date) ? (this.cashflowData.date = now) : noop();
    this.recalculateDependentFields(this.cashflowFieldsMap.get('CASHFLOW.CASHFLOW_DIALOG.DATE'));

    if (!isNil(this.cashflowData.transactionNature)) {
      this.changed = true;
      this.cashlowFieldsState = new CashflowFieldsState();

      console.log(this.cashflowFieldsByTransactionType[String(this.cashflowData.transactionNature.id)]);

      this.cashflowFieldsByTransactionType[String(this.cashflowData.transactionNature.id)].map((field) => {
        this.cashlowFieldsStateMap.set(field.label, field);
      });
      console.log(this.cashlowFieldsState);
    }
    if (isNil(this.data.portion) && this.cashflowData?.company?.id) {
      console.log('loans');
      this.loanService.getAllLoans(this.cashflowData.company.id).subscribe((res) => {
        this.cashflowParameters.loans = [...res.results];
        if (!isNil(this.cashflowData.selectedLoanPortion))
          this.cashflowData.loan = this.cashflowParameters.loans.filter(
            (loan) => loan.id == this.cashflowData.selectedLoanPortion.loan.id,
          )[0];
      });
    }
    if (!isNil(this.data.portion)) {
      this.cashflowData.loan = this.data.portion.loan;
      this.cashflowData.selectedLoanPortion = this.data.portion;
    }
    this.handlePositionAndCalculate();
    this.initCalculationMethod();
  }

  initializeCashflow() {
    !isNil(this.data.cashflow.fund) || !isNil(this.data.cashflow.company)
      ? this.initializeFromCashflow()
      : this.initializeNewCashflow();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  async onTransactionChange(event) {
    this.changed = true;
    await this.getBeforePosition();
    await this.getCashflowBeforeInstrumentPosition();
    this.cashlowFieldsState = new CashflowFieldsState();
    this.cashflowFieldsByTransactionType[String(event.value.id)].map((field) => {
      this.cashlowFieldsStateMap.set(field.label, field);
      if (!field.displayed) {
        let type = field.fieldType;
        let values = [];
        let singularValue: CashflowFieldSingularValue = new CashflowFieldSingularValue();

        if (type === 'NUMBER') {
          singularValue.value = '0';
        } else if (type === 'MULTICURRENCY') {
          singularValue.amountValue = new MultiCurrencyAmount();
        } else {
          singularValue.value = '';
        }
        values.push(singularValue);
        this.cashflowFieldValuesMap.set(field.labelKey, values);
      }
    });
    if (this.cashlowFieldsStateMap.get('Loan')?.displayed && !isNil(this.data.portion)) {
      this.cashflowData.loan = this.data.portion.loan;
      this.cashflowData.selectedLoanPortion = this.data.portion;
    }
    if (
      this.cashlowFieldsStateMap.get('Total Value per Share')?.displayed &&
      this.cashflowData?.instrument?.nominalValue?.valueShare != null
    ) {
      this.cashflowFieldValuesMapSetValue(
        'CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE',
        'NUMBER',
        Number(this.cashflowData.instrument.nominalValue.valueShare.replace(',', '.')),
      );
    }
    if (
      this.cashlowFieldsStateMap.get('Nominal Value per Share')?.displayed &&
      this.cashflowData?.instrument?.nominalValue?.nominalValue != null
    ) {
      this.cashflowFieldValuesMapSetValue(
        'CASHFLOW.CASHFLOW_DIALOG.UNIT_PRICE',
        'NUMBER',
        Number(this.cashflowData.instrument.nominalValue.nominalValue.replace(',', '.')),
      );
    }

    this.initCashflowValues();
    this.initCashflowValuesFromPosition();

    this.emitEventToPositionComponent();
  }

  checkCFExistenceAndValidity() {
    if (this.cashflowData.fund != null && this.cashflowData.company != null) {
      this.investmentCashflowsService
        .checkCompanyFundExistence(this.cashflowData.fund.id, this.cashflowData.company.id)
        .subscribe((res) => {
          this.state.companyFundCombinationExist = res['result'];
          this.state.companyFundCombinationValid = res['loanAndCashflowEnabled'];
          this.initRelatedTo();
        });
    }
  }
  initRelatedTo() {
    let ids = [];
    if (this.cashflowData && this.cashflowData.fund) ids.push(this.cashflowData.fund.id);
    if (this.cashflowData && this.cashflowData.company) ids.push(this.cashflowData.company.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  validSubFund(subFund): boolean {
    if (isNil(subFund)) return true;
    let filtred = this.subFundList.filter((subF) => subF.releaseYear == subFund.releaseYear);
    return filtred.length > 0;
  }
  validInvestmentScope(investmentScope): boolean {
    if (isNil(investmentScope)) return true;
    let filtred = this.investmentScopeList.filter((invScope) => invScope.value == investmentScope.value);
    return filtred.length > 0;
  }
  validSave(): boolean {
    let res: boolean = false;
    let aux: boolean =
      (this.state.companyFundCombinationExist &&
        this.state.companyFundCombinationValid &&
        this.cashflowData.company != null &&
        this.cashflowData.fund != null &&
        this.cashflowData.date != null &&
        this.cashflowData.transactionNature != null &&
        this.featureToggleService.isApplicable('POSTION_ACTIVE.NO')) ||
      this.cashflowData.instrument != null;
    res = !isNil(this.cashflowData.transactionNature)
      ? aux && this.validCashflowByTransaction(this.cashflowData.transactionNature)
      : false;
    res =
      res &&
      (!this.featureToggleService.isVisible('CASHFLOW.CASHFLOW_DIALOG.SUBFUND') ||
        this.validSubFund(this.cashflowData.subFund));
    res =
      res &&
      (!this.featureToggleService.isVisible('CASHFLOW.CASHFLOW_DIALOG.INVESTMENT_SCOPE') ||
        this.validInvestmentScope(this.selectedInvestmentScope));
    return res;
  }

  validCashflowByTransaction(transaction: InvestmentCashflowType): boolean {
    for (const field of this.cashflowFieldsByTransactionType[transaction.id]) {
      const fieldState = this.cashlowFieldsStateMap.get(field.label);
      let fieldValue;
      if (field.fieldType == 'MULTICURRENCY') {
        fieldValue = this.getFieldValue(field.labelKey, 'INSTRUMENT');
      } else if (field.fieldType == 'FILE') {
        fieldValue = this.documentsMap.get(field.labelKey);
      } else {
        fieldValue = this.getFieldValue(field.labelKey);
      }

      if (fieldState.displayed && fieldState.mandatory) {
        if (
          (this.cashflowValidationMap.has(field.label) && this.cashflowValidationMap.get(field.label)) ||
          isNil(fieldValue) ||
          fieldValue === '' ||
          (field.fieldType == 'FILE' && fieldValue.length == 0)
        )
          return false;
        if (field.label === 'Loan' && isNil(this.cashflowData.selectedLoanPortion)) return false;
      }
    }
    return true;
  }

  duplicateDialog() {
    let fundCashflow: Cashflow = Object.assign(new Cashflow(), this.data.cashflow);
    fundCashflow.duplicate = true;
    delete fundCashflow.id;
    !isNil(this.cashflowData.fund) ? (fundCashflow.fund = this.cashflowData.fund) : noop();
    let data: any = {
      cashflow: fundCashflow,
      duplicateDocuments: true,
      dealRelated: this.state.dealRelated,
      receivableRelated: this.state.receivableRelated,
      loanValuationRelated: this.state.loanValuationRelated,
    };
    !isNil(this.data.portion) ? (data.portion = this.data.portion) : noop();
    this.windowService
      .openWindowDeprecated(
        CashflowDialogComponent,
        data,
        this.windowConfigService.createConfig(CASHFLOWS_CONFIG, 'Edit Fund Cashflow'),
      )
      .then((duplicateWindow) => {
        duplicateWindow.onDataChange.subscribe((res) => {
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
        });
      });
  }

  changeCashflowfieldvaluesFromMap() {
    let cashflowFieldValuesList: CashflowFieldValues[] = [];
    this.cashflowFieldValuesMap.forEach((value, key) => {
      let cashFlowFieldValue = new CashflowFieldValues();
      let field = this.cashflowFieldsMap.get(key);

      cashFlowFieldValue.cashflowField = field;
      cashFlowFieldValue.values = value;
      cashflowFieldValuesList.push(cashFlowFieldValue);
    });
    this.cashflowData.cashflowFieldValues = cashflowFieldValuesList;
  }
  async saveCashflow() {
    this.cashflowData.calculationMethod = this.selectedCalculationMethod?.value;
    this.cashflowData.investmentScope = this.selectedInvestmentScope?.value;
    this.cashflowData.enableAutoConversion = false;
    await this.calculateTotalValueOfSharesExitedPerceivedAtTotalValuePerShare();
    console.log(this.cashflowData);
    this.state.submitted = true;
    if (!this.cashlowFieldsStateMap.get('Loan')?.displayed && !isNil(this.data.portion)) {
      this.cashflowData.selectedLoanPortion = null;
    }
    if (!this.validSave()) {
      return;
    }
    this.documentsMap.forEach((value, key) => {
      this.setFieldValue(key, value, 'FILE');
    });
    this.changeCashflowfieldvaluesFromMap();
    this.dataChangeEvent.emit(this.cashflowData);
  }

  cancel() {
    this.closeEvent.emit();
  }
  duplicateDocuments() {
    this.cashflowData.documents = [];
    this.data.cashflow.documents.map((doc) => {
      this.investmentCashflowsService.downloadFile(doc.id).subscribe((res) => {
        this.investmentCashflowsService.uploadFile(res, doc.name).subscribe((result) => {
          if (result instanceof HttpResponse) {
            this.cashflowData.documents.push(result.body);
          }
        });
      });
    });
  }

  onClearCurrency() {
    this.cashflowData.currency = null;
  }

  getCompanyLoans() {
    if (!this.changed || this.cashlowFieldsStateMap.get('Loan')?.displayed) {
      console.log('loans');
      this.loanService.getAllLoans(this.cashflowData.company.id).subscribe((res) => {
        this.cashflowParameters.loans = [...res.results];
        if (
          !isNil(this.cashflowData.loan) &&
          !this.cashflowParameters.loans.some((loan) => loan.id == this.cashflowData.loan.id)
        ) {
          this.cashflowData.loan = null;
          this.cashflowData.selectedLoanPortion = null;
        }
      });
    }
  }

  openPortionsPopUp() {
    if (
      !isNil(this.cashflowData.selectedLoanPortion) &&
      !this.cashflowData.loan.portions.some((portion) => portion.id != this.cashflowData.selectedLoanPortion.id)
    ) {
      this.cashflowData.selectedLoanPortion = null;
    }
    this.moduleLoadService.loadModule(LoanPortionSelectComponent).then(() => {
      var data: any = { loan: this.cashflowData.loan };
      !isNil(this.cashflowData.selectedLoanPortion)
        ? (data.selectedPortion = this.cashflowData.selectedLoanPortion)
        : noop();
      this.windowService
        .openWindowDeprecated(
          LoanPortionSelectComponent,
          data,
          this.windowConfigService.createConfig(LOANS_DIALOG_CONFIG, 'Choose Loan Portion'),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe((portion) => {
            console.log(this.cashflowData.loan);
            console.log(portion);
            this.cashflowData.selectedLoanPortion = portion;
            this.cashflowData.fund = this.cashflowData.loan.lender;
            this.cashflowData.date = portion.repaymentDate;
            this.cashflowData.amountInFcy = portion.totalRepayment;
          });
          addWindow.onClose.subscribe(() => {
            if (
              !isNil(this.cashflowData.selectedLoanPortion) &&
              !this.cashflowData.loan.portions.some((elt) => elt.id == this.cashflowData.selectedLoanPortion.id)
            ) {
              this.cashflowData.selectedLoanPortion = null;
            }
          });
        });
    });
  }

  showPortionInfo(overlay: OverlayPanel, event) {
    !isNil(this.cashflowData.selectedLoanPortion) ? overlay.show(event) : noop();
  }

  isLoanRepayment(): boolean {
    return this.state.receivableRelated && !isNil(this.data.portion);
  }

  clear() {
    this.cashflowData.company = null;
    this.cashflowData.fund = null;
  }

  updateTransactionNatureList() {
    this.cashflowData.transactionNature = null;
    this.investmentCashflowTypes = this.cashflowParameters.investmentCashflowTypes.filter(
      (investmentCashflowtype) => investmentCashflowtype.instrumentType === this.cashflowData.instrument.instrumentType,
    );
  }

  setNestedProperty(obj: any, path: string, value: any) {
    const keys = path.split('.');
    let current = obj;
    for (let i = 0; i < keys.length - 1; i++) {
      const key = keys[i];
      if (!(key in current)) current[key] = {}; // Ensure the path exists
      current = current[key];
    }
    current[keys[keys.length - 1]] = value;
  }

  onAmountChange(amount: number, field: CashflowFields) {
    if (amount == null) {
      this.setFieldValue(field.labelKey, 0, 'INSTRUMENT');
    } else {
      this.setFieldValue(field.labelKey, amount, 'INSTRUMENT');
    }
    this.updateConvertedAmounts(amount, field);
  }

  async onCCAmountChange(amount: number, field: CashflowFields): Promise<void> {
    if (amount == null) {
      this.setFieldValue(field.labelKey, 0, 'COMPANY');
    } else {
      this.setFieldValue(field.labelKey, amount, 'COMPANY');
    }
  }

  async onFCAmountChange(amount: number, field: CashflowFields): Promise<void> {
    if (amount == null) {
      this.setFieldValue(field.labelKey, 0, 'FUND');
    } else {
      this.setFieldValue(field.labelKey, amount, 'FUND');
    }
  }

  public convertAmountToCCY(amount: number, field: CashflowFields) {
    this.convertAmount(amount, field, 'COMPANY');
  }

  public convertAmountToFCY(amount: number, field: CashflowFields) {
    this.convertAmount(amount, field, 'FUND');
  }

  async simulatePositions() {
    await this.calculateTotalValueOfSharesExitedPerceivedAtTotalValuePerShare();
    this.updatePositionCashflow(this.cashflowData);
  }

  emitEventToPositionComponent() {
    if (this.positionService.isPositionActive()) {
      this.updatePositionComponent(this.cashflowData.transactionNature.id, this.cashflowData);
    }
  }

  updatePositionComponent(transactionNatureID: any, cashflowData: any): void {
    if (this.positionComponentRef) {
      this.positionComponentRef.instance.transactionNatureID = transactionNatureID;
      this.changeCashflowfieldvaluesFromMap();
      this.positionComponentRef.instance.cashflowData = cashflowData;
    }
  }

  updatePositionCashflow(cashflowData: any): void {
    if (this.positionComponentRef) {
      this.changeCashflowfieldvaluesFromMap();
      this.positionComponentRef.instance.cashflowData = cashflowData;
    }
  }

  searchDealFunds(event) {
    let filtered: any[] = [];
    let query = event.query;
    for (let i = 0; i < this.dealFunds.length; i++) {
      let fund = this.dealFunds[i];
      if (fund.name.toLowerCase().indexOf(query.toLowerCase()) >= 0) {
        filtered.push(fund);
      }
    }
    this.fundSuggestions = filtered;
  }

  disableFund() {
    return (
      !this.state.isNewCashflow ||
      this.state.receivableRelated ||
      this.state.loanRelated ||
      this.cashflowData.selectedLoanPortion != null ||
      this.state.loanValuationRelated
    );
  }

  async calculateTotalValueOfSharesExitedPerceivedAtTotalValuePerShare() {
    if (
      this.getFieldValue('CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED') != null &&
      this.getFieldValue('CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE') != null
    ) {
      this.cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare = new MultiCurrencyAmount();
      this.cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare.amountIC =
        this.getFieldValue('CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED') *
        this.getFieldValue('CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE');
      this.cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare.amountCC = await this.transformAmount(
        this.cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare.amountIC,
        'COMPANY',
      );

      this.cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare.amountFC = await this.transformAmount(
        this.cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare.amountIC,
        'FUND',
      );
    } else this.cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare = new MultiCurrencyAmount();
  }

  async transformAmount(amount: number, entityType: 'COMPANY' | 'FUND') {
    const entityId = this.getEntityId(entityType);

    if (this.cashflowData?.instrument?.id == null) return;
    const result = await firstValueFrom(
      this.investmentCashflowsService.convertAmountFromSourceCYToTargetCY(
        amount,
        this.cashflowData.instrument.id,
        entityId,
        entityType,
      ),
    );
    return result;
  }
  private convertAmount(amount: number, field: CashflowFields, entityType: 'COMPANY' | 'FUND') {
    if (!this.canConvertAmount(entityType, amount) || this.cashflowData?.instrument?.id == null) {
      return;
    }
    let convertedAmount;
    if (amount == null || this.cashflowData.forexRateICToFC == null || this.cashflowData.forexRateICToCC == null)
      return;
    if (entityType == 'FUND') convertedAmount = amount * this.cashflowData.forexRateICToFC;
    if (entityType == 'COMPANY') convertedAmount = amount * this.cashflowData.forexRateICToCC;

    this.setFieldValue(field.labelKey, convertedAmount, entityType);

    this.changeDetectorRef.detectChanges();
  }

  private getEntityId(entityType: 'COMPANY' | 'FUND'): number | null {
    return entityType === 'COMPANY' ? this.cashflowData.company?.id : this.cashflowData.fund?.id;
  }

  private canConvertAmount(entityType: 'COMPANY' | 'FUND', amount): boolean {
    const hasInstrumentCurrency = this.cashflowData.instrument?.currency != null;
    const hasEntityId =
      entityType === 'COMPANY' ? this.cashflowData.company?.id != null : this.cashflowData.fund?.id != null;
    if (!hasInstrumentCurrency) this.displayInstrumentCurrencyNotSpecifiedWarning = true;
    const isAmountNotNull = amount != null;
    return hasInstrumentCurrency && hasEntityId && isAmountNotNull;
  }

  private updateConvertedAmounts(amount: number, field: CashflowFields) {
    this.convertAmountToCCY(amount, field);
    this.convertAmountToFCY(amount, field);
  }

  async getBeforePosition(): Promise<void> {
    try {
      const res = await firstValueFrom(this.positionService.getCashflowBeforePosition(this.cashflowData));
      this.positionBefore.convertTo(res);
      let value = this.getValueFromPosition(
        this.positionBefore,
        'POSITION.FIELDS.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID',
        true,
      );
      if (typeof value !== 'number') {
        this.cashflowFieldValuesMapSetValue(
          'CASHFLOW.CASHFLOW_DIALOG.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID',
          'NUMBER',
          value.amountIC,
        );
      }
    } catch (error) {
      console.error('Erreur lors de la récupération de la position avant cashflow', error);
    }
  }
  async getCashflowBeforeInstrumentPosition(): Promise<void> {
    try {
      const res = await firstValueFrom(this.positionService.getCashflowBeforeInstrumentPosition(this.cashflowData));
      this.instrumentPositionBefore.convertTo(res);
    } catch (error) {
      console.error('Erreur lors de la récupération de la position avant cashflow', error);
    }
  }

  getValueFromPosition(position: Position, labelKey: string, amount: boolean): any {
    const fieldValue = position.positionFieldValues.find((pfv) => pfv.positionField.labelKey === labelKey);
    if (!fieldValue) {
      return amount ? new MultiCurrencyAmount() : 0;
    }
    return amount ? fieldValue.amountValue : fieldValue.quantityValue;
  }
  async handlePositionAndCalculate(): Promise<void> {
    try {
      await this.getBeforePosition();
    } catch (error) {
      console.error('Erreur dans handlePositionAndCalculate', error);
    }
  }
  uploadFinishedEvent($event) {
    console.log('finished');
    this.processUploadedFiles(this.cashflowData.documents);
  }

  uploadWorkingsFinishedEvent($event, labelKey: string) {
    console.log('finished');
    this.processUploadedFiles(this.documentsMap.get(labelKey));
  }

  private processUploadedFiles(files: any[]) {
    files.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.relatedTo) {
        const itemsToAdd = Array.isArray(this.relatedTo) ? this.relatedTo : [this.relatedTo];

        itemsToAdd.forEach((item) => {
          const exists = file.relatedTo.some(
            (existingItem) => existingItem.id === item.id || JSON.stringify(existingItem) === JSON.stringify(item),
          );

          if (!exists) {
            file.relatedTo.push(item);
          }
        });
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }

  hasInstrumentCurrency() {
    const hasInstrumentCurrency = this.cashflowData.instrument?.currency != null;
    if (hasInstrumentCurrency) this.displayInstrumentCurrencyNotSpecifiedWarning = false;
  }

  getFieldNameFromLabel(label: string): string {
    if (!label) return '';

    return label
      .trim()
      .toLowerCase()
      .split(/\s+/)
      .map((word, index) => (index === 0 ? word : word.charAt(0).toUpperCase() + word.slice(1)))
      .join('');
  }
  getHtmlNameFromLabel(label: string, entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT'): string {
    let htmlName = this.getFieldNameFromLabel(label);
    switch (entityType) {
      case 'COMPANY':
        return `${htmlName}Cc`;
      case 'FUND':
        return `${htmlName}Fc`;
      case 'INSTRUMENT':
        return `${htmlName}Ic`;
      default:
        return htmlName;
    }
  }

  getFieldValue(
    fieldLabelKey: string,
    entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT' | 'SEARCH' | 'FILE' | 'CASHFLOW_LIST',
  ): any {
    if (fieldLabelKey == 'CASHFLOW.CASHFLOW_DIALOG.DATE') return this.cashflowData.date;
    let valueList = this.cashflowFieldValuesMap.get(fieldLabelKey);
    let field = this.cashflowFieldsMap.get(fieldLabelKey);
    return this.cashflowFieldsService.getFieldValue(this.cashflowData, field, valueList, entityType);
  }
  setFieldValue(
    fieldLabelKey: string,
    value: any,
    entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT' | 'SEARCH' | 'FILE' | 'CASHFLOW_LIST' | 'DATE',
  ): void {
    let valuesList = this.cashflowFieldValuesMap.get(fieldLabelKey);
    console.log('setFieldValue called');

    switch (entityType) {
      case 'COMPANY':
        if (valuesList?.length > 0) {
          valuesList[0].amountValue.amountCC = value;
        }
        break;
      case 'FUND':
        if (valuesList?.length > 0) {
          valuesList[0].amountValue.amountFC = value;
        }
        break;
      case 'INSTRUMENT':
        if (valuesList?.length > 0) {
          valuesList[0].amountValue.amountIC = value;
        }
        break;
      case 'SEARCH':
        if (valuesList?.length > 0) {
          valuesList[0].value = value.optionName;
          valuesList[0].frenchValue = value.frenchOptionName;
        }
        break;
      case 'FILE':
        if (valuesList?.length > 0) {
          valuesList[0].value = JSON.stringify(value);
        }
        break;
      case 'CASHFLOW_LIST':
        if (valuesList?.length > 0) {
          valuesList[0].value = value?.id;
        }
        break;
      case 'DATE':
        if (valuesList?.length > 0) {
          valuesList[0].value = this.formatDateToString(value);
        }
        break;
      default:
        if (valuesList?.length > 0) {
          valuesList[0].value = value;
        }
        break;
    }
  }

  onemptyNumberChange(fieldLabel: string, value: boolean) {
    this.cashflowValidationMap.set(fieldLabel, value);
  }
  onTextValueChange(fieldLabel: string, value: string) {
    this.cashflowValidationMap.set(fieldLabel, !value || value.trim() === '');
  }
  recalculateDependentFields(field: CashflowFields) {
    if (!isNil(field)) {
      field.dependents.forEach((dependent) => {
        if (dependent.active) {
          const calculatedValue = this.evaluateFormula(dependent.formula, 'INSTRUMENT');
          if (dependent.fieldType == 'NUMBER') {
            this.cashflowFieldValuesMapSetValue(dependent.labelKey, 'NUMBER', calculatedValue);
          } else if (dependent.fieldType == 'MULTICURRENCY') {
            let calculatedAmount = new MultiCurrencyAmount();
            calculatedAmount.amountIC = calculatedValue;
            this.setFieldValue(dependent.labelKey, calculatedValue, 'INSTRUMENT');
          } else if (dependent.fieldType == 'DATE') {
            this.setFieldValue(dependent.labelKey, calculatedValue, 'DATE');
          }
        }
      });
    }
  }
  evaluateFormula(formula: string, currency: 'COMPANY' | 'FUND' | 'INSTRUMENT') {
    try {
      // Remplace les points qui ne sont pas entre deux chiffres par __ car les . sont mal inerpretée math.js
      const safeFormula = formula.replace(/(?<!\d)\.(?!\d)/g, '__');
      const node = parse(safeFormula);
      const variables: string[] = [];
      node.traverse((n: any) => {
        if (n.isSymbolNode) {
          variables.push(n.name);
        }
      });
      const context: Record<string, number> = {};
      for (const v of variables) {
        let fieldKey = v.replace(/__/g, '.');
        let field = this.cashflowFieldsMap.get(fieldKey);
        let fieldValue;
        if (field.fieldType == 'MULTICURRENCY') {
          fieldValue = this.getFieldValue(fieldKey, currency);
        } else {
          fieldValue = this.getFieldValue(fieldKey);
        }

        let value = 0;

        value = fieldValue ?? 0;

        context[v] = value;
      }

      const result = evaluate(safeFormula, context);
      return result;
    } catch (err) {
      console.error('Erreur dans la formule :', err);
      return NaN;
    }
  }
  formatDateToString(date: any): string {
    if (!date) return '';
    if (typeof date === 'string') {
      return date.length >= 10 ? date.substring(0, 10) : date;
    }
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  getLabel(option: FieldOption) {
    if (this.languageService.lang == 'en') {
      return option.optionName;
    }

    return option.frenchOptionName;
  }

  getOptionValueLabel() {
    if (this.languageService.lang == 'en') {
      return 'optionName';
    }

    return 'frenchOptionName';
  }
  calculateExchangeRate() {
    const data = this.cashflowData;
    if (data?.amountInFcy && data.amountInFcy !== 0 && data?.amountInLcy && data.amountInLcy !== 0) {
      data.exchangeRate = Number((data.amountInLcy / data.amountInFcy).toFixed(3));
    } else {
      data.exchangeRate = 0;
    }
  }

  calculatePricePerCB() {
    this.cashflowData.pricePerCB =
      this.cashflowData.numberOfCB != 0
        ? Number((this.cashflowData.amountInLcy / this.cashflowData.numberOfCB).toFixed(3))
        : 0;
  }

  calculatePricePerShare() {
    this.cashflowData.pricePerShare =
      this.cashflowData.numberOfShares != 0
        ? Number((this.cashflowData.amountInLcy / this.cashflowData.numberOfShares).toFixed(3))
        : 0;
  }
  async filterSubFundsAndScopes() {
    if (
      this.cashflowData?.company?.id &&
      this.cashflowData?.fund?.id &&
      this.cashflowData?.transactionNature?.type == 'DIVESTMENT'
    ) {
      let filtredSubFundsAndScopes = await firstValueFrom(
        this.investmentCashflowsService.getInvestmentCashflowsSubFundsAndScopesByDeal(
          this.cashflowData.fund.id,
          this.cashflowData.company.id,
        ),
      );
      let investmentScopesSet: Set<string> = new Set<string>(filtredSubFundsAndScopes.investmentScopes);
      this.investmentScopeList = this.investmentScopeListCopy.filter((investmentScope) =>
        investmentScopesSet.has(investmentScope.value),
      );
      let subFundsSet: Set<String> = new Set<String>();
      filtredSubFundsAndScopes.subFunds.forEach((subFund: SubFund) => {
        subFundsSet.add(String(subFund.releaseYear));
      });
      this.subFundList = this.subFundListCopy.filter((subFund: SubFund) =>
        subFundsSet.has(String(subFund.releaseYear)),
      );
      console.log(filtredSubFundsAndScopes);
    } else {
      this.subFundList = this.subFundListCopy;
      this.investmentScopeList = this.investmentScopeListCopy;
    }
  }
  getCashflowListBasedOnSelectedTransactionNature(field: CashflowFields) {
    let res = [];
    if (!isNil(field.cashflowListFieldConfigurations)) {
      field.cashflowListFieldConfigurations.forEach((configuration) => {
        if (
          configuration?.currentTransactionTypeList != null &&
          configuration.currentTransactionTypeList.some((tr) => tr.code == this.cashflowData?.transactionNature?.code)
        ) {
          res = this.getCashflowListByTransactionNature(
            field,
            configuration.transactionTypeFilter,
            configuration.displayLabel,
          );
        }
      });
    }
    return res;
  }
  getCashflowListByTransactionNature(field: CashflowFields, transactionTypeFilter: any, displayLabel: string) {
    let res: any[] = field.derivedValueFromTheSameInstrument ? this.cashflowListByInstrument : this.cashflowList;
    if (transactionTypeFilter?.code) {
      res = res
        .filter((cashflow) => cashflow.transactionNature.code == transactionTypeFilter?.code)
        .map((cashflow) => {
          return this.cashflowFieldsService.addDisplayLabelToCashflow(cashflow, displayLabel);
        });
    }
    this.cashflowFieldsService.cashflowList = res;
    return res;
  }
  async intializeForexRates(cashflow: Cashflow) {
    this.intializeForexRateLabels(cashflow);
    if (this.cashflowData.enableAutoConversion) {
      await this.calculateForexRates(cashflow);
    }
  }
  async calculateForexRates(cashflow: Cashflow) {
    let closestForex = await firstValueFrom(
      this.investmentCashflowsService.getClosestForex(cashflow.date ?? new Date()),
    );

    this.cashflowData.forexRateICToFC = this.findMatchingRate(
      closestForex.rates,
      this.instrumentCurrency,
      this.fundCurrency,
    );

    this.cashflowData.forexRateICToCC = this.findMatchingRate(
      closestForex.rates,
      this.instrumentCurrency,
      this.companyCurrency,
    );
    console.log(this.cashflowData);
  }
  findMatchingRate(rates: any[], baseCurrency: string, targetCurrency: string): number | null {
    if (rates?.length && baseCurrency && targetCurrency) {
      const matchingRateWithTargetCurrency = rates.find((rate) => rate.currency?.name === targetCurrency);

      const matchingRateWithBaseCurrency = rates.find((rate) => rate.currency?.name === baseCurrency);

      if (
        matchingRateWithBaseCurrency != null &&
        matchingRateWithTargetCurrency != null &&
        matchingRateWithTargetCurrency.rate !== 0
      ) {
        return matchingRateWithBaseCurrency.rate / matchingRateWithTargetCurrency.rate;
      }
      if (baseCurrency == targetCurrency) return 1;
    }
    return 0;
  }
  intializeForexRateLabels(cashflow: Cashflow) {
    this.fundCurrency = cashflow?.fund?.currency != null ? cashflow.fund.currency : '';
    this.instrumentCurrency = cashflow?.instrument?.currency.name != null ? cashflow?.instrument?.currency.name : '';
    this.companyCurrency =
      cashflow?.instrument?.companyCurrency.name != null ? cashflow?.instrument?.companyCurrency.name : '';
    this.forexRateICToFCLabel = this.translate.instant(
      'CASHFLOW.CASHFLOW_DIALOG.FOREX_RATE_INSTRUMENT_CURRENCY_TO_FUND_CURRENCY',
    );
    this.forexRateICToFCLabel = this.forexRateICToFCLabel
      .replace('${IC}', this.instrumentCurrency != '' ? `(${this.instrumentCurrency})` : '')
      .replace('${FC}', this.fundCurrency != '' ? `(${this.fundCurrency})` : '');
    this.forexRateICToCCLabel = this.translate.instant(
      'CASHFLOW.CASHFLOW_DIALOG.FOREX_RATE_INSTRUMENT_CURRENCY_TO_COMPANY_CURRENCY',
    );
    this.forexRateICToCCLabel = this.forexRateICToCCLabel
      .replace('${IC}', this.instrumentCurrency != '' ? `(${this.instrumentCurrency})` : '')
      .replace('${CC}', this.companyCurrency != '' ? `(${this.companyCurrency})` : '');
  }
  onForexRateChange() {
    this.cashflowFieldsList.forEach((field) => {
      if (field.fieldType == 'MULTICURRENCY' && this.cashlowFieldsStateMap.get(field.label)?.displayed) {
        this.onAmountChange(this.getFieldValue(field.labelKey, 'INSTRUMENT'), field);
      }
    });
  }
}
export default CashflowDialogComponent;
