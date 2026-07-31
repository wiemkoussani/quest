import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { InstrumentsService } from '../../services/instruments.service';
import { FundParameters } from 'src/app/fund/models/fund-parameters';
import { FundProfileService } from 'src/app/fund/services/fund-profile.service';
import { Currency, STableConfig, TableColumn } from 'models-lib';
import { NominalValue } from '../../models/nominal-value';
import { VotingRight } from '../../models/voting-right';
import { Option } from '../../models/option';
import { InterestDueDate } from '../../models/interest-due-date';
import { RepaymentDate } from '../../models/repayment-date';
import { INTRO_CONFIG_PIPELINE, Window, WindowConfig, WindowConfigService, WindowService } from 'window-lib';
import { NominalValueComponent } from '../standard-characteristic/nominal-value/nominal-value.component';
import { VotingRightComponent } from '../standard-characteristic/voting-right/voting-right.component';
import { OptionComponent } from '../standard-characteristic/option/option.component';
import { InterestDueDateComponent } from '../standard-characteristic/interest-due-date/interest-due-date.component';
import { RepaymentDateComponent } from '../standard-characteristic/repayment-date/repayment-date.component';
import { ConversionTermsComponent } from '../standard-characteristic/conversion-terms/conversion-terms.component';
import { InstrumentTermsComponent } from '../standard-characteristic/instrument-terms/instrument-terms.component';
import { InvestVehiculeVotingRightsComponent } from '../standard-characteristic/invest-vehicule-voting-rights/invest-vehicule-voting-rights.component';
import { InvestVehicleVotingRight } from '../../models/invest-vehicule-voting-right';
import { SpecialRightsAndTerms } from '../../models/special-rights-and-terms';
import { GrantCharacteristicsComponent } from '../standard-characteristic/grant-characteristics/grant-characteristics.component';
import { SpecialRightsAndTermsComponent } from '../standard-characteristic/special-rights-and-terms/special-rights-and-terms.component';
import { OtherInfo } from '../../models/other-info';
import { SpecificCharacteristicsComponent } from '../specific-characteristics/specific-characteristics.component';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { InstrumentTypeEnum } from '../../models/instrument-type-enum';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { isNil } from 'lodash';
import { InvestmentCashflowsService } from '../../../investment-cashflows/services/investment-cashflows.service';

