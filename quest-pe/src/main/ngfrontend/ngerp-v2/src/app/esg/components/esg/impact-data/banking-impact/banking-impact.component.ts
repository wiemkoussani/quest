import { Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { EsgService } from '../../../../services/esg.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { WindowConfigService, WindowService } from 'window-lib';
import { INVESTOR_DETAILS_CONFIG } from '../../../../../investors/investors.config';
import { Table } from 'primeng/table';
import { FilterService } from 'utils-lib';
import { AddImpactAccidentComponent } from '../add-impact-accident/add-impact-accident.component';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';
import { ImpactAccident } from '../../../../models/impact-accident';
import { AddImpactIndicatorComponent } from '../add-impact-indicator/add-impact-indicator.component';
import { ImpactDataIndicatorValue } from '../../../../models/impact-data-indicator-value';

@Component({
  selector: 'banking-impact',
  templateUrl: './banking-impact.component.html',
  styleUrls: ['./banking-impact.component.css'],
})
export class BankingImpactComponent implements OnInit {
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

  bankingImpact: any = {};
  previousNext: any;
  displayNavigation: boolean = false;
  originalYear: number;

  submitted: boolean;

  indicatorFilterWord: string;
  indicatorFilterFields: any[] = ['indicator.name', 'value'];
  accidentFilterWord: string;
  accidentFilterFields: any[] = ['indicator.accidentType', 'numberOfAccident', 'comment'];
  previousValue: string = '';

  constructor(
    private esgService: EsgService,
    private windowConfigService?: WindowConfigService,
    private globalMessageService?: GlobalMessageService,
    private windowService?: WindowService,
    private filterService?: FilterService,
  ) {}

  ngOnInit(): void {
    this.setColumns();
    this.extractDataFromInput();
    this.setYearsParameters();
    this.initializeBankingImpact();
  }
  setColumns() {
    this.colsOtherIndicator = [{ header: 'Name' }, { header: 'Value' }];
    this.colsImpactAccidents = [{ header: 'Accident Type' }, { header: 'Number Of Accidents' }, { header: 'Comments' }];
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

  initializeBankingImpact() {
    switch (this.operation) {
      case 'add': {
        this.windowTitle = 'Add Banking Impact';
        this.financialSector = this.companyParams.financialSector.value;
        break;
      }
      case 'edit': {
        this.windowTitle = 'Edit Banking Impact';

        this.getBankingImpactById();
        this.getImpactById();
        this.displayNavigation = true;
        break;
      }
      case 'duplicate': {
        this.windowTitle = 'Edit Banking Impact';
        this.bankingImpact = this.data.bankingImpact;
        if (this.bankingImpact.currency != null) {
          let entry: any = {};
          entry.displayName = this.bankingImpact.currency.name;
          entry.original = this.bankingImpact.currency;
          this.selectedLocalCurrency = entry;
        }
        this.financialSector = this.bankingImpact.financialSector.value;
        this.otherIndicators = this.bankingImpact.otherIndicators;
        this.impactAccidents = this.bankingImpact.impactAccidents;
        break;
      }
    }
  }

  getBankingImpactById() {
    this.esgService.getBankingImpactById(this.impactId).subscribe((res) => {
      this.bankingImpact = res;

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
      title = 'Edit impact accident';
    } else {
      title = 'Add impact accident';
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
      title = 'Edit impact indicator';
    } else {
      title = 'Add impact indicator';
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
      this.esgService.checkIfImpactDataExist(this.dealId, this.bankingImpact.year).subscribe((res) => {
        !res.result
          ? this.save()
          : this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Impact exists already!',
              'Error',
            );
      });
    } else {
      this.esgService.checkIfCompanyImpactDataExist(this.companyId, this.bankingImpact.year).subscribe((res) => {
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
    this.esgService.saveBankingImpact(this.bankingImpact).subscribe((res) => {
      let data = { result: res, isDuplicated: false };
      this.dataChangeEvent.emit(data);
      this.closeEvent.emit();
    });
  }

  validSave() {
    return (
      !isNil(this.bankingImpact.financialSector) &&
      !isNil(this.bankingImpact.year) &&
      !isNil(this.bankingImpact.currency)
    );
  }

  saveBankingImpact() {
    this.submitted = true;
    switch (this.operation) {
      case 'add': {
        this.bankingImpact.company = this.company;
        this.bankingImpact.year = !isNil(this.selectedYear) ? this.selectedYear.original : null;
        this.bankingImpact.financialSector = this.companyParams.financialSector;
        if (!this.validSave()) {
          return;
        }
        this.bankingImpact.impactAccidents = this.impactAccidents;
        this.bankingImpact.otherIndicators = this.otherIndicators;
        this.checkIfImpactDataExist();
        break;
      }
      case 'edit': {
        this.bankingImpact.year = !isNil(this.selectedYear) ? this.selectedYear.original : null;
        if (!this.validSave()) {
          return;
        }
        this.bankingImpact.impactAccidents = this.impactAccidents;
        this.bankingImpact.otherIndicators = this.otherIndicators;
        this.originalYear != this.selectedYear.original ? this.checkIfImpactDataExist() : this.save();
        break;
      }
      case 'duplicate': {
        this.bankingImpact.year = !isNil(this.selectedYear) ? this.selectedYear.original : null;
        this.bankingImpact.impactAccidents = this.impactAccidents;
        this.bankingImpact.otherIndicators = this.otherIndicators;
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
        this.bankingImpact.company = this.company;
        this.bankingImpact.financialSector = this.companyParams.financialSector;
        this.bankingImpact.impactAccidents = this.impactAccidents;
        this.bankingImpact.otherIndicators = this.otherIndicators;
        duplicateImpact = { ...this.bankingImpact };
        break;
      }
      case 'edit': {
        this.bankingImpact.impactAccidents = this.impactAccidents;
        this.bankingImpact.otherIndicators = this.otherIndicators;
        duplicateImpact = { ...this.bankingImpact };
        delete duplicateImpact.year;
        delete duplicateImpact.id;
        break;
      }
    }
    data.dealId = this.dealId;
    data.companyId = this.companyId;
    data.operation = 'duplicate';
    data.bankingImpact = { ...duplicateImpact };
    data.companyParams = this.companyParams;
    data.company = this.company;
    this.windowService
      .openWindowDeprecated(
        BankingImpactComponent,
        data,
        this.windowConfigService.createConfig(INVESTOR_DETAILS_CONFIG, 'Add Banking Impact'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          res.isDuplicated = true;
          this.dataChangeEvent.emit(res);
        });
      });
  }

  showImpact(impactId) {
    this.esgService.getImpactById(impactId).subscribe((res) => {
      let impact: any = {};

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
    this.previousValue == value ? (this.bankingImpact.entryOrExit = null) : null;
    this.previousValue = this.bankingImpact.entryOrExit;
  }
}
