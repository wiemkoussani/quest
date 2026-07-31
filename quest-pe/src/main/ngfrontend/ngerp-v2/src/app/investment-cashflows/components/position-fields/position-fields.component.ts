import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { PositionFieldsState } from '../../models/position-fields-state';
import { Position } from '../../models/position';
import { PositionLinkTypeEnum } from '../../models/PositionLinkType.enum';
import { PositionFieldsService } from '../../services/position-fields.service';
import { PositionFieldData } from '../../models/position-field-data';
import { PositionService } from '../../services/position.service';
import { PositionFieldsConfigurationsMap } from '../../models/position-fields-map';
import { PositionMultiCurrencyList } from '../../models/position-multiCurrency-list';
import { FormGroup, UntypedFormBuilder } from '@angular/forms';
import { InstrumentTypeEnum } from '../../../instruments/models/instrument-type-enum';
import { TranslateService } from '@ngx-translate/core';
import { PageQuery } from 'models-lib';
import { InstrumentsService } from '../../../instruments/services/instruments.service';
import { PositionCalculationFilter } from '../../models/positionCalculation-filter';
import { PositionFields } from '../../models/PositionFields';
import { firstValueFrom } from 'rxjs';

@Component({
  selector: 'app-position-fields',
  templateUrl: './position-fields.component.html',
  styleUrls: ['./position-fields.component.css'],
})
export class PositionFieldsComponent implements OnInit {
  @Input() data: any;
  isLoading: boolean = false;
  changed: boolean = false;
  positionFieldsState: PositionFieldsState = new PositionFieldsState();
  positionCurrent: Position = new Position();
  positionBefore: Position = new Position();
  positionAfter: Position = new Position();
  positionGlobal: Position = new Position();
  intialPositionGlobal: Position = new Position();

  conversionCurrencies = [];
  selectedCurrency = '';
  _displayedFields = [];
  _uniqueDisplayedFields = [];

  displayFilter: boolean;
  filterForm: FormGroup;

  instrumentTypes = [];
  instrumentsList = [];

  set displayedFields(list: any[]) {
    this._displayedFields = list;
    this.amountDisplayedFields = list.filter((position) => position.positionType == 'AMOUNT');
    this.quantityDisplayedFields = list.filter((position) => position.positionType == 'QUANTITY');
  }

  get displayedFields(): any[] {
    return this._displayedFields;
  }
  set uniqueDisplayedFields(list: any[]) {
    this._uniqueDisplayedFields = list;
    this.amountUniqueDisplayedFields = list
      .filter((position) => position.positionType == 'AMOUNT')
      .sort((a, b) => a.sortRank - b.sortRank);
    this.quantityUniqueDisplayedFields = list
      .filter((position) => position.positionType == 'QUANTITY')
      .sort((a, b) => a.sortRank - b.sortRank);
  }

  get uniqueDisplayedFields(): any[] {
    return this._uniqueDisplayedFields;
  }

  amountDisplayedFields = [];
  amountUniqueDisplayedFields = [];

  quantityDisplayedFields = [];
  quantityUniqueDisplayedFields = [];

  fields: { [key: string]: PositionFieldData } = {};
  positionFieldsConfiguration: Map<string, string>;
  positionMultiCurrencyList: string[];
  currentCurrencyField: string;

  constructor(
    public featureToggleService: FeatureToggleService,
    private positionService: PositionService,
    private positionFieldsService: PositionFieldsService,
    private translate: TranslateService,
    private instrumentService: InstrumentsService,
    private fb: UntypedFormBuilder,
  ) {
    this.positionFieldsConfiguration = PositionFieldsConfigurationsMap.FieldLABELTOPROPERTY;
    this.positionMultiCurrencyList = PositionMultiCurrencyList.PositionMultiCurrencyList;
  }

  private _transactionNatureID: any;

  @Input() set transactionNatureID(value: any) {
    this._transactionNatureID = value;
    this.onTransactionNatureIDDataChanged(value);
  }

  private _cashflowData: any;

  @Input() set cashflowData(value: any) {
    this._cashflowData = value;
    this.onPositionSimulate(value);
  }

