import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnDestroy,
  OnInit,
  Renderer2,
  ViewChild,
} from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { InvestorsService } from '../../../../services/investors.service';
import { NotificationStatusEnum, BankAccount, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import {
  ConfirmationDialogService,
  DynamicWindowComponent,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AddBankAccountComponent } from '../add-bank-account/add-bank-account.component';
import { isNil, isUndefined } from 'lodash';
import { Table } from 'primeng/table';
import { takeUntil } from 'rxjs/operators';
import { noop, Observable, Subject } from 'rxjs';
import { BANK_ACCOUNT_CONFIG } from '../../../../investors.config';
import { AuditComponent, FilterService } from 'utils-lib';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { AuditsService } from '../../../../../utils/services/audits.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';

@Component({
  selector: 'bank-accounts',
  templateUrl: './bank-accounts.component.html',
  styleUrls: ['./bank-accounts.component.css'],
})
export class BankAccountsComponent extends AuditComponent implements OnInit, OnDestroy {
  @ViewChild('dt', { static: false }) bankAccountTable: Table;
  limit: number = 70;
  id: number;
  data: any = {};
  bankAccountsList: any[] = [];
  fundRaisingList: any[] = [];
  totalRecords: number;
  cols: any[] = [];
  addBankAccountComponent: DynamicWindowComponent;
  currentPage: any = { first: 0, rows: 20 };
  private destroyed$: Subject<{}> = new Subject();
  filterWord: string;
  filterFields: any[] = [
    'fundRaising.fundName.name',
    'beneficiaryName',
    'beneficiaryBank',
    'accountNumber',
    'adress',
    'codeSWIFT',
  ];
  hasUpdateAccess: boolean;
  translatedDataCOMMON: any;
  translatedDataFUND: any;

  constructor(
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
    private windowService: WindowService,
    private investorsService: InvestorsService,
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private filterService: FilterService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private auditsService: AuditsService,
    private confirmationDialogService: ConfirmationDialogService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    console.log(this.data);
    this.getTranslation();
    var translateData;
    this.translateService.get('TABLE').subscribe((res) => {
      translateData = res;
      console.log(res);
    });
    this.cols = [
      { header: translateData.FUND_NAME, field: 'fundRaising' },
      { header: translateData.VEHICULE, field: 'fundRaising', visible: !this.data.isInvestorVehicle },
      { header: translateData.BENEFICIARY_NAME, field: 'beneficiaryName' },
      { header: translateData.BENEFICIARY_BANK, field: 'beneficiaryBank' },
      { header: translateData.ACCOUNT_NUMBER, field: 'accountNumber' },
      { header: translateData.BANKS_ADDRESS, field: 'adress' },
      { header: translateData.CODE_SWIFT, field: 'codeSWIFT' },
    ];
    console.log(this.cols);

    if (isNil(this.data.isGlobal)) {
      this.getInvestorFundsBankAccount();
      this.getBankAccountParameters();
      this.investorsService
        .getUpdateNotification()
        .pipe(takeUntil(this.destroyed$))
        .subscribe(() => {
          this.closeWindow();
          this.getInvestorFundsBankAccount();
        });

      this.investorsService
        .getCloseWindowNotification()
        .pipe(takeUntil(this.destroyed$))
        .subscribe((destination) => {
          if (destination == 'bank account') {
            this.closeWindow();
          }
        });
    } else {
      this.cols.shift();
      this.cols.shift();
      this.getAllBankAccount();
    }
  }

  getTranslation() {
    this.translateService.get('COMMON').subscribe((res) => {
      this.translatedDataCOMMON = res;
    });
    this.translateService.get('FUND').subscribe((res) => {
      this.translatedDataFUND = res;
    });
  }

  getInvestorFundsBankAccount() {
    this.getInvestorBankAccount(this.id, this.data.revisionId).subscribe((res) => {
      this.bankAccountsList = res['results'];
      this.totalRecords = res['count'];
      if (this.bankAccountTable) {
        this.bankAccountTable.first = 0;
      }
    });
  }
  getInvestorBankAccount(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.investorsService.getInvestorFundsBankAccount(id);
    }
    return this.investorsService.getInvestorFundsBankAccountAtSpecificRevision(id, revisionId);
  }

  getAllBankAccount() {
    this.investorsService.getAllBanckAccounts(20, 1).subscribe((res) => {
      this.bankAccountsList = res['results'];
      this.totalRecords = res['count'];
      if (this.bankAccountTable) {
        this.bankAccountTable.first = 0;
      }
    });
  }

  getBankAccountParameters() {
    this.investorsService.getBankAccountParameters(this.id).subscribe((res) => {
      this.fundRaisingList = res.fundRaisings;
    });
  }

  getPage(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.bankAccountTable.value = this.bankAccountsList;
      this.bankAccountTable.totalRecords = this.totalRecords;
    }
    console.log(event.first);
    this.currentPage = event;
    let page: number;
    page = event.first / 20 + 1;
    let index: number = event.first;

    if (!isNil(this.data.isGlobal)) {
      if (this.bankAccountsList[index] == undefined) {
        this.investorsService.getAllBanckAccounts(20, page).subscribe((res) => {
          let data = res['results'];
          this.setPage(data, index);
        });
      }
    } else {
      this.getInvestorBankAccount(this.id, this.data.revisionId).subscribe((res) => {
        this.totalRecords = res['count'];
      });

      if (this.bankAccountsList[index] == undefined) {
        this.investorsService.getInvestorFundsBankAccount(this.id, 20, page).subscribe((res) => {
          let data = res['results'];
          this.setPage(data, index);
        });
      }
    }
  }

  setPage(data: any, index: number) {
    data.map((entry) => {
      this.bankAccountsList[index] = entry;
      index++;
    });
  }

  editBankAccount(account: BankAccount) {
    let windowConf = { ...BANK_ACCOUNT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addBankAccount;
    this.closeWindow();
    let data: any = {};
    data.account = account;
    data.account.investorId = this.id;
    data.investorId = this.id;
    data.isGlobal = this.data.isGlobal;
    data.isInvestorVehicle = this.data.isInvestorVehicle;
    data.id = this.id;
    data.documentSource = this.data?.documentSource;
    data.relatedToEntity = this.data?.relatedToEntity;
    this.windowService.openWindowDeprecated(AddBankAccountComponent, data, windowConf).then((editWindow) => {
      this.addBankAccountComponent = editWindow;
    });
  }

  deleteBankAccount(account: BankAccount) {
    this.confirmationDialogService
      .displayConfirmModal(`${this.translatedDataCOMMON.DELETE_CONFIRMATION} ${this.translatedDataFUND.BANK_ACCOUNT} ?`)
      .subscribe(() => {
        this.investorsService.deleteBankAccount(account.id).subscribe(
          (res) => {
            this.reloadBankAccounts();
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              `${this.translatedDataFUND.BANK_ACCOUNT} ${this.translatedDataCOMMON.DELETE_MESSAGE}`,
              'Success',
            );
          },
          (err) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              `${this.translatedDataFUND.BANK_ACCOUNT} ${this.translatedDataCOMMON.DELETE_ERROR_MESSAGE}`,
              'Error',
            );
          },
        );
      });
  }

  addBankAccount() {
    let windowConf = { ...BANK_ACCOUNT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addBankAccount;
    this.closeWindow();
    let data: any = {};
    data.isGlobal = this.data.isGlobal;
    data.investorId = this.id;
    data.isInvestorVehicle = this.data.isInvestorVehicle;
    data.id = this.id;
    data.documentSource = this.data?.documentSource;
    data.relatedToEntity = this.data?.relatedToEntity;
    this.windowService.openWindowDeprecated(AddBankAccountComponent, data, windowConf).then((addWindow) => {
      this.addBankAccountComponent = addWindow;
      addWindow.onDataChange.subscribe((res) => {
        this.reloadBankAccounts();
      });
    });
  }

  reloadBankAccounts() {
    if (!isNil(this.data.isGlobal)) this.getAllBankAccount();
    else this.getInvestorFundsBankAccount();
  }

  closeWindow() {
    if (!isUndefined(this.addBankAccountComponent)) {
      this.addBankAccountComponent.display = false;
      this.windowService.removeFromActiveWindow(this.addBankAccountComponent);
    }
  }

  ngOnDestroy(): void {
    this.destroyed$.next(true);
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateAccounts: any[] =
        this.bankAccountTable.first != 0 ? this.bankAccountsList.slice(0, this.bankAccountTable.first) : [];
      let page: any[] = this.bankAccountsList.slice(this.bankAccountTable.first, this.bankAccountTable.first + 20);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateAccounts.push(entry);
      });
      this.bankAccountTable.value = duplicateAccounts;
      this.bankAccountTable.totalRecords = this.totalRecords;
    } else {
      this.bankAccountTable.value = this.bankAccountsList;
      this.bankAccountTable.totalRecords = this.totalRecords;
    }
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  editDblClickEventHandler(account) {
    this.hasUpdateAccessOperation() ? this.editBankAccount(account) : noop();
  }
  viewHistory(activity?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    const data = { entity: activity, entityName: EntityAuditEnum.BANKACCOUNT };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
}
