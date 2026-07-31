import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { AuditComponent, ContentUtil, FooterUtils, GeneralConfigUtils, HeaderUtils, TableDirective } from 'utils-lib';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { TranslateService } from '@ngx-translate/core';
import { TableConfig } from '../../../fund-liberation/fund-liberation.config';
import { TableUtil } from '../../../utils/models/table-util';
import { TableColumn } from '../../../utils/models/table-column';
import { FundLiberationService } from '../../services/fund-liberation.service';
import { ComponentIdentifierForVisibilityEnum, Fund, HeaderConfig, NotificationStatusEnum } from 'models-lib';
import { TotalSubFundIndicators } from '../../../fund/models/total-sub-fund-indicators';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { isNil } from 'lodash';
import { FundProfileService } from '../../../fund/services/fund-profile.service';
import { Observable } from 'rxjs';
import { NotificationService } from '../../../utils/services/notification.service';

@Component({
  selector: 'app-fund-liberation',
  templateUrl: './fund-liberation.component.html',
  styleUrl: './fund-liberation.component.css',
})
export class FundLiberationComponent extends AuditComponent implements OnInit {
  fund: Fund = new Fund();
  @Input() hasUpdateAccess: boolean = false;
  tableUtil: TableUtil;
  liberationTemplates: TableColumn[] = [];
  liberationHeaderConfigs: HeaderConfig[];
  tableDirective: TableDirective;
  ContentUtil = ContentUtil;
  filterDate = new Date();
  private fieldConfigs = TableConfig.getFieldConfigs();
  private footerConfigs = TableConfig.getFooterConfigs();
  totalSubFundIndicators = new TotalSubFundIndicators();
  protected items: any[];
  waitingForExport = false;

