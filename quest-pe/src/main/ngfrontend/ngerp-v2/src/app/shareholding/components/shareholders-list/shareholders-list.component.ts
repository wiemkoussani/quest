import {
  Component,
  ElementRef,
  Input,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
  AfterViewInit,
} from '@angular/core';
import { Shareholder } from '../../models/shareholder';
import { ShareholdingStats } from '../../models/shareholding-stats';
import { AddShareholderComponent } from '../add-shareholder/add-shareholder.component';
import { MessageService, TreeNode } from 'primeng/api';
import { ShareholderService } from '../../services/shareholder.service';
import { AddShareholdingStatsComponent } from '../add-shareholding-stats/add-shareholding-stats.component';
import { ConfirmationDialogService, INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { isNil } from 'lodash';
import { DatePipe } from '@angular/common';
import { SHAREHOLDER_CONFIG, SHAREHOLDER_FILTER_FIELDS, SHAREHOLDING_STATS_CONFIG } from '../../shareholder.config';
import { AuditComponent, FilterService } from 'utils-lib';
import { Table } from 'primeng/table';
import { ShareholdersTotal } from '../../models/shareholders-totals';
import { TableFilterConfig, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { ShareholderHistoryParameters } from '../../models/shareholder-history-parameters';
import { saveAs } from 'file-saver';
import { DocumentHistoryComponent } from 'src/app/shareholders-and-governance/components/document-history/document-history.component';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { SPV_DETAILS_CONFIG } from 'src/app/portfolio/portfolio.config';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { TranslateService } from '@ngx-translate/core';
import { forkJoin } from 'rxjs';
import { ACTIONS_CONFIG } from '../../../actions-steps/actions-config';

@Component({
  selector: 'app-shareholders-list',
  templateUrl: './shareholders-list.component.html',
  styleUrls: ['./shareholders-list.component.css'],
  providers: [DatePipe],
})
export class ShareholdersListComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('shareholderTable', { static: false }) shareholderTable: Table;
  @ViewChild('DocumentHistory', { read: ViewContainerRef, static: false })
  documentHistoryContainerRef: ViewContainerRef;

  @Input() data;
  shareholders: Shareholder[];
  shareholdingStat: ShareholdingStats;

  shareholdersColumns: any[];

  shareholdersTotal: ShareholdersTotal;
  shareholderHistoryParameters: ShareholderHistoryParameters;

  shareholdersTree: TreeNode[] = [];
  filterConfig: TableFilterConfig = new TableFilterConfig();
  isShareholderMode: boolean = true;
  isDocumentMode: boolean = false;
  readOnly;
  revisionId;
  translationData: any;
  constructor(
    private shareholderService: ShareholderService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    public datepipe: DatePipe,
    private windowService: WindowService,
    private moduleLoadService: ModuleLoadService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    public featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private translateService: TranslateService,
  ) {
    super(sharedService);
    this.translateService.get('SHAREHOLDER').subscribe((res) => {
      this.translationData = res;
    });
    this.shareholders = [];
    this.shareholdersTotal = new ShareholdersTotal();
    this.shareholderHistoryParameters = new ShareholderHistoryParameters();
    this.shareholdersColumns = [
      { field: 'Name', header: this.translationData.NAME, width: '120px' },
      { field: 'Type', header: this.translationData.SHAREHOLDER_TYPE, width: '150px' },
      { field: 'Date', header: 'Date', width: '80px' },
      { field: 'NumberOfShares', header: this.translationData.NUMBER_OF_SHARES, width: '80px' },
      { field: 'Hold', header: this.translationData.HOLD, width: '80px' },
      { field: 'Expected', header: this.translationData.EXPECTED, width: '80px' },
      { field: 'voteRightNumber', header: this.translationData.VOTE_RIGHT_NUMBER, width: '80px' },
    ];
  }

  ngOnInit() {
    this.loadData();
    // this.getShareholders();
    // this.getShareholdingStats();
    this.createDocumentHistoryComponent();
  }

  loadData() {
    forkJoin({
      shareholders: this.shareholderService.getShareholders(this.data, this.revisionId),
      stats: this.shareholderService.getShareholdingStats(this.data, this.revisionId),
    }).subscribe((result) => {
      // First set the stats
      this.shareholdingStat = result.stats;

      // Then process shareholders
      this.getMaxDate(result.shareholders);
      this.getFilteredDates(this.shareholderHistoryParameters.allDates);
      this.filterShareholdersByDate();
      this.configTableFilter();
    });
  }

  ngAfterViewInit() {
    this.configTableFilter();
  }

  configTableFilter() {
    this.filterConfig.setConfig(this.shareholderTable, this.shareholders, SHAREHOLDER_FILTER_FIELDS);
    this.filterConfig.tableValuesObservable.subscribe((values) => {
      this.shareholdersTree = [...this.createTreeNode(values)];
    });
  }

  createDocumentHistoryComponent() {
    this.moduleLoadService.originModule = 'ShareholdersAndGovernanceModule';
    this.moduleLoadService.loadModule(DocumentHistoryComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentHistoryComponent);
      const component = factory.create(this.documentHistoryContainerRef.parentInjector);
      component.instance.company = !isNil(this.data.deal) ? this.data.deal.company : this.data.company;
      component.instance.data = {
        isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
        documentSource: this.data?.documentSource,
      };
      component.instance.isShareholderDocument = true;
      this.documentHistoryContainerRef.insert(component.hostView);
    });
  }
  getShareholderDocuments() {
    this.shareholderService.getShareholders(this.data, this.revisionId).subscribe((res) => {
      this.getMaxDate(res);
      this.getFilteredDates(this.shareholderHistoryParameters.allDates);
      this.filterShareholdersByDate();
      this.getShareholdingStats();
    });
  }
  getShareholders() {
    this.shareholderService.getShareholders(this.data, this.revisionId).subscribe((res) => {
      this.getMaxDate(res);
      this.getFilteredDates(this.shareholderHistoryParameters.allDates);
      this.filterShareholdersByDate();
      this.getShareholdingStats();
      this.configTableFilter();
    });
  }
  getMaxDate(data: any[]) {
    this.shareholders = data;
    this.shareholderHistoryParameters.allDates = [];
    data.map((shareholder) => {
      this.shareholderHistoryParameters.allDates.push(shareholder.date.setHours(0, 0, 0, 0));
    });
    let list = [...this.shareholderHistoryParameters.allDates];
    this.shareholderHistoryParameters.selectedDate = list.sort().pop();
    this.shareholderHistoryParameters.maxDate = this.shareholderHistoryParameters.selectedDate;
  }

  getShareholdingStats() {
    this.shareholderService.getShareholdingStats(this.data, this.revisionId).subscribe((res) => {
      this.shareholdingStat = res;
    });
  }

  getFilteredDates(dates: any) {
    let filteredDates: number[] = [];
    this.shareholderHistoryParameters.shareholdersDates = [];
    filteredDates = dates.sort().filter((x, i, a) => x && a.indexOf(x) === i);
    filteredDates.map((date) => {
      let label: string;
      label = new Date(date).toLocaleString().split(',')[0];
      label = this.datepipe.transform(date, 'dd/MM/yyyy');
      this.shareholderHistoryParameters.shareholdersDates.push({ label, value: date });
    });
  }
  filterShareholdersByDate() {
    this.shareholderHistoryParameters.filteredShareholders = [];

    const latestShareholders = new Map<string, Shareholder>();
    const selectedDate = new Date(this.shareholderHistoryParameters.selectedDate);
    selectedDate.setHours(0, 0, 0, 0);
    const selectedDateTimestamp = selectedDate.getTime();

    this.shareholders.forEach((shareholder) => {
      const shareholderDate = new Date(shareholder.date);
      shareholderDate.setHours(0, 0, 0, 0);
      const shareholderDateTimestamp = shareholderDate.getTime();

      const shareholderId = shareholder.shareholder?.id || 'null';

      if (shareholderDateTimestamp <= selectedDateTimestamp) {
        const existing = latestShareholders.get(shareholderId);

        if (!existing) {
          latestShareholders.set(shareholderId, shareholder);
        } else {
          const existingDate = new Date(existing.date);
          existingDate.setHours(0, 0, 0, 0);
          const existingDateTimestamp = existingDate.getTime();

          if (shareholderDateTimestamp > existingDateTimestamp) {
            latestShareholders.set(shareholderId, shareholder);
          } else if (shareholderDateTimestamp === existingDateTimestamp) {
            if (shareholder.id > existing.id) {
              latestShareholders.set(shareholderId, shareholder);
            }
          }
        }
      }
    });

    this.shareholderHistoryParameters.filteredShareholders = Array.from(latestShareholders.values());
    this.calculateTotals();
    this.shareholdersTree = this.createTreeNode(this.shareholderHistoryParameters.filteredShareholders);
  }

  createTreeNode(shareholders): TreeNode[] {
    const shareholdersTree: TreeNode[] = [];
    shareholders.map((shareholder) => {
      let shareholderFstLevel: any;
      shareholderFstLevel = { data: {}, children: [], selectable: true };
      shareholderFstLevel.data = shareholder;
      shareholderFstLevel.data.level = 1;
      shareholderFstLevel.children = [];
      if (shareholder.subSpvShareholders && shareholder.subSpvShareholders.length > 0) {
        let total = this.getTotalSharesCount(shareholder.subSpvShareholders);
        shareholder.subSpvShareholders.map((scdShareholder) => {
          if (total != 0)
            scdShareholder.hold = Math.round((scdShareholder.sharesCount / total) * shareholder.hold * 100) / 100;
          let shareholderSdLevel: any;
          shareholderSdLevel = { data: {}, children: [], selectable: false };
          shareholderSdLevel.data = scdShareholder;
          shareholderSdLevel.data.level = 2;
          shareholderFstLevel.children.push(shareholderSdLevel);
        });
      }
      shareholdersTree.push(shareholderFstLevel);
    });
    return shareholdersTree;
  }

  getTotalSharesCount(shareholders: Shareholder[]): number {
    let total: number = 0;
    shareholders.map((shareholder) => {
      total += shareholder.sharesCount;
    });
    return total;
  }

  existingShareholder(shareholder: Shareholder) {
    let shareholderTobeReturned: Shareholder;
    this.shareholderHistoryParameters.filteredShareholders.map((fShareholder) => {
      if (fShareholder.shareholder != null && shareholder.shareholder != null) {
        if (fShareholder.shareholder.id == shareholder.shareholder.id) {
          shareholderTobeReturned = fShareholder;
          return;
        }
      } else if (fShareholder.shareholder == null && shareholder.shareholder == null)
        return (shareholderTobeReturned = fShareholder);
    });
    return shareholderTobeReturned;
  }
  calculateTotals() {
    this.shareholdersTotal = new ShareholdersTotal();
    this.shareholderHistoryParameters.filteredShareholders.map((shareholder) => {
      this.shareholdersTotal.totalSharesCount += shareholder.sharesCount;
    });
    this.shareholderHistoryParameters.filteredShareholders.map((shareholder) => {
      if (!isNil(this.shareholdingStat) && this.shareholdingStat.totalNbOfShares != 0) {
        shareholder.hold =
          Math.round((shareholder.sharesCount / this.shareholdingStat.totalNbOfShares) * 100 * 100) / 100;
      }
    });
    if (!isNil(this.shareholdingStat) && this.shareholdingStat.totalNbOfShares != 0)
      this.shareholdersTotal.totalHold =
        Math.round(((this.shareholdersTotal.totalSharesCount * 100) / this.shareholdingStat.totalNbOfShares) * 100) /
        100;

    if (this.shareholdersTotal.totalHold > 100)
      this.confirmationDialogService.displayAlertModal('You have surpassed 100% !');
  }

  addShareholdingStats() {
    let windowConf = { ...SHAREHOLDING_STATS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.manageShareholding;
    this.windowService
      .openWindowDeprecated(
        AddShareholdingStatsComponent,
        this.shareholdingStat,
        this.windowConfigService.createConfig(windowConf, 'Edit'),
      )
      .then((statsWindow) => {
        statsWindow.onDataChange.subscribe((res) => {
          this.shareholderService.saveShareholdingStats(this.data, res).subscribe((data) => {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Edit,
              EntityEnum.SHAREHOLDER_STATS_SPV,
            );
            // this.shareholdingStat = res;
            this.calculateTotals();
            // this.updateRemaingNbOfShares();
            this.getShareholdingStats();
          });
        });
      });
  }
  addShareholders() {
    this.editShareholder(null);
  }

  editShareholder(shareholder: any) {
    let data = {
      deal: this.data.deal,
      company: this.data.company,
      spv: this.data.spv,
      originalShareholder: shareholder,
      allShareholders: this.shareholders,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      customTabView: this.data?.customTabView,
      customSection: this.data?.customSection,
      relatedToEntity: this.data?.relatedToEntity,
      documentSource: this.data?.documentSource,
    };
    const isEdit = !!shareholder;

    let windowConf = this.windowConfigService.createConfig(
      SHAREHOLDER_CONFIG,
      isEdit ? 'Edit shareholder' : 'Add shareholder',
    );

    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addShareholder;

    this.windowService.openWindowDeprecated(AddShareholderComponent, data, windowConf).then((editWindow) => {
      editWindow.onDataChange.subscribe((company) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.SHAREHOLDER,
        );
        this.getShareholders();
      });
    });
  }

  removeShareholder(entity: any) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Shareholder ?')
      .subscribe(() => {
        this.shareholderService.removeShareholder(this.data, entity.id).subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.SHAREHOLDER,
          );
          this.getShareholders();
        });
      });
  }

  updateRemaingNbOfShares() {
    if (this.shareholdingStat?.totalNbOfShares !== undefined) {
      this.shareholdingStat.remainingNumberOfshares = this.shareholdingStat.totalNbOfShares;

      this.shareholdingStat.remainingNumberOfshares -= this.shareholdersTotal.totalSharesCount;
    }
  }

  showFilteredDates() {
    this.shareholderHistoryParameters.filterOn = !this.shareholderHistoryParameters.filterOn;
  }

  exportCompanyShareholders() {
    this.shareholderService.exportShareholding(this.data.deal.id).subscribe((res) => {
      this.downloadFile(res, 'Shareholders');
    });
  }

  downloadFile(res, title: string) {
    this.shareholderService.downloadFile(res['id']).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, `${title}.xlsx`);
    });
  }

  viewShareholdersHistory(entity?) {
    let title = 'Revisions';
    var data = {
      entity,
      entityName: EntityEnum.COMPANYSHAREHOLDING,
      customTabView: this.data?.customTabView,
      customSection: this.data?.customSection,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(SPV_DETAILS_CONFIG, title),
      )
      .then(() => {});
  }
}