@Component({
  selector: 'app-instrument-edit',
  templateUrl: './instrument-edit.component.html',
  styleUrls: ['./instrument-edit.component.css'],
})
export class InstrumentEditComponent extends Window implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @ViewChild(ConversionTermsComponent)
  conversionTermsComponent!: ConversionTermsComponent;
  @ViewChild(SpecificCharacteristicsComponent)
  specificCharacteristicsComponent!: SpecificCharacteristicsComponent;
  @ViewChild(InstrumentTermsComponent)
  instrumentTermComponent!: InstrumentTermsComponent;
  @ViewChild(GrantCharacteristicsComponent)
  grantCharacteristicsComponent!: GrantCharacteristicsComponent;
  activeIndex = 0;

  instrument: any;
  submitted: boolean;
  instrumentTypes = [];
  translationData: any;
  currencyParameters: any[];
  sTableConfig: STableConfig = {
    includeVisibilityModification: false,
    includePagination: false,
    includeSort: false,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };
  nominalValueTableColumns: TableColumn[] = [];
  votingRightsTableColumns: TableColumn[] = [];
  optionsTableColumns: TableColumn[] = [];
  interestDueDatesTableColumns: TableColumn[] = [];
  repaymentDatesTableColumns: TableColumn[] = [];
  specialRightsAndTermsTableColumns: TableColumn[] = [];
  investVehicleVotingRightTableColumns: TableColumn[] = [];
  selectedInstrumentLabel: any;
  hasRelatedCashflows: boolean;
  instrumentBaseName: string;

  constructor(
    private instrumentsService: InstrumentsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private fundProfileService: FundProfileService,
    sharedService: SharedAuditService,
    private translate: TranslateService,
    public featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private cashflowService: InvestmentCashflowsService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.setTranslationData();
    this.setInstrumentTypes();
    this.setParameters();
    this.setTableColumns();
    this.getInstrumentByType();
  }

  setInstrumentTypes() {
    this.instrumentTypes = [
      {
        value: InstrumentTypeEnum.ACTION,
        label: this.translationData.TYPE.ACTION,
      },
      {
        value: InstrumentTypeEnum.BOND,
        label: this.translationData.TYPE.BOND,
      },
      {
        value: InstrumentTypeEnum.LOAN,
        label: this.translationData.TYPE.LOAN,
      },
      {
        value: InstrumentTypeEnum.OBLIGATION,
        label: this.translationData.TYPE.OBLIGATION,
      },
      {
        value: InstrumentTypeEnum.GRANT,
        label: this.translationData.TYPE.GRANT,
      },
      {
        value: InstrumentTypeEnum.INVEST_VEHICLE_ACTION,
        label: this.translationData.TYPE.INVEST_VEHICLE_ACTION,
      },
      {
        value: InstrumentTypeEnum.OFF_BALANCE_SHEET,
        label: this.translationData.TYPE.OFF_BALANCE_SHEET,
      },
    ];
  }

  onInstrumentTypeSelect(event: any) {
    this.instrument.instrumentType = event.value;
  }

  clearInstrumentType() {
    this.instrument.instrumentType = null;
    this.selectedInstrumentLabel = null;
  }

  initInstrumentType() {
    if (this.instrument.instrumentType != null) {
      this.selectedInstrumentLabel = this.instrumentTypes.find((i) => i.value === this.instrument.instrumentType);
    }
    console.log(this.instrument.id);
  }

  inithasRelatedCashflows() {
    this.cashflowService.existsByInstrumentId(this.instrument.id).subscribe((res: boolean) => {
      this.hasRelatedCashflows = res;
    });
  }

  setParameters() {
    this.fundProfileService.getParameters().subscribe((res) => {
      let fundParameters: FundParameters = { ...res };
      this.currencyParameters = fundParameters.currency;
    });
  }

  isValidSave(): boolean {
    return this.isValidName() && this.isValidType() && this.isValidCompany();
  }

  setTranslationData() {
    this.translationData = this.translate.instant('INSTRUMENT');
  }

  isValidName() {
    return !isNil(this.instrument) && !isNil(this.instrument.name) && this.isNotWhiteSpace(this.instrument.name);
  }

  isValidType() {
    return !isNil(this.instrument) && !isNil(this.instrument.instrumentType);
  }

  isValidCompany() {
    return !isNil(this.instrument) && !isNil(this.instrument.company);
  }

  isNotWhiteSpace(str: string): boolean {
    return str.trim() !== '';
  }

  saveInstrument() {
    this.instrument.name = this.instrumentBaseName;
    if (this.instrument?.shortCode) {
      this.instrument.name = `${this.instrumentBaseName} _ ${this.instrument.shortCode}`;
    }
    this.submitted = true;
    if (!this.isValidSave()) {
      return;
    }
    if (!this.isGrantInstrument() && !this.isOffBalanceSheetInstrument()) {
      this.specificCharacteristicsComponent.updateSpecificCharacteristics();
    }
    switch (this.data.type) {
      case 'ACTION':
        this.instrumentsService.updateActionInstrument(this.instrument).subscribe(() => {
          this.dataChangeEvent.emit(this.instrument);
          this.closeEvent.emit();
        });
        break;

      case 'OBLIGATION':
        this.instrumentsService.updateObligationInstrument(this.instrument).subscribe(() => {
          this.dataChangeEvent.emit(this.instrument);
        });
        break;

      case 'LOAN':
        this.instrumentsService.updateLoanInstrument(this.instrument).subscribe(() => {
          this.dataChangeEvent.emit(this.instrument);
        });
        break;

      case 'BOND':
        this.updateConversionTerms();
        this.instrumentsService.updateBondInstrument(this.instrument).subscribe(() => {
          this.dataChangeEvent.emit(this.instrument);
        });
        break;

      case 'INVEST_VEHICLE_ACTION':
        this.updateInstrumentTerm();
        this.instrumentsService.updateInvestVehicleActionInstrument(this.instrument).subscribe(() => {
          this.dataChangeEvent.emit(this.instrument);
        });
        break;
      case 'GRANT':
        this.updateGrantCharacteristics();
        this.instrumentsService.updateGrantInstrument(this.instrument).subscribe(() => {
          this.dataChangeEvent.emit(this.instrument);
        });
        break;
      case 'OFF_BALANCE_SHEET':
        this.instrumentsService.updateOffBalanceSheetInstrument(this.instrument).subscribe(() => {
          this.dataChangeEvent.emit(this.instrument);
        });
        break;
    }
    this.closeEvent.emit();
  }

  setTableColumns() {
    this.nominalValueTableColumns = this.getNominalValueTableColumns();
    this.votingRightsTableColumns = this.getVotingRightsTableColumns();
    this.optionsTableColumns = this.getOptionsTableColumns();
    this.interestDueDatesTableColumns = this.getInterestDueDatesTableColumns();
    this.repaymentDatesTableColumns = this.getRepaymentDatesTableColumns();
    this.specialRightsAndTermsTableColumns = this.getSpecialRightsAndTermsTableColumns();
    this.investVehicleVotingRightTableColumns = this.getInvestVehicleVotingRightTableColumns();
  }

  getNominalValueTableColumns() {
    if (this.isActionInstrument()) {
      return [
        new TableColumn(this.translationData.TABLE.FROM, 'fromDate', 'fromDate'),
        new TableColumn(this.translationData.TABLE.TO, 'toDate', 'toDate'),
        new TableColumn(this.translationData.TABLE.NOMINAL_VALUE, 'nominalValue', 'nominalValue'),
        new TableColumn(this.translationData.TABLE.SHARE_VALUE, 'valueShare', 'valueShare'),
      ];
    } else if (this.isObligationInstrument() || this.isBondInstrument()) {
      return [
        new TableColumn(this.translationData.TABLE.FROM, 'fromDate', 'fromDate'),
        new TableColumn(this.translationData.TABLE.TO, 'toDate', 'toDate'),
        new TableColumn(this.translationData.TABLE.NOMINAL_VALUE, 'nominalValue', 'nominalValue'),
        new TableColumn(this.translationData.TABLE.COMMENTS, 'comments', 'comments'),
      ];
    }
  }

  getVotingRightsTableColumns() {
    return [
      new TableColumn(this.translationData.TABLE.FROM, 'fromDate', 'fromDate'),
      new TableColumn(this.translationData.TABLE.TO, 'toDate', 'toDate'),
      new TableColumn(this.translationData.TABLE.VOTING_RIGHTS_PER_SHARE, 'votingRightPerShare', 'votingRightPerShare'),
    ];
  }

  getOptionsTableColumns() {
    return [
      new TableColumn(this.translationData.TABLE.ISSUER, 'issuer', 'issuer'),
      new TableColumn(this.translationData.TABLE.OPTION_TYPE, 'optionType', 'optionType'),
      new TableColumn(this.translationData.TABLE.FROM, 'fromDate', 'fromDate'),
      new TableColumn(this.translationData.TABLE.TO, 'toDate', 'toDate'),
      new TableColumn(this.translationData.TABLE.CALCULATION_FORMULA, 'calculationFormula', 'calculationFormula'),
      new TableColumn(this.translationData.TABLE.COUNTERPARTY_OPTION, 'optionCounterParty.name', 'optionCounterParty'),
    ];
  }

  getInterestDueDatesTableColumns() {
    return [
      new TableColumn(this.translationData.TABLE.RATE_TYPE, 'rateType', 'rateType'),
      new TableColumn(this.translationData.TABLE.RATE, 'rate', 'rate'),
      new TableColumn(this.translationData.TABLE.FROM, 'fromDate', 'fromDate'),
      new TableColumn(this.translationData.TABLE.TO, 'toDate', 'toDate'),
      new TableColumn(this.translationData.TABLE.PERIODICITY, 'periodicity', 'periodicity'),
      new TableColumn(this.translationData.TABLE.COMMENTS, 'comments', 'comments'),
    ];
  }

  getRepaymentDatesTableColumns() {
    let repaymentDatesTableColumns = [
      new TableColumn(this.translationData.TABLE.AMORTISATION_TYPE, 'amortizationType', 'amortizationType'),
      new TableColumn(this.translationData.TABLE.FROM, 'fromDate', 'fromDate'),
      new TableColumn(this.translationData.TABLE.TO, 'toDate', 'toDate'),
      new TableColumn(this.translationData.TABLE.PERIODICITY, 'periodicityEnum', 'periodicityEnum'),
      new TableColumn(this.translationData.TABLE.GRACE_PERIOD_FROM, 'gracePeriodFromDate', 'gracePeriodFromDate'),
      new TableColumn(this.translationData.TABLE.GRACE_PERIOD_TO, 'gracePeriodToDate', 'gracePeriodToDate'),
      new TableColumn(this.translationData.TABLE.COMMENTS, 'comments', 'comments'),
    ];

    if (this.isLoanInstrument()) {
      repaymentDatesTableColumns.push(new TableColumn(this.translationData.TABLE.KPI_OR_MILESTONES, 'kpi', 'kpi'));
    }
    return repaymentDatesTableColumns;
  }

  getSpecialRightsAndTermsTableColumns() {
    return [
      new TableColumn(this.translationData.TABLE.TYPE_OF_SPECIAL_RIGHT, 'specialRightType', 'specialRightType'),
      new TableColumn(this.translationData.TABLE.SPECIAL_RIGHTS_COMMENTS, 'specialRightComment', 'specialRightComment'),
      new TableColumn(this.translationData.TABLE.TYPE_OF_SPECIAL_TERMS, 'specialTermType', 'specialTermType'),
      new TableColumn(this.translationData.TABLE.COMMENTS, 'specialTermComment', 'specialTermComment'),
    ];
  }

  getInvestVehicleVotingRightTableColumns() {
    return [
      new TableColumn(
        this.translationData.TABLE.STANDARD_VOTING_RIGHTS,
        'standardVotingRightPerUnit',
        'standardVotingRightPerUnit',
      ),
      new TableColumn(this.translationData.TABLE.OTHER, 'other', 'other'),
    ];
  }

  addNominalValue() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: 'Add nominal value',
    };
    let windowConf = { ...INSTRUMENT_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.nominalValue;
    let data = { instrumentType: this.data.type, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(NominalValueComponent, data, this.windowConfigService.createConfig(windowConf, 'Add nominal value'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((nominalValue) => {
          this.instrument.nominalValues.push(nominalValue);
        });
      });
  }

  addVotingRight() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: 'Add voting right',
    };
    let windowConf = { ...INSTRUMENT_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.votingRights;
    let data = { instrumentType: this.data.type, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(VotingRightComponent, data, this.windowConfigService.createConfig(windowConf, 'Add voting right'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((votingRight) => {
          this.instrument.votingRights.push(votingRight);
        });
      });
  }

  addOption() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: 'Add option',
    };
    let windowConf = { ...INSTRUMENT_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.optionCharacteristics;
    let data = { instrumentType: this.data.type, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(OptionComponent, data, this.windowConfigService.createConfig(windowConf, 'Add option'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((option) => {
          this.instrument.options.push(option);
        });
      });
  }

  addInterestDueDate() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: 'Add interest due date',
    };
    let windowConf = { ...INSTRUMENT_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addInstrumentDueDate;
    let data = { instrumentType: this.data.type, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(
        InterestDueDateComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Add interest due date'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((interestDueDate) => {
          this.instrument.interestDueDates.push(interestDueDate);
        });
      });
  }

  addRepaymentDate() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: 'Add repayment date',
    };
    let windowConf = { ...INSTRUMENT_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addRepaymentDateInstrument;
    let data = { instrumentType: this.data.type, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(RepaymentDateComponent, data, this.windowConfigService.createConfig(windowConf, 'Add repayment date'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((repaymentDate) => {
          this.instrument.repaymentDates.push(repaymentDate);
        });
      });
  }

  addInvestVehiculeVotingRight() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: 'Add voting right',
    };
    let data = { instrumentType: this.data.type, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(
        InvestVehiculeVotingRightsComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_ADD_CONFIG, 'Add voting right'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((investVehicleVotingRight) => {
          this.instrument.investVehicleVotingRights.push(investVehicleVotingRight);
        });
      });
  }

  addSpecialRightsAndTerm() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: 'Add special right and term',
    };
    let data = { instrumentType: this.data.type, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(
        SpecialRightsAndTermsComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_ADD_CONFIG, 'Add special right and term'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((specialRightsAndTerm) => {
          this.instrument.specialRightsAndTerms.push(specialRightsAndTerm);
        });
      });
  }

  updateNominalValue(nominalValue: NominalValue, index: number) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update nominal value',
    };
    let nominalValueCopy: NominalValue = { ...nominalValue };
    let data = {
      nominalValue: nominalValueCopy,
      instrumentType: this.data.type,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    let windonConf = { ...INSTRUMENT_UPDATE_CONFIG };
    windonConf.tutoInfo = INTRO_CONFIG_PIPELINE.nominalValue;
    this.windowService
      .openWindow(
        NominalValueComponent,
        data,
        this.windowConfigService.createConfig(windonConf, 'Update nominal value'),
      )
      .then((updateWindow) => {
        updateWindow.onDataChange.subscribe((nominalValue) => {
          this.instrument.nominalValues[index] = nominalValue;
        });
      });
  }

  OnDeleteNominalValue(index: number) {
    this.instrument.nominalValues.splice(index, 1);
  }

  updateVotingRights(votingRight: VotingRight, index: number) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update voting right',
    };
    let votingRightCopy: VotingRight = { ...votingRight };
    let data = {
      votingRight: votingRightCopy,
      instrumentType: this.data.type,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindow(
        VotingRightComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_UPDATE_CONFIG, 'Update voting right'),
      )
      .then((updateWindow) => {
        updateWindow.onDataChange.subscribe((votingRight) => {
          this.instrument.votingRights[index] = votingRight;
        });
      });
  }

  OnDeleteVotingRights(index: number) {
    this.instrument.votingRights.splice(index, 1);
  }

  updateOption(option: Option, index: number) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update option',
    };
    let optionCopy: Option = { ...option };
    let data = {
      option: optionCopy,
      instrumentType: this.data.type,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindow(
        OptionComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_UPDATE_CONFIG, 'Update option'),
      )
      .then((updateWindow) => {
        updateWindow.onDataChange.subscribe((option) => {
          this.instrument.options[index] = option;
        });
      });
  }

  OnDeleteOption(index: number) {
    this.instrument.options.splice(index, 1);
  }

  updateInterestDueDate(interestDueDate: InterestDueDate, index: number) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update interest due date',
    };
    let interestDueDateCopy: InterestDueDate = { ...interestDueDate };
    let data = {
      interestDueDate: interestDueDateCopy,
      instrumentType: this.data.type,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindow(
        InterestDueDateComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_UPDATE_CONFIG, 'Update interest due date'),
      )
      .then((updateWindow) => {
        updateWindow.onDataChange.subscribe((interestDueDate) => {
          this.instrument.interestDueDates[index] = interestDueDate;
        });
      });
  }

  OnDeleteInterestDueDate(index: number) {
    this.instrument.interestDueDates.splice(index, 1);
  }

  updateRepaymentDate(repaymentDate: RepaymentDate, index: number) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update repayment date',
    };
    let repaymentDateCopy: RepaymentDate = { ...repaymentDate };
    let data = {
      repaymentDate: repaymentDateCopy,
      instrumentType: this.data.type,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindow(
        RepaymentDateComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_UPDATE_CONFIG, 'Update repayment date'),
      )
      .then((updateWindow) => {
        updateWindow.onDataChange.subscribe((repaymentDate) => {
          this.instrument.repaymentDates[index] = repaymentDate;
        });
      });
  }

  updateInvestVehiculeVotingRight(investVehicleVotingRight: InvestVehicleVotingRight, index: number) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update voting right',
    };
    let investVehicleVotingRightCopy: InvestVehicleVotingRight = {
      ...investVehicleVotingRight,
    };
    let data = {
      investVehicleVotingRight: investVehicleVotingRightCopy,
      instrumentType: this.data.type,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindow(
        InvestVehiculeVotingRightsComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_UPDATE_CONFIG, 'Update voting right'),
      )
      .then((updateWindow) => {
        updateWindow.onDataChange.subscribe((investVehicleVotingRight) => {
          this.instrument.investVehicleVotingRights[index] = investVehicleVotingRight;
        });
      });
  }

  OnDeleteInvestVehiculeVotingRight(index: number) {
    this.instrument.investVehicleVotingRights.splice(index, 1);
  }

  updateSpecialRightsAndTerm(specialRightsAndTerm: SpecialRightsAndTerms, index: number) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update special right and term',
    };
    let specialRightsAndTermCopy: SpecialRightsAndTerms = {
      ...specialRightsAndTerm,
    };
    let data = {
      specialRightsAndTerms: specialRightsAndTermCopy,
      instrumentType: this.data.type,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindow(
        SpecialRightsAndTermsComponent,
        data,
        this.windowConfigService.createConfig(INSTRUMENT_UPDATE_CONFIG, 'Update special right and term'),
      )
      .then((updateWindow) => {
        updateWindow.onDataChange.subscribe((specialRightsAndTerm) => {
          this.instrument.specialRightsAndTerms[index] = specialRightsAndTerm;
        });
      });
  }

  OnDeleteSpecialRightsAndTerm(index: number) {
    this.instrument.specialRightsAndTerms.splice(index, 1);
  }

  updateConversionTerms() {
    if (this.conversionTermsComponent) {
      this.conversionTermsComponent.updateConversionTerms();
    }
  }

  updateInstrumentTerm() {
    if (this.instrumentTermComponent) {
      this.instrumentTermComponent.updateInstrumentTerm();
    }
  }

  updateGrantCharacteristics() {
    if (this.grantCharacteristicsComponent) {
      this.grantCharacteristicsComponent.updateGrantCharacteristics();
    }
  }

  isActionInstrument(): Boolean {
    return this.data?.type === 'ACTION';
  }

  isObligationInstrument(): Boolean {
    return this.data?.type === 'OBLIGATION';
  }

  isLoanInstrument(): Boolean {
    return this.data?.type === 'LOAN';
  }

  isBondInstrument(): Boolean {
    return this.data?.type === 'BOND';
  }

  isInvestVehiculeActionInstrument(): Boolean {
    return this.data?.type === 'INVEST_VEHICLE_ACTION';
  }

  isGrantInstrument(): Boolean {
    return this.data?.type === 'GRANT';
  }

  isOffBalanceSheetInstrument(): Boolean {
    return this.data?.type === 'OFF_BALANCE_SHEET';
  }

  cancel() {
    this.closeEvent.emit();
  }

  updateCompanyCurrency($event: Event) {
    this.instrument.companyCurrency = event;
  }

  private getInstrumentByType() {
    switch (this.data.type) {
      case 'ACTION':
        this.instrumentsService.getActionInstrument(this.data.instrumentId).subscribe((instrument) => {
          this.instrument = instrument;
          this.getInstrumentBaseName();
          this.initInstrumentType();
          this.inithasRelatedCashflows();
        });
        break;

      case 'OBLIGATION':
        this.instrumentsService.getObligationInstrument(this.data.instrumentId).subscribe((instrument) => {
          this.instrument = instrument;
          this.getInstrumentBaseName();
          this.initInstrumentType();
          this.inithasRelatedCashflows();
        });
        break;

      case 'LOAN':
        this.instrumentsService.getLoanInstrument(this.data.instrumentId).subscribe((instrument) => {
          this.instrument = instrument;
          this.getInstrumentBaseName();
          this.initInstrumentType();
          this.inithasRelatedCashflows();
        });
        break;

      case 'BOND':
        this.instrumentsService.getBondInstrument(this.data.instrumentId).subscribe((instrument) => {
          this.instrument = instrument;
          this.getInstrumentBaseName();
          this.initInstrumentType();
          this.inithasRelatedCashflows();
        });
        break;

      case 'INVEST_VEHICLE_ACTION':
        this.instrumentsService.getInvestVehicleActionInstrument(this.data.instrumentId).subscribe((instrument) => {
          this.instrument = instrument;
          this.getInstrumentBaseName();
          this.initInstrumentType();
          this.inithasRelatedCashflows();
        });
        break;

      case 'GRANT':
        this.instrumentsService.getGrantInstrument(this.data.instrumentId).subscribe((instrument) => {
          this.instrument = instrument;
          this.getInstrumentBaseName();
          this.initInstrumentType();
          this.inithasRelatedCashflows();
          if (this.instrument.otherInfo == null) {
            this.instrument.otherInfo = new OtherInfo();
          }
        });
        break;

      case 'OFF_BALANCE_SHEET':
        this.instrumentsService.getOffBalanceSheetInstrument(this.data.instrumentId).subscribe((instrument) => {
          this.instrument = instrument;
          this.getInstrumentBaseName();
          this.initInstrumentType();
          this.inithasRelatedCashflows();
          if (this.instrument.otherInfo == null) {
            this.instrument.otherInfo = new OtherInfo();
          }
        });
        break;
    }
  }
  uploadFinishedEvent($event) {
    console.log('finsihed');
    if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
      this.instrument.documents.forEach((file) => {
        file.relatedTo = [];
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      });
    }
  }

  private getInstrumentBaseName() {
    if (this.instrument?.shortCode) {
      let baseShortCode = ` _ ${this.instrument?.shortCode}`;
      if (this.instrument.name.endsWith(baseShortCode)) {
        this.instrumentBaseName = this.instrument.name.slice(0, -baseShortCode.length);
      } else {
        this.instrumentBaseName = this.instrument.name;
      }
    } else {
      this.instrumentBaseName = this.instrument.name;
    }
  }
}