  constructor(
    private fundLiberationService: FundLiberationService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
    public globalDeleteService: GlobalDeleteService,
    private translate: TranslateService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private translateService: TranslateService,
    private exportBackendService: ExportBackendService,
    private fundProfileService: FundProfileService,
    private notificationService: NotificationService,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    this.initButtons();
    this.initializeRuleFilter();
    if (this.data?.isGlobal) {
      TableConfig.isGlobal = this.data?.isGlobal;
      this.fundLiberationService.isGlobal = true;
    } else {
      TableConfig.isGlobal = false;
      this.fundLiberationService.isGlobal = false;
    }
    this.liberationTemplates = TableConfig.getLiberationTableColumns(this.featureToggleService);
    this.liberationHeaderConfigs = TableConfig.getHeaderConfigs();

    if (this.fund?.id) this.fundLiberationService.fundId = this.fund.id;

    if (this.fund?.id || this.data.isGlobal) {
      this.fundLiberationService.date = this.filterDate;

      this.tableUtil = new TableUtil(
        this.fundLiberationService.getSubFundsPage,
        () => TableConfig.getLiberationTableColumns(this.featureToggleService),
        null,
        TableConfig.getFieldMapping(),
      );
      await this.getFund();
    }
  }
  initializeRuleFilter() {
    let ruleId = this.data.ruleRelated ? this.data.ruleId : null;
    let applyAccessRights = this.data.ruleRelated ? this.data.applyAccessRights : null;
    this.fundLiberationService.ruleId.next(ruleId);
    this.fundLiberationService.applyAccessRights.next(applyAccessRights);
  }
  async getFund() {
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      await this.getFundFromSource(this.data.fund.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.fund = { ...res };
          if (!isNil(this.fund.fundOwners))
            this.fund.fundOwners.forEach((fundOwner) => {
              fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
            });
        });
    } else {
      this.fund.fundOwners = [{ ...this.notificationService.user }];
      if (!isNil(this.fund.fundOwners))
        this.fund.fundOwners.forEach((fundOwner) => {
          fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
        });
    }
  }
  getFundFromSource(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.fundProfileService.getFund(id);
    }
    return this.fundProfileService.getFundAtSpecificRevision(id, revisionId);
  }
  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('exportFunds'),
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportSubFunds();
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
              ComponentIdentifierForVisibilityEnum.SUBFUND,
              this.liberationHeaderConfigs,
            )
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }
  exportSubFunds() {
    let params: any = {};
    if (!isNil(this.tableDirective.searchTerm)) params.searchTerm = this.tableDirective.searchTerm;
    if (!isNil(this.tableDirective.sortField)) params.sortField = this.tableDirective.sortField;
    if (!isNil(this.tableDirective.sortOrder)) params.order = this.tableDirective.sortOrder == 1 ? 'ASC' : 'DESC';
    if (!isNil(this.tableDirective.groupByField)) params.groupByField = this.tableDirective.groupByField;
    if (!isNil(this.filterDate)) params.date = this.filterDate;
    if (this.fund?.id) params.fundId = this.fund.id;
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'sub-fund',
        null,
        this.tableDirective.tableColumns,
        'Sub-Fund.xlsx',
        params,
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  hasPermission(operation: string): boolean {
    return true;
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

  run() {
    this.fundLiberationService.date = this.filterDate;
    this.tableDirective.reloadTable();
  }
  isFooterSpecialVisible(tableColumn: TableColumn) {
    return FooterUtils.isFooterSpecialVisible(tableColumn, this.fieldConfigs);
  }
  isEmptyFooterVisible(tableColumn: TableColumn) {
    return FooterUtils.isEmptyFooterVisible(tableColumn, this.fieldConfigs);
  }
  getFieldTransformedValue(tableColumn: TableColumn, entity: unknown) {
    return GeneralConfigUtils.getFieldTransformedValue(this.fieldConfigs, tableColumn, entity);
  }
  getToolTipTransformedValue(tableColumn: TableColumn, entity: unknown) {
    return FooterUtils.getToolTipTransformedValue(this.footerConfigs, tableColumn, entity);
  }
  calculateTotals(data) {
    this.totalSubFundIndicators = new TotalSubFundIndicators();
    data.map((entity) => {
      if (entity != undefined) {
        this.totalSubFundIndicators.totalReleasedAmount += entity.releasedAmount;
        this.totalSubFundIndicators.totalReimbursedAmount += entity.reimbursedAmount;

        this.totalSubFundIndicators.totalRegulatoryMinEmploymentAmount += entity.regulatoryMinEmploymentAmount;
        this.totalSubFundIndicators.totalRegulatoryEffectiveEmploymentAmount +=
          entity.regulatoryEffectiveEmploymentAmount;
        this.totalSubFundIndicators.totalRegulatoryRemainingToInvestAmount += entity.regulatoryRemainingToInvestAmount;

        this.totalSubFundIndicators.totalFiscalMinEmploymentAmount += entity.fiscalMinEmploymentAmount;
        this.totalSubFundIndicators.totalFiscalEffectiveEmploymentAmount += entity.fiscalEffectiveEmploymentAmount;
        this.totalSubFundIndicators.totalFiscalRemainingToInvestAmount += entity.fiscalRemainingToInvestAmount;

        this.totalSubFundIndicators.totalOffCatalogMaxEmploymentAmount += entity.offCatalogMaxEmploymentAmount;
        this.totalSubFundIndicators.totalOffCatalogEffectiveEmploymentAmount +=
          entity.offCatalogEffectiveEmploymentAmount;
        this.totalSubFundIndicators.totalOffCatalogRemainingAvailableAmount +=
          entity.offCatalogRemainingAvailableAmount;

        this.totalSubFundIndicators.totalFreeMaxEmploymentAmount += entity.freeMaxEmploymentAmount;
        this.totalSubFundIndicators.totalFreeEffectiveEmploymentAmount += entity.freeEffectiveEmploymentAmount;
        this.totalSubFundIndicators.totalFreeRemainingAvailableAmount += entity.freeRemainingAvailableAmount;

        this.totalSubFundIndicators.totalOcaMaxEmploymentAmount += entity.ocaMaxEmploymentAmount;
        this.totalSubFundIndicators.totalOcaEffectiveEmploymentAmount += entity.ocaEffectiveEmploymentAmount;
        this.totalSubFundIndicators.totalOcaRemainingAvailableAmount += entity.ocaRemainingAvailableAmount;

        this.totalSubFundIndicators.totalOcaCatalogMaxEmploymentAmount += entity.ocaCatalogMaxEmploymentAmount;
        this.totalSubFundIndicators.totalOcaCatalogEffectiveEmploymentAmount +=
          entity.ocaCatalogEffectiveEmploymentAmount;
        this.totalSubFundIndicators.totalOcaCatalogRemainingAvailableAmount +=
          entity.ocaCatalogRemainingAvailableAmount;
      }
    });
  }
  async toggleAutoUpdateSubFunds() {
    let confirmationMsg = this.fund.autoUpdateSubFunds
      ? this.translateService.instant('LIBERATION.DISABLE_AUTOMATIC_GENERATION_SUB_FUNDS_CONFIRM')
      : this.translateService.instant('LIBERATION.ENABLE_AUTOMATIC_GENERATION_SUB_FUNDS_CONFIRM');
    let notifMsg = this.fund.autoUpdateSubFunds ? 'Disabled successfully ' : 'Enabled successfully';
    this.confirmationDialogService.displayConfirmModal(confirmationMsg).subscribe(() => {
      this.fund.autoUpdateSubFunds = !this.fund.autoUpdateSubFunds;
      this.fundProfileService.saveFund(this.fund).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, notifMsg, 'Success');
        this.tableDirective.reloadTable();
      });
    });
  }

  protected readonly TableConfig = TableConfig;
  protected readonly Operations = Operations;
  protected readonly isNil = isNil;
}
