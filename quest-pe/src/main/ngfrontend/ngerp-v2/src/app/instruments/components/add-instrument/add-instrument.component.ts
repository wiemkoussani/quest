import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { InstrumentInfo } from '../../models/instrumentInfo';
import { InstrumentsService } from '../../services/instruments.service';
import { SearchDirective } from 'utils-lib';
import { FundProfileService } from 'src/app/fund/services/fund-profile.service';
import { FundParameters } from 'src/app/fund/models/fund-parameters';
import { SearchService } from 'src/app/utils/services/search.service';
import { CompanyService } from 'src/app/company/services/company.service';
import { Company } from 'src/app/company/models/company';
import { Currency } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { InstrumentTypeEnum } from '../../models/instrument-type-enum';
import { isNil } from 'lodash';
import { ConfirmationDialogService } from 'window-lib';

@Component({
  selector: 'app-add-instrument',
  templateUrl: './add-instrument.component.html',
  styleUrls: ['./add-instrument.component.css'],
})
export class AddInstrumentComponent implements OnInit {
  @ViewChild('searchDirective', { static: true })
  searchDirective: SearchDirective;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;

  instrument: InstrumentInfo;
  submitted: boolean = false;
  instrumentTypes = [];
  currencyParameters: any[];
  isGlobalList: boolean = false;
  translationData: any;
  selectedInstrumentLabel: string = '';
  disableCompanyCurrencyField = false;
  instrumentBaseName: string;

  constructor(
    private instrumentsService: InstrumentsService,
    private fundProfileService: FundProfileService,
    public searchService: SearchService,
    private companyService: CompanyService,
    private translate: TranslateService,
    public featureToggleService: FeatureToggleService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    this.instrument = new InstrumentInfo();
  }

  ngOnInit(): void {
    this.setTranslationData();
    this.setIsGlobalList();
    this.setInstrumentTypes();
    this.setParameters();
    this.setInstrumentCompany();
    this.initInstrumentCurrency();
  }

  initInstrumentCurrency() {
    this.instrument.currency = this.data?.dealCurrency;
  }
  isValidSave(): boolean {
    return this.isValidName() && this.isValidType() && this.isValidCompany() && this.areValidCurrencies();
  }

  isValidName() {
    return !isNil(this.instrument) && !isNil(this.instrument.name) && this.isNotWhiteSpace(this.instrument.name);
  }
  isValidType() {
    return !isNil(this.instrument) && !isNil(this.instrument.instrumentType);
  }
  isValidCompany() {
    return !isNil(this.instrument) && !isNil(this.instrument.company) && !isNil(this.instrument.company.id);
  }

  isNotWhiteSpace(str: string): boolean {
    return str.trim() !== '';
  }

  async saveInstrument(): Promise<void> {
    try {
      this.instrument.name = this.instrumentBaseName;
      if (this.instrument?.shortCode) {
        this.instrument.name = `${this.instrumentBaseName} _ ${this.instrument.shortCode}`;
      }
      this.submitted = true;

      if (!this.isValidSave()) {
        return;
      }

      const needsCurrencyUpdate = isNil(this.instrument.company.currency);

      if (needsCurrencyUpdate) {
        const didUpdateCurrency = await this.handleCurrencyUpdate();
        if (!didUpdateCurrency) {
          return;
        }
      }

      const savedInstrument = await this.instrumentsService.saveInstrument(this.instrument).toPromise();
      this.handleSaveSuccess(savedInstrument);
    } catch (error) {
      this.handleError(error);
    }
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

  setParameters() {
    this.fundProfileService.getParameters().subscribe((res) => {
      let fundParameters: FundParameters = { ...res };
      this.currencyParameters = fundParameters.currency;
    });
  }

  setInstrumentCompany() {
    if (!this.isGlobalList) {
      this.companyService.getCompany(this.data.companyId).subscribe((company) => {
        this.instrument.company = company;
        this.setCompanyCurrency();
      });
    }
  }

  setCompanyCurrency() {
    console.log(this.instrument.company);
    if (this.instrument.company?.currency != null) {
      this.instrument.companyCurrency = this.instrument.company.currency;
      this.disableCompanyCurrencyField = true;
    }
  }

  setTranslationData() {
    this.translationData = this.translate.instant('INSTRUMENT');
  }

  cancel() {
    this.closeEvent.emit();
  }

  setIsGlobalList() {
    this.isGlobalList = this.data?.companyId == null;
  }

  onInstrumentTypeSelect(event: any) {
    this.instrument.instrumentType = event.value.value;
    this.selectedInstrumentLabel = event.label;
  }

  clearInstrumentType() {
    this.instrument.instrumentType = null;
    this.selectedInstrumentLabel = '';
  }

  isValidCompanyCurrency() {
    return this.instrument.companyCurrency != null;
  }

  isValidInstrumentCurrency() {
    return this.instrument.currency != null;
  }

  private async handleCurrencyUpdate(): Promise<boolean> {
    return new Promise((resolve) => {
      this.confirmationDialogService
        .displayConfirmModal('The selected company currency will be set in the company profile')
        .subscribe(
          async () => {
            try {
              this.instrument.company.currency = this.instrument.companyCurrency;
              await this.companyService
                .updateCompanyCurrency(this.instrument.company.id, this.instrument.company.currency)
                .toPromise();
              resolve(true);
            } catch (error) {
              this.handleError(error);
              resolve(false);
            }
          },
          () => resolve(false),
          () => resolve(false),
        );
    });
  }

  private handleSaveSuccess(instrument: any): void {
    this.dataChangeEvent.emit(instrument);
    this.closeEvent.emit();
  }

  private handleError(error: any): void {
    console.error('Error saving instrument:', error);
    throw error;
  }

  private areValidCurrencies() {
    return this.isValidInstrumentCurrency() && this.isValidCompanyCurrency();
  }
}