  async ngOnInit(): Promise<void> {
    this.intializeForm();
    await this.getGlobalPosition();
    this.initConversionCurrencies();
    this.setInstrumentTypes();
    this.getInstrumentsList();
  }

  async getGlobalPosition() {
    if (this.data?.isGlobal) {
      await this.getLastCashflowPosition();
    }
  }

  onTransactionNatureIDDataChanged(newValue: any): void {
    console.log('Parent data updated:', newValue);
    if (newValue) {
      this.positionFieldsService.getCashflowPositionFieldsLinkByTransactionNature(newValue).subscribe((res) => {
        console.log(res);
        this.displayedFields = res.filter((row) => row.positionField.active).map((row) => row.positionField);
        this.uniqueDisplayedFields = Array.from(
          new Map(
            res.filter((row) => row.positionField.active).map((row) => [row.positionField.label, row.positionField]),
          ).values(),
        );

        this.displayedFields.forEach((field) => {
          const key = field.labelKey;

          this.fields[key] = {
            before: 0,
            delta: 0,
            entityValue: field.entityValue || 0,
            labelKey: field.labelKey,
          };
        });
      });
    }
  }

  initPositionFields(position: any): void {
    this.positionFieldsService.getAllPositionFields().subscribe((res) => {
      console.log(res);
      this.displayedFields = res;

      this.displayedFields.forEach((field) => {
        const property = PositionFieldsConfigurationsMap.FieldLABELTOPROPERTY[field.label];
        const key = field.labelKey;

        if (property) {
          this.fields[key] = {
            before: 0,
            delta: 0,
            entityValue: position != null ? position[property] : 0,
            labelKey: field.labelKey,
          };
        }
      });
    });
  }

  getPositionFieldValue(position: Position, positionField: PositionFields) {
    let positionFieldsValueMap = this.createPositionFieldsValueMap(position);

    if (positionFieldsValueMap.has(positionField.id)) {
      if (positionField.positionType == 'AMOUNT') {
        if (this.selectedCurrency === 'IC') {
          return parseFloat(positionFieldsValueMap.get(positionField.id).amountIC);
        } else if (this.selectedCurrency === 'CC') {
          return parseFloat(positionFieldsValueMap.get(positionField.id).amountCC);
        } else if (this.selectedCurrency === 'FC') {
          return parseFloat(positionFieldsValueMap.get(positionField.id).amountFC);
        }
      } else {
        return typeof positionFieldsValueMap.get(positionField.id) === 'number'
          ? positionFieldsValueMap.get(positionField.id)
          : positionFieldsValueMap.get(positionField.id);
      }
    }
    return 0;
  }

  createPositionFieldsValueMap(position: Position) {
    let positionFieldsValueMap: Map<number, any> = new Map();
    position.positionFieldValues.forEach((value) => {
      if (value.positionField.positionType == 'AMOUNT') {
        positionFieldsValueMap.set(value.positionField.id, value.amountValue);
      }
      if (value.positionField.positionType == 'QUANTITY') {
        positionFieldsValueMap.set(value.positionField.id, value.quantityValue);
      }
    });
    return positionFieldsValueMap;
  }

  getPositionDeltaValue(positionField: PositionFields) {
    return (
      this.getPositionFieldValue(this.positionAfter, positionField) -
      this.getPositionFieldValue(this.positionBefore, positionField)
    );
  }

  initConversionCurrencies(): void {
    if (this.data.isGlobal) {
      this.conversionCurrencies = [
        { label: 'Company CCY', value: 'CC' },
        { label: 'Fund CCY', value: 'FC' },
      ];
      if (this.positionGlobal.instrumentsWithTheSameCurrency) {
        this.conversionCurrencies = [
          { label: 'Instrument CCY', value: 'IC' },
          { label: 'Company CCY', value: 'CC' },
          { label: 'Fund CCY', value: 'FC' },
        ];
      }
      this.selectedCurrency = 'FC';
      this.currentCurrencyField = 'amountFC';
    } else {
      this.conversionCurrencies = [
        { label: 'Instrument CCY', value: 'IC' },
        { label: 'Company CCY', value: 'CC' },
        { label: 'Fund CCY', value: 'FC' },
      ];
      this.selectedCurrency = 'IC';
      this.currentCurrencyField = 'amountIC';
    }
  }

