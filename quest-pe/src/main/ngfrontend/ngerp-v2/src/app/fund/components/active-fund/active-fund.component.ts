import { AfterViewInit, Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { ActiveFundsService } from '../../services/active-funds.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUND,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { FundProfileComponent } from '../fund-profile/fund-profile.component';
import { Table } from 'primeng/table';
import { FundGrid } from '../../models/fund-grid';
import { ComponentIdentifierForVisibilityEnum, HeaderConfig, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PermissionService } from '../../../utils/services/permission.service';
import { TotalFundIndicators } from '../../models/total-fund-indicators';
import { TableConfig } from '../../fund.config';
import { TableUtil } from '../../../utils/models/table-util';
import { ContentUtil, FooterUtils, GeneralConfigUtils, HeaderUtils, LARGE, TableDirective } from 'utils-lib';
import { AutoComplete } from 'primeng/autocomplete';
import { Calendar } from 'primeng/calendar';
import { SearchService } from 'src/app/utils/services/search.service';
import { takeUntil, tap } from 'rxjs/operators';
import { FundDetailsComponent } from '../fund-details/fund-details.component';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { Observable, Subject } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';

@Component({
  selector: 'app-active-fund',
  templateUrl: './active-fund.component.html',
  styleUrls: ['./active-fund.component.css'],
})
export class ActiveFundComponent implements OnInit, OnDestroy {
  @ViewChild('fundTable', { static: true }) table: Table;
  @ViewChild('calendar', { static: false }) calendar: Calendar;
  @ViewChild('autocomplete', { static: false }) autocomplete: AutoComplete;

  funds: FundGrid[] = [];
  totalFundIndicators: TotalFundIndicators = new TotalFundIndicators();
  filterDate: Date = null;
  tableUtil = new TableUtil(
    this.activeFundsService.getActiveFundsPage,
    this.activeFundsService.getActiveFundsTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  tableDirective: TableDirective;
  valuationDates: any[] = [];
  calendarOption: boolean = false;
  displayFundSpecifiColumns: boolean = false;
  uploadOn: boolean;
  destroyed$: Subject<{}> = new Subject();
  details: any;
  data: any;
  fundTemplates: TableColumn[] = [];
  waitingForExport = false;
  Operations = Operations;
  protected items: any[];
  protected readonly ContentUtil = ContentUtil;
  protected readonly TableConfig = TableConfig;
  private fieldConfigs = TableConfig.getFieldConfigs(this.featureToggleService);
  private footerConfigs = TableConfig.getFooterConfigs(this.featureToggleService);

  constructor(
    public activeFundsService: ActiveFundsService,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private globalMessageService: GlobalMessageService,
    private permissionService: PermissionService,
    private windowConfigService: WindowConfigService,
    public searchService: SearchService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
    public globalDeleteService: GlobalDeleteService,
    private exportBackendService: ExportBackendService,
    private accessRightService: AccessRightsService,
  ) {
    this.displayFundSpecifiColumns = this.featureToggleService.isApplicable('DISPLAY_FUND_SPECIFIC_COLUMNS.YES');
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  async ngOnInit() {
    this.fundTemplates = TableConfig.getActiveFundsTableColumns(this.featureToggleService);
    this.initButtons();

    this.initializeRuleFilter();

    await this.getAllHistoryValuationDates().toPromise().then();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
      });
  }

  initializeRuleFilter() {
    let ruleId = this.data.ruleRelated ? this.data.ruleId : null;
    let applyAccessRights = this.data.ruleRelated ? this.data.applyAccessRights : null;
    this.activeFundsService.ruleId.next(ruleId);
    this.activeFundsService.applyAccessRights.next(applyAccessRights);
  }

  async editExistingFund(fund: any) {
    if (!this.hasPermission('editFund')) {
      return this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
    }
    await this.setFundAccessRightsPermissions(fund);
    if (fund.permissionLevel > 1) {
      this.openFundDetailsWindow(fund);
    } else {
      this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
    }
  }

  async setFundAccessRightsPermissions(fund) {
    if (!fund.permissionLevel || fund.permissionLevel == 0) {
      await this.getPrivilegeSets(fund.id)
        .toPromise()
        .then((res) => {
          fund.permissionLevel = res.level;
          fund.viewSet = res.viewSet;
          fund.editSet = res.editSet;
        });
    }
  }

  openFundDetailsWindow(fund: any) {
    let windowConf = { ...LARGE };
    windowConf.title = 'New Fund';
    windowConf.tutoInfo = INTRO_CONFIG_FUND.editfund;

    this.windowService.openWindowDeprecated(
      FundDetailsComponent,
      { fund, hasUpdateAccess: true },
      this.windowConfigService.createConfig(windowConf, fund.name),
    );
  }

  editFund(fund: any) {
    this.activeFundsService.checkFundExistence(fund.id).subscribe(
      (res) => {
        if (res) {
          this.editExistingFund(fund);
        } else {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'This fund no longer exists',
            'Invalid Fund',
          );
          this.tableDirective.reloadTable();
        }
      },
      (error) => console.log(error),
    );
  }

  addFund() {
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = translation.NEW_FUND;
    });
    let windowConf = { ...LARGE };
    windowConf.title = 'New Fund';
    windowConf.tutoInfo = INTRO_CONFIG_FUND.addFund;
    this.windowService
      .openWindowDeprecated(
        FundProfileComponent,
        { hasUpdateAccess: true },
        this.windowConfigService.createConfig(windowConf, title),
      )
      .then((window) => {
        window.onDataChange.subscribe((data) => {
          this.tableDirective.reloadTable();
          data.hasUpdateAccess = true;
          this.windowService.openWindowDeprecated(
            FundDetailsComponent,
            {
              fund: data,
              hasUpdateAccess: true,
            },
            this.windowConfigService.createConfig(windowConf, data.name),
          );
        });
      });
  }

  run() {
    this.tableDirective.reloadTable();
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  calculateTotals(data) {
    this.totalFundIndicators = new TotalFundIndicators();
    data.map((entity) => {
      if (entity != undefined) {
        this.totalFundIndicators.totalCommitments += entity.totalCommitment;
        this.totalFundIndicators.totalPaidIn += entity.fundPerformance.paidIn;
        this.totalFundIndicators.totalDistributed += entity.fundPerformance.distributed;
        this.totalFundIndicators.totalResidualValue += entity.fundPerformance.residualValue;
        this.totalFundIndicators.totalInvestedCapital += entity.investedCapital;
        this.totalFundIndicators.totalRealizedValue += entity.realizedValue;
        this.totalFundIndicators.totalUnrealizedValue += entity.unrealizedValue;
        this.totalFundIndicators.totalValue += entity.totalValue;

        this.totalFundIndicators.totalRegulatoryMinEmploymentAmount += entity.regulatoryMinEmploymentAmount;
        this.totalFundIndicators.totalRegulatoryEffectiveEmploymentAmount += entity.regulatoryEffectiveEmploymentAmount;
        this.totalFundIndicators.totalRegulatoryRemainingToInvestAmount += entity.regulatoryRemainingToInvestAmount;

        this.totalFundIndicators.totalFiscalMinEmploymentAmount += entity.fiscalMinEmploymentAmount;
        this.totalFundIndicators.totalFiscalEffectiveEmploymentAmount += entity.fiscalEffectiveEmploymentAmount;
        this.totalFundIndicators.totalFiscalRemainingToInvestAmount += entity.fiscalRemainingToInvestAmount;

        this.totalFundIndicators.totalOffCatalogMaxEmploymentAmount += entity.offCatalogMaxEmploymentAmount;
        this.totalFundIndicators.totalOffCatalogEffectiveEmploymentAmount += entity.offCatalogEffectiveEmploymentAmount;
        this.totalFundIndicators.totalOffCatalogRemainingAvailableAmount += entity.offCatalogRemainingAvailableAmount;

        this.totalFundIndicators.totalFreeMaxEmploymentAmount += entity.freeMaxEmploymentAmount;
        this.totalFundIndicators.totalFreeEffectiveEmploymentAmount += entity.freeEffectiveEmploymentAmount;
        this.totalFundIndicators.totalFreeRemainingAvailableAmount += entity.freeRemainingAvailableAmount;

        this.totalFundIndicators.totalOcaMaxEmploymentAmount += entity.ocaMaxEmploymentAmount;
        this.totalFundIndicators.totalOcaEffectiveEmploymentAmount += entity.ocaEffectiveEmploymentAmount;
        this.totalFundIndicators.totalOcaRemainingAvailableAmount += entity.ocaRemainingAvailableAmount;

        this.totalFundIndicators.totalOcaCatalogMaxEmploymentAmount += entity.ocaCatalogMaxEmploymentAmount;
        this.totalFundIndicators.totalOcaCatalogEffectiveEmploymentAmount += entity.ocaCatalogEffectiveEmploymentAmount;
        this.totalFundIndicators.totalOcaCatalogRemainingAvailableAmount += entity.ocaCatalogRemainingAvailableAmount;
      }
    });
  }

  getAllHistoryValuationDates() {
    return this.activeFundsService.getAllValuationHistoryDate().pipe(
      tap((res) => {
        let labels = [];
        res.map((date) => {
          let valDate: any = {};
          valDate.value = new Date(date);
          valDate.label = new Date(date).toLocaleDateString('en-GB');
          if (labels.indexOf(valDate.label) < 0) {
            this.valuationDates.push(valDate);
            console.log();
            labels.push(valDate.label);
          }
        });
        let finaleOption = { label: 'Select From Calendar', value: 'calendar' };
        this.valuationDates.push(finaleOption);
        if (this.valuationDates.length != 1) {
          this.filterDate = this.valuationDates[0].value;
          this.activeFundsService.date = this.valuationDates[0].value;
          this.autocomplete.writeValue(this.valuationDates[0]);
        } else {
          this.calendarOption = true;
          let valDate: any = {};
          valDate.value = new Date();
          valDate.label = new Date().toLocaleDateString('en-GB');
          this.autocomplete.writeValue(valDate);
          this.filterDate = new Date();
        }
      }),
    );
  }

  getDate(event) {
    if (event.value.value == 'calendar') {
      this.calendarOption = true;
      this.activeFundsService.date = null;
      setTimeout(() => {
        this.calendar.showOverlay();
      }, 500);
    } else {
      this.calendarOption = false;
      this.activeFundsService.date = event.value.value;
    }
  }

  ngOnDestroy(): void {
    this.destroyed$.next(true);
  }

  viewFundHistory(fund) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: fund, entityName: 'Fund' };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  openFileImportWindow() {
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    let data = new ImportFileData('FUND', true, 'funds');
    this.windowService
      .openWindow(
        ImportFileWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Import ${data.importName} File`),
      )
      .then((window) => {
        window.onDataChange.subscribe((_) => {
          setTimeout(() => {
            this.tableDirective.reloadPage();
          }, 500);
        });
      });
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-upload',
        visible: this.hasPermission('importFunds'),
        command: () => {
          this.openFileImportWindow();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('exportFunds'),
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportContacts();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditorWithHeaders(
              this.tableDirective,
              ComponentIdentifierForVisibilityEnum.FUND,
              TableConfig.getHeaderConfigs(),
            )
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }

  exportContacts() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'fund',
        this.activeFundsService.ruleId,
        this.tableDirective.tableColumns,
        'Active-Fund.csv',
        this.activeFundsService.getPageParams(),
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  isFooterSpecialVisible(tableColumn: TableColumn) {
    return FooterUtils.isFooterSpecialVisible(tableColumn, this.fieldConfigs);
  }

  isEmptyFooterVisible(tableColumn: TableColumn) {
    return FooterUtils.isEmptyFooterVisible(tableColumn, this.fieldConfigs);
  }

  isHeaderVisible(headerConfig: HeaderConfig) {
    return this.tableDirective.tableColumns.some(
      (tableColum) =>
        headerConfig.templates.includes(tableColum.template) && !tableColum.invisible && tableColum.clientVisible,
    );
  }

  colspanNumber(headerConfig: HeaderConfig) {
    return HeaderUtils.filterVisibleTemplates(this.tableDirective.tableColumns, headerConfig.templates, false);
  }

  getToolTipTransformedValue(tableColumn: TableColumn, entity: unknown) {
    return FooterUtils.getToolTipTransformedValue(this.footerConfigs, tableColumn, entity);
  }

  getFieldTransformedValue(tableColumn: TableColumn, entity: unknown) {
    return GeneralConfigUtils.getFieldTransformedValue(this.fieldConfigs, tableColumn, entity);
  }

  async showPanel(event, overlaypanel: OverlayPanel, fund) {
    await this.setFundAccessRightsPermissions(fund);
    overlaypanel.toggle(event);
  }

  isFundDeletable(fund): boolean {
    return fund.permissionLevel === 4;
  }

  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('fund', id);
  }
}
