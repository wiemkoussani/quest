import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { EsgService } from '../../../../services/esg.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { WindowConfigService, WindowService } from 'window-lib';
import { INVESTOR_DETAILS_CONFIG } from '../../../../../investors/investors.config';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService } from 'utils-lib';
import { AddImpactAccidentComponent } from '../add-impact-accident/add-impact-accident.component';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';
import { AddImpactIndicatorComponent } from '../add-impact-indicator/add-impact-indicator.component';
import { ImpactDataIndicatorValue } from '../../../../models/impact-data-indicator-value';
import { ImpactAccident } from '../../../../models/impact-accident';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'classic-impact',
  templateUrl: './classic-impact.component.html',
  styleUrls: ['./classic-impact.component.css'],
})
export class ClassicImpactComponent extends AuditComponent implements OnInit {
  @ViewChild('indicatorTable', { static: false }) tableIndicator: Table;
  @ViewChild('accidentTable', { static: false }) tableAccident: Table;

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();
  @Output() duplicate: EventEmitter<any> = new EventEmitter();
  @Output() getImpact: EventEmitter<any> = new EventEmitter();

  data: any;
  dealId: number = -1;

  companyId: number = -1;
  company: any;

  impactId: number;
  financialSector: string;
  operation: string;

  companyParams: any;
  years: any[] = [];

  windowTitle: string;

  colsOtherIndicator: any[];
  colsImpactAccidents: any[];

  selectedLocalCurrency: any = null;
  selectedYear: any = null;

  otherIndicators: ImpactDataIndicatorValue[] = [];
  impactAccidents: ImpactAccident[] = [];

  classicImpact: any = {};
  previousNext: any;
  displayNavigation: boolean = false;
  originalYear: number;

  submitted: boolean;

  indicatorFilterWord: string;
  indicatorFilterFields: any[] = ['indicator.name', 'value'];
  accidentFilterWord: string;
  accidentFilterFields: any[] = ['indicator.accidentType', 'numberOfAccident', 'comment'];
  previousValue: string = '';
  headers: any;
  componentName: any;