  isDisplayed(key: string): boolean {
    return (
      this.positionFieldsState[key] == PositionLinkTypeEnum.ADD ||
      this.positionFieldsState[key] == PositionLinkTypeEnum.REDUCE ||
      this.positionFieldsState[key] == PositionLinkTypeEnum.FORMULA
    );
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  getBeforePosition() {
    this.positionService.getCashflowBeforePosition(this._cashflowData).subscribe((res) => {
      console.log('this.positionBefore', res);
      this.positionBefore.convertTo(res);
      this.onTransactionNatureIDDataChanged(this._cashflowData.transactionNature?.id);
    });
  }

  async getLastCashflowPosition() {
    if (this.data?.isGlobal && this.data?.dealId) {
      const res = await firstValueFrom(this.positionService.getGlobalPosition(this.data.dealId));
      this.positionGlobal = res;
      this.intialPositionGlobal = res;
      this.initPositionFields(this.positionGlobal);
    }
  }

  onPositionSimulate(cashflowData: any) {
    this.isLoading = true;
    this.getBeforePosition();
    this.positionService.calculatePositionByCashflow(cashflowData).subscribe(
      (res) => {
        this.positionAfter = res;
        this.isLoading = false;
      },
      (err) => {
        this.isLoading = false;
      },
    );
  }

  changeCurrencies(event) {
    switch (this.selectedCurrency) {
      case 'IC':
        this.currentCurrencyField = 'amountIC';
        break;
      case 'FC':
        this.currentCurrencyField = 'amountFC';
        break;
      case 'CC':
        this.currentCurrencyField = 'amountCC';
        break;
    }
  }

  closeSideBar() {
    this.displayFilter = false;
  }
  intializeForm() {
    this.filterForm = this.fb.group({
      endDate: [],
      instrumentType: [[]],
      instruments: [[]],
    });

    console.log('filter form', this.filterForm);
  }
  onResetFilter() {
    this.intializeForm();
    this.closeSideBar();
    this.positionGlobal = this.intialPositionGlobal;
  }

  async recalculatePositionBasedOnFilterValues() {
    let positionCalculationFilter = new PositionCalculationFilter();
    positionCalculationFilter.dealId = this.data.dealId;
    positionCalculationFilter.date = this.filterForm.value.endDate;
    positionCalculationFilter.instrumentIds = this.filterForm.value.instruments.map((element) => {
      return element.id;
    });
    positionCalculationFilter.instrumentTypes = this.filterForm.value.instrumentType.map((element) => {
      return element.value;
    });
    let res = await firstValueFrom(this.positionService.recalculatePositionBasedOnFilter(positionCalculationFilter));
    this.positionGlobal = res;
  }
  async onFilterClick() {
    await this.recalculatePositionBasedOnFilterValues();
    this.initConversionCurrencies();
    this.closeSideBar();
  }

  setInstrumentTypes() {
    let translationData = this.translate.instant('INSTRUMENT');
    this.instrumentTypes = [
      {
        value: InstrumentTypeEnum.ACTION,
        label: translationData.TYPE.ACTION,
      },
      {
        value: InstrumentTypeEnum.BOND,
        label: translationData.TYPE.BOND,
      },
      {
        value: InstrumentTypeEnum.LOAN,
        label: translationData.TYPE.LOAN,
      },
      {
        value: InstrumentTypeEnum.OBLIGATION,
        label: translationData.TYPE.OBLIGATION,
      },
      {
        value: InstrumentTypeEnum.GRANT,
        label: translationData.TYPE.GRANT,
      },
      {
        value: InstrumentTypeEnum.INVEST_VEHICLE_ACTION,
        label: translationData.TYPE.INVEST_VEHICLE_ACTION,
      },
      {
        value: InstrumentTypeEnum.OFF_BALANCE_SHEET,
        label: translationData.TYPE.OFF_BALANCE_SHEET,
      },
    ];
  }

  getInstrumentsList() {
    if (this.data.companyId) {
      this.instrumentService.companyId = this.data.companyId;
    } else this.instrumentService.companyId = null;
    this.instrumentService.getInstrumentPage(new PageQuery(1, 99999, 0)).subscribe((res) => {
      this.instrumentsList = res.results;
    });
  }
}
