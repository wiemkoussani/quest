import { AfterViewInit, Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { AuditComponent, LARGE, TableDirective } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { TableConfig } from '../../loans-config';
import { LoansService } from '../../services/loans.service';
import { LoanFilter } from '../../models/loan-filter';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUND,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { LoansDialogComponent } from '../loans-dialog/loans-dialog.component';
import { ComponentIdentifierForVisibilityEnum, EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Loan } from '../../models/loan';
import { isNil } from 'lodash';
import { noop, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { CompanyName } from 'src/app/esg/models/company-name';
import { LoanCategoryEnum } from '../../models/LoanCategoryEnum';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { QuestConfigService } from 'src/app/utils/services/quest-config.service';

@Component({
  selector: 'app-loans-list',
  templateUrl: './loans-list.component.html',
  styleUrls: ['./loans-list.component.css'],
  providers: [LoansService],
})
export class LoansListComponent extends AuditComponent implements OnInit {
  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.loansService.loadLoansPage,
    this.loansService.getLoanTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  loanFilter: LoanFilter = new LoanFilter();
  loans: Loan[] = [];
  uploadOn: boolean = false;
  destroyed$: Subject<{}> = new Subject();
  items: any[];
  loanType: string;
  translateItems: any;
  visibility: any = this.questConfigService.visiblityData;

  constructor(
    private translateService: TranslateService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private loansService: LoansService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    public globalDeleteService: GlobalDeleteService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public featureToggleService: FeatureToggleService,
    private questConfigService: QuestConfigService,
  ) {
    super(sharedService);
    this.translateService.get('GENERAL_BUTTONS').subscribe((translations) => {
      this.translateItems = translations;
    });
  }
  ngOnInit() {
    this.initButtons();
    this.loansService.isGlobal = false;
    isNil(this.data.hasUpdateAccess) ? (this.data.hasUpdateAccess = true) : noop();
    this.setFields();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.refresh();
        // this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
      });
  }

  setFields() {
    this.loansService.isGlobal = this.data.isGlobal;
    this.loansService.readonly = !isNil(this.data.readOnly) ? this.data.readOnly : null;
    this.loansService.revisionId = !isNil(this.data.revisionId) ? this.data.revisionId : null;
    this.loansService.fundId =
      !isNil(this.data.deal) && !isNil(this.data.deal.fund)
        ? this.data.deal.fund.id
        : !isNil(this.data.fund)
        ? this.data.fund.id
        : null;
    this.loansService.companyId =
      !isNil(this.data.deal) && !isNil(this.data.deal.company) ? this.data.deal.company.id : null;
    if (isNil(this.data.loansType) || this.data.loansType == 'PORTFOLIO') {
      if (!isNil(this.data.deal)) this.loanFilter.lenders.push(this.data.deal.fund);
      else if (this.data.fund != null) this.loanFilter.lenders.push(this.data.fund);
      if (!isNil(this.data?.deal?.cofunds)) this.loanFilter.lenders.push(...this.data.deal.cofunds);

      if (!isNil(this.data.company)) {
        let convertedCompany: CompanyName = new CompanyName();
        convertedCompany = convertedCompany.convertComapnyName(this.data.company);
        this.loanFilter.beneficiaries.push(convertedCompany);
      }
    } else if (this.data.loansType == 'INVESTORS') {
      if (this.data.fund != null) this.loanFilter.beneficiaries.push(this.data.fund);
    }
    this.setLoanFilterCategory();
    this.loansService.filter.next(this.loanFilter);
  }

  setLoanFilterCategory() {
    if (this.data.loansType == 'PORTFOLIO') this.loanFilter.loanCategory = LoanCategoryEnum.PORTFOLIO;
    else if (this.data.loansType == 'INVESTORS') this.loanFilter.loanCategory = LoanCategoryEnum.INVESTORS;
  }

  viewHistory(loan) {
    const title = 'Revisions';
    const data = { entity: loan, entityName: EntityAuditEnum.LOAN };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  setLoanType(type: string) {
    this.loanType = type;
  }

  manageLoan(loan?: Loan) {
    let data: any;
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.editLoan;
    if (loan) {
      this.loanType = loan.category.toString();
      data = {
        lender: loan.lender,
        beneficiary: loan.beneficiary,
      };
    } else {
      if (this.loanType == 'PORTFOLIO') {
        data = {
          beneficiary: !isNil(this.data.company) ? this.convertCompanyType(this.data.company) : noop(),
        };
        data.lender = !isNil(this.data.deal) ? this.data.deal.fund : !isNil(this.data.fund) ? this.data.fund : noop();
        data.lenderList = [];
        if (this.data?.deal?.fund != null) {
          data.lenderList.push(this.data.deal.fund);
        }
        if (this.data?.deal?.cofunds != null) {
          data.lenderList.push(...this.data.deal.cofunds);
        }
      } else {
        data = {
          beneficiary: !isNil(this.data.deal) ? this.data.deal.fund : !isNil(this.data.fund) ? this.data.fund : noop(),
        };
      }
    }
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = !isNil(loan) ? translation.EDIT_LOAN : translation.ADD_LOAN;
    });

    !isNil(loan) ? (data.loan = loan) : noop();
    data.isGlobal = true;
    data.loansType = this.loanType != null ? this.loanType : this.data.loansType;
    if (loan != null) {
      data = { ...data, isReadOnlyAccessRights: !this.isLoanEditable(loan) };
    }
    this.windowService
      .openWindowDeprecated(LoansDialogComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.refresh();
        });
      });
  }
  convertCompanyType(companyToConvert) {
    let company = companyToConvert;
    company.type = 'COMPANY';
    return company;
  }

  refresh() {
    // (isNil(this.data.isGlobal))?this.loanFilter.beneficiaries.push(this.data.company):noop();
    // (!isNil(this.data.isGlobal))?this.loansService.isGlobal = this.data.isGlobal:noop();
    // this.loansService.filter.next(this.loanFilter);
    // if (!isUndefined(this.tableDirective.table)) { this.tableDirective.table.first = 0; }
    // this.loans = [];
    // this.loansService.loadLoansPage(this.tableDirective.currentPage).subscribe(
    //   res => {
    //     this.tableDirective.table.totalRecords = res.count;
    //     this.loans = [...res['results']];
    this.tableDirective.reloadTable();
    //   }
    // );
  }

  editDblClickEventHandler(loan) {
    this.hasUpdateAccessOperation() ? this.manageLoan(loan) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  openFileImportWindow(loanType: string) {
    let data = new ImportFileData(loanType, true, 'loans');
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    this.windowService
      .openWindow(
        ImportFileWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Import ${data.importName} File`),
      )
      .then((window) => {
        window.onDataChange.subscribe((close) => {
          this.refresh();
        });
      });
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.LOAN)
            .subscribe(),
      },
      {
        tooltipOptions: {
          tooltipLabel: this.translateItems.IMPORT,
          tooltipPosition: 'top',
        },
        visible: this.visibility.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_LOANS,
        icon: 'fa fa-cloud-upload',
        command: () => this.openFileImportWindow('PORTFOLIO_LOAN'),
      },
      {
        tooltipOptions: {
          tooltipLabel: this.translateItems.IMPORT,
          tooltipPosition: 'top',
        },
        visible: this.visibility.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_INVESTOR_LOANS,
        icon: 'fa fa-cloud-upload',
        command: () => this.openFileImportWindow('INVESTOR_LOAN'),
      },
    ];
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  isAddInvestorsLoansButtonVisible() {
    return (
      this.hasUpdateAccessOperation() &&
      this.featureToggleService.isVisible('BUTTON.ADD_INVESTOR_LOANS') &&
      this.data.loansType != 'PORTFOLIO'
    );
  }

  isAddPortfolioLoansButtonVisible() {
    return (
      this.hasUpdateAccessOperation() &&
      this.featureToggleService.isVisible('BUTTON.ADD_PORTFOLIO_LOANS') &&
      ((!this.data.isGlobal && this.data.loansType == 'INVESTORS') ||
        (this.data.isGlobal && !isNil(this.data.loansType) && this.data.loansType == 'ALL') ||
        (!isNil(this.data.loansType) && this.data.loansType == 'PORTFOLIO'))
    );
  }

  isLoanViewable(loan) {
    return loan.permissionLevel > 1;
  }

  isLoanEditable(loan) {
    return loan.permissionLevel > 2;
  }

  isLoanDeletable(loan): boolean {
    return loan.permissionLevel === 4;
  }
}