  constructor(
    private translateService: TranslateService,
    private windowConfigService?: WindowConfigService,
    private esgService?: EsgService,
    private globalMessageService?: GlobalMessageService,
    private windowService?: WindowService,
    private filterService?: FilterService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
    sharedAuditService?: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.translateService.get('TABLE').subscribe((res) => {
      this.headers = res;
    });
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit(): void {
    this.setColumns();
    this.extractDataFromInput();
    this.setYearsParameters();
    this.initializeClassicImpact();
  }

  setColumns() {
    this.colsOtherIndicator = [{ header: this.headers.NAME }, { header: this.headers.VALUE }];
    this.colsImpactAccidents = [
      { header: this.headers.ACCIDENT_TYPE },
      { header: this.headers.NUMBER_ACCIDENTS },
      { header: this.headers.COMMENTS },
    ];
  }

  extractDataFromInput() {
    this.dealId = this.data.dealId;
    this.companyId = this.data.companyId;
    this.operation = this.data.operation;
    this.impactId = this.data.impactId;
    this.companyParams = this.data.companyParams;
    this.company = this.data.company;
  }

  setYearsParameters() {
    for (let i: number = 1970; i <= 2027; i++) {
      let y: any = {};
      y.displayName = i.toString();
      y.original = i;
      this.years.unshift(y);
    }
  }

  initializeClassicImpact() {
    switch (this.operation) {
      case 'add': {
        this.windowTitle = this.componentName.ADD_CLASSIC_IMPACT;
        this.financialSector = this.companyParams.financialSector.value;
        break;
      }
      case 'edit': {
        this.windowTitle = this.componentName.EDIT_CLASSIC_IMPACT;
        this.getClassicImpactById();
        this.getImpactById();
        this.displayNavigation = true;
        break;
      }
      case 'duplicate': {
        this.windowTitle = this.componentName.EDIT_CLASSIC_IMPACT;
        this.classicImpact = this.data.classicImpact;
        if (this.classicImpact.currency != null) {
          let entry: any = {};
          entry.displayName = this.classicImpact.currency.name;
          entry.original = this.classicImpact.currency;
          this.selectedLocalCurrency = entry;
        }
        this.financialSector = this.classicImpact.financialSector.value;
        this.otherIndicators = this.classicImpact.otherIndicators;
        this.impactAccidents = this.classicImpact.impactAccidents;
        break;
      }
    }
  }

  getClassicImpactById() {
    this.esgService.getClassicImpactById(this.impactId).subscribe((res) => {
      this.classicImpact = res;

      let entry: any = {};
      entry.displayName = res.currency.name;
      entry.original = res.currency;
      this.selectedLocalCurrency = entry;
      this.financialSector = res.financialSector.value;

      let year: any = {};
      year.displayName = res.year.toString();
      year.original = res.year;
      this.selectedYear = year;

      this.originalYear = res.year;

      this.otherIndicators = res.otherIndicators;
      this.impactAccidents = res.impactAccidents;
    });
  }

  getImpactById() {
    this.esgService.getImpactById(this.impactId).subscribe((res) => {
      this.previousNext = res;
    });
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  addImpactAccident() {
    this.editImpactAccident();
  }

  editImpactAccident(accident?, index?: number) {
    let title: string;
    if (accident != null) {
      title = this.componentName.EDIT_IMPACT_ACCIDENT;
    } else {
      title = this.componentName.ADD_IMPACT_ACCIDENT;
    }
    this.windowService
      .openWindowDeprecated(
        AddImpactAccidentComponent,
        accident,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, title),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          if (accident != null) {
            this.impactAccidents[index] = res;
          } else {
            this.impactAccidents.push(res);
          }
        });
      });
  }

  addImpactIndicator() {
    this.editImpactIndicator();
  }

  editImpactIndicator(indicator?, index?: number) {
    let title: string;
    if (indicator != null) {
      title = this.componentName.EDIT_IMPACT_INDICATOR;
    } else {
      title = this.componentName.ADD_IMPACT_INDICATOR;
    }
    this.windowService
      .openWindowDeprecated(
        AddImpactIndicatorComponent,
        indicator,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, title),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          if (indicator != null) {
            this.otherIndicators[index] = res;
          } else {
            this.otherIndicators.push(res);
          }
        });
      });
  }

  checkIfImpactDataExist() {
    if (!isNil(this.dealId)) {
      this.esgService.checkIfImpactDataExist(this.dealId, this.classicImpact.year).subscribe((res) => {
        !res.result
          ? this.save()
          : this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Impact exists already!',
              'Error',
            );
      });
    } else {
      this.esgService.checkIfCompanyImpactDataExist(this.companyId, this.classicImpact.year).subscribe((res) => {
        !res.result
          ? this.save()
          : this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Impact exists already!',
              'Error',
            );
      });
    }
  }

  save() {
    this.esgService.saveClassicImpact(this.classicImpact).subscribe((res) => {
      let data = { result: res, isDuplicated: false };
      this.dataChangeEvent.emit(data);
      this.closeEvent.emit();
    });
  }
  validSave() {
    return (
      !isNil(this.classicImpact.financialSector) &&
      !isNil(this.classicImpact.year) &&
      !isNil(this.classicImpact.currency)
    );
  }

  saveClassicImpact() {
    this.submitted = true;
    switch (this.operation) {
      case 'add': {
        this.classicImpact.company = this.company;
        this.classicImpact.financialSector = this.companyParams.financialSector;
        this.classicImpact.year = !isNil(this.selectedYear) ? this.selectedYear.original : null;
        if (!this.validSave()) {
          return;
        }
        this.classicImpact.impactAccidents = this.impactAccidents;
        this.classicImpact.otherIndicators = this.otherIndicators;
        this.checkIfImpactDataExist();
        break;
      }
      case 'edit': {
        this.classicImpact.year = !isNil(this.selectedYear) ? this.selectedYear.original : null;
        if (!this.validSave()) {
          return;
        }
        this.classicImpact.impactAccidents = this.impactAccidents;
        this.classicImpact.otherIndicators = this.otherIndicators;
        this.originalYear != this.selectedYear.original ? this.checkIfImpactDataExist() : this.save();
        break;
      }
      case 'duplicate': {
        this.classicImpact.year = !isNil(this.selectedYear) ? this.selectedYear.original : null;
        this.classicImpact.impactAccidents = this.impactAccidents;
        this.classicImpact.otherIndicators = this.otherIndicators;
        this.checkIfImpactDataExist();
        break;
      }
    }
  }

  duplicateImpact() {
    let duplicateImpact: any = {};
    let data: any = {};
    switch (this.operation) {
      case 'add': {
        this.classicImpact.company = this.company;
        this.classicImpact.financialSector = this.companyParams.financialSector;
        this.classicImpact.impactAccidents = this.impactAccidents;
        this.classicImpact.otherIndicators = this.otherIndicators;
        duplicateImpact = { ...this.classicImpact };
        break;
      }
      case 'edit': {
        this.classicImpact.impactAccidents = this.impactAccidents;
        this.classicImpact.otherIndicators = this.otherIndicators;
        duplicateImpact = { ...this.classicImpact };
        delete duplicateImpact.year;
        delete duplicateImpact.id;
        break;
      }
    }
    data.dealId = this.dealId;
    data.companyId = this.companyId;
    data.displayBankingImpact = true;
    data.operation = 'duplicate';
    data.classicImpact = { ...duplicateImpact };
    data.companyParams = this.companyParams;
    data.company = this.company;
    this.windowService
      .openWindowDeprecated(
        ClassicImpactComponent,
        data,
        this.windowConfigService.createConfig(INVESTOR_DETAILS_CONFIG, 'Add Classic Impact'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          res.isDuplicated = true;
          this.dataChangeEvent.emit(res);
        });
      });
  }

  showImpact(impactId) {
    let impact: any = {};
    this.esgService.getImpactById(impactId).subscribe((res) => {
      impact.id = res.id;
      impact.financialSector = res.financialSector.value;
      let data = { result: impact, navigationOption: true };
      this.dataChangeEvent.emit(data);
      this.closeEvent.emit();
    });
  }

  filterDataPage(param) {
    let table: Table;
    let tab: any[];
    let emptyFilter: boolean = false;
    let filterFields: any[];
    let filterWord: string;
    switch (param) {
      case 'indicator': {
        table = this.tableIndicator;
        tab = this.otherIndicators;
        emptyFilter = this.indicatorFilterWord.length == 0;
        filterFields = this.indicatorFilterFields;
        filterWord = this.indicatorFilterWord;
        break;
      }
      case 'accident': {
        table = this.tableAccident;
        tab = this.impactAccidents;
        emptyFilter = this.accidentFilterWord.length == 0;
        filterFields = this.accidentFilterFields;
        filterWord = this.accidentFilterWord;
        break;
      }
    }
    if (!emptyFilter) {
      let duplicateEntries: any[] = table.first != 0 ? tab.slice(0, table.first) : [];
      let page: any[] = tab.slice(table.first, table.first + 3);
      let filteredObjects: any[] = this.filterService.filter(page, filterFields, filterWord);
      filteredObjects.map((entry) => {
        duplicateEntries.push(entry);
      });
      table.value = duplicateEntries;
      table.totalRecords = tab.length;
    } else {
      table.value = tab;
      table.totalRecords = tab.length;
    }
  }

  onPageChange(event, param) {
    let table: Table;
    let filterWord: string;
    let tab: any[];
    switch (param) {
      case 'indicator': {
        table = this.tableIndicator;
        tab = this.otherIndicators;
        filterWord = this.indicatorFilterWord;
        break;
      }
      case 'accident': {
        table = this.tableAccident;
        tab = this.impactAccidents;
        filterWord = this.accidentFilterWord;
        break;
      }
    }
    if (!isNil(filterWord)) {
      filterWord = null;
      table.value = tab;
      table.totalRecords = tab.length;
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  selectEntryOrExit(value) {
    this.previousValue == value ? (this.classicImpact.entryOrExit = null) : null;
    this.previousValue = this.classicImpact.entryOrExit;
  }
}
