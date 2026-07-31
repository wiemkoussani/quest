import { Component, ElementRef, EventEmitter, Input, OnDestroy, OnInit, Output, Renderer2 } from '@angular/core';
import { isNil } from 'lodash';
import { CoInvestor } from '../../models/coinvestor';
import { SearchService } from '../../../utils/services/search.service';
import { CoInvestorService } from '../../services/co-investor.service';
import { NotificationStatusEnum, Currency } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import {
  WindowService,
  WindowConfigService,
  INTRO_CONFIG_INVESTOR,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_COMPANY,
} from 'window-lib';
import { ADD_COMPANY_CONFIG } from 'src/app/utils/components/add-company/company.config';
import { AddSummarizedContactComponent } from 'src/app/utils/components/add-summarized-contact/add-summarized-contact.component';
import { SUMMARIZED_CONTACT_CONFIG } from 'src/app/utils/components/add-summarized-contact/summarized-contact.config';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { AuditsService } from '../../../utils/services/audits.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';

@Component({
  selector: 'app-add-co-investor',
  templateUrl: './add-co-investor.component.html',
  styleUrls: ['./add-co-investor.component.css'],
})
export class AddCoInvestorComponent extends AuditComponent implements OnInit, OnDestroy {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  coInvestor: any;
  currencies: Currency[];
  instruments: any[];
  submitted: boolean;
  searchingList: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.INVESTOR,
    CustomSearchEntityEnum.FUND,
  ];

  constructor(
    public searchService: SearchService,
    private coInvestorService: CoInvestorService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
    private auditService: AuditsService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.coInvestor = new CoInvestor();
    this.currencies = [];
    this.submitted = false;
  }

  ngOnInit() {
    if (!isNil(this.data.coinvestor)) {
      this.coInvestor = this.data.coinvestor;
    }
    this.getCurrencies();
    console.log(this.coInvestor);
  }
  ngOnDestroy() {
    this.auditService.setReadonly(false);
  }

  getCurrencies() {
    this.coInvestorService.getcoInvestorParameters().subscribe((res) => {
      this.currencies = res.currencies;
      this.instruments = [...res.instruments];
      if (!this.data.coinvestor) {
        this.instruments.forEach((instrument) => {
          if (instrument.defaultValue) {
            this.coInvestor.instrumentParam = instrument;
          }
        });
      }
    });
  }

  validSave(invalidForm: boolean): boolean {
    let isValid = !isNil(this.coInvestor.name);
    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    return isValid;
  }

  saveCoInvestor(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.coInvestorService.saveCoinvestor(this.data, this.coInvestor).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  addOtherCompany() {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        { category: { category: 'OTHER', value: 'Other' }, isQuickAddOtherCompany: true },
        this.windowConfigService.createConfig(windowConf, 'Add other company'),
      )
      .then((sourceCompanyWindow) => {
        sourceCompanyWindow.onDataChange.subscribe((company) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company had been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
          this.coInvestor.name = entry;
        });
      });
  }

  addContact() {
    let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        null,
        this.windowConfigService.createConfig(windowConf, 'Add contact'),
      )
      .then((window) => {
        window.onDataChange.subscribe((contact) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Contact has been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: contact.id, name: `${contact.firstName} ${contact.lastName}`, type: 'CONTACT' };
          this.coInvestor.name = entry;
        });
      });
  }
}
