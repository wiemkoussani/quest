import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  Input,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ValuationDTO } from 'src/app/valuation/models/valuation-dto';
import { ValuationDialogComponent } from '../valuation-dialog/valuation-dialog.component';
import { INTRO_CONFIG_FUND, INTRO_CONFIG_PORTFOLIO, WindowConfigService, WindowService } from 'window-lib';
import { TableConfig, VALUATION_CONFIG } from '../../valuation-config';
import { AuditComponent, FilterService, LARGE, SMALL, TableDirective } from 'utils-lib';
import { isNil } from 'lodash';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AuditsService } from '../../../utils/services/audits.service';
import { ComponentIdentifierForVisibilityEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableUtil } from 'src/app/utils/models/table-util';
import { QTableValuationService } from '../../services/QTableValuationService';
import { TableColumnFilterUtilService } from '../../../utils/services/table/TableColumnFilterUtilService';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { marked } from 'marked';
import { DomSanitizer } from '@angular/platform-browser';
import { ValuationService } from 'src/app/valuation/services/valuation.service';
import { ValuationsListByDateComponent } from '../valuations-list-by-date/valuations-list-by-date.component';

@Component({
  selector: 'app-valuations-list',
  templateUrl: './valuations-list.component.html',
  styleUrls: ['./valuations-list.component.css'],
  providers: [QTableValuationService],
})
export class ValuationsListComponent extends AuditComponent implements OnInit {
  @ViewChild('ValuationDialog', { read: ViewContainerRef, static: true }) valuationDialogContainer: ViewContainerRef;
  @ViewChild(ValuationsListByDateComponent) valuationsListByDateComponent: ValuationsListByDateComponent;
  @Input() fund: any;
  @Input() hasUpdateAccess: boolean = false;
  valuations: ValuationDTO[];
  isGlobal: boolean;
  fundId: number;
  componentName: any;
  items: any;
  showValuationByDate: boolean = false;
  tableUtil: TableUtil;
  tableDirective: TableDirective;
  Operations = Operations;
  waitingForExport: boolean;
  globalFilterFields: any[] = [
    'calculationDate',
    'fund.name',
    'totalCommitted',
    'paidIn',
    'fairValue',
    'otherAssets',
    'otherLiabilities',
    'residualValue',
    'distributed',
    'totalValue',
    'grossIrr',
    'rvpi',
    'dpi',
    'tvpi',
    'netIrr',
    'netIrrAfterCarried',
  ];
  fundFilterFields: any[] = [
    'calculationDate',
    'totalCommitted',
    'paidIn',
    'fairValue',
    'otherAssets',
    'otherLiabilities',
    'residualValue',
    'distributed',
    'totalValue',
    'grossIrr',
    'rvpi',
    'dpi',
    'tvpi',
    'netIrr',
    'netIrrAfterCarried',
  ];
  isGptLoading: boolean = false;
  valuationsAiAnalysis: any = null;

  constructor(
    private translateService: TranslateService,
    private exportBackendService: ExportBackendService,
    private tableColumnVisibiltyModifier: TableColumnVisibilityModifier,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private qTableValuationService: QTableValuationService,
    private tableColumnFilterUtilService: TableColumnFilterUtilService,
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private permissionService: PermissionService,
    private featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
    private auditsService: AuditsService,
    private sanitizer: DomSanitizer,
    private valuationService: ValuationService,
  ) {
    super(sharedService);
    this.valuations = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }
  ngOnInit() {
    this.initButtons();
    if (this.fund != null) {
      this.qTableValuationService.filter.next({ fundId: this.fund.id });
      this.isGlobal = false;
    } else {
      this.isGlobal = true;
    }
    this.tableUtil = new TableUtil(
      this.qTableValuationService.getValuationsPage,
      this.getTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
  }

  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  addValuation() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.valuationManagement;
    let data: any = {};
    data.fund = this.fund;
    data.fundId = this.fundId;
    data.isAddMode = true;
    this.windowService
      .openWindowDeprecated(
        ValuationDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_VALUATION),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
          if (this.valuationsListByDateComponent) {
            this.valuationsListByDateComponent.loadValuations();
          }
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Valuation saved',
            'Success',
          );
        });
      });
  }

  editValuation(valuation: ValuationDTO) {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.valuationManagement;
    let data: any = {};
    data.valuation = valuation;
    data.isEditMode = true;
    data = { ...data, isReadOnlyAccessRights: !this.isValuationEditable(valuation) };
    this.windowService
      .openWindowDeprecated(
        ValuationDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_VALUATION),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Valuation saved',
            'Success',
          );
        });
      });
  }

  exportValuations() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'valuations',
        this.qTableValuationService.filter.getValue(),
        this.tableDirective.tableColumns.filter((col) => col.header != ''),
        'Valuations.csv',
      )
      .subscribe((_) => (this.waitingForExport = false));
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewValuationHistory(valuation) {
    let title = 'Revisions';
    var data = { entity: valuation, entityName: 'FundValuation' };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.TABLE').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-table',
        command: () => {
          this.showValuationByDate = false;
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.LIST').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-th-large',
        command: () => {
          this.showValuationByDate = true;
        },
      },

      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        visible: this.isGlobal && this.hasPermission('exportFundCashflowToExcel'),
        command: () => {
          this.exportValuations();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () => {
          this.tableColumnVisibiltyModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.VALUATION)
            .subscribe();
        },
      },
    ];
  }

  getTableColumns = () => {
    let tableColumns = TableConfig.getGlobalTableColumns(this.featureToggleService);
    if (!this.isGlobal) {
      tableColumns = this.tableColumnFilterUtilService.removeElementWithKeyEqual(tableColumns, 'header', [
        TableConfig.fundName,
      ]);
      return this.tableColumnEditorBackendService.getTableColumnsDynamically(
        ComponentIdentifierForVisibilityEnum.VALUATION,
        tableColumns,
      );
    }
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.VALUATION,
      tableColumns,
    );
  };
  get horizontalTableColumns() {
    return this.tableColumnFilterUtilService.removeElementWithKeyEqual(this.tableDirective?.tableColumns, 'header', [
      TableConfig.date,
      TableConfig.fundName,
    ]);
  }

  isValuationViewable(valuation) {
    return valuation.permissionLevel > 1;
  }

  isValuationEditable(valuation) {
    return valuation.permissionLevel > 2;
  }
  onToggle(event: Event, overlayPanel: any) {
    overlayPanel.toggle(event);
  }
  onPanelShow() {
    this.isGptLoading = true;
    this.analyseFundValuationslUsingAi();
  }

  analyseFundValuationslUsingAi(): void {
    this.valuationService.getValuationsGptAnalysis(this.fund.id).subscribe(
      async (res: string) => {
        const fixedCharsesult = this.fixParagraphWrongChars(res);
        const highlightedResult = this.highlightKeywords(fixedCharsesult);
        const rawHtml = await marked(highlightedResult);
        this.valuationsAiAnalysis = this.sanitizer.bypassSecurityTrustHtml(rawHtml);
        this.isGptLoading = false;
      },
      (error: any) => {
        console.error('Error fetching valuations analysis', error);
        this.isGptLoading = false;
      },
    );
  }

  highlightKeywords(text: string): string {
    const increaseRegex = /\b(increase|increasing|increased)\b/gi;
    const decreaseRegex = /\b(decrease|decreasing|decreased)\b/gi;

    return text
      .replace(increaseRegex, '<span style="color:#046104;">$&</span>')
      .replace(decreaseRegex, '<span style="color:#a50303;">$&</span>');
  }

  fixParagraphWrongChars(input: string): string {
    const replacements: { [key: string]: string } = {
      'Ã¨': 'è',
      'Ã©': 'é',
      'Ã ': 'à',
      'Ã§': 'ç',
      Ãª: 'ê',
      'Ã»': 'û',
      'Ã´': 'ô',
      'Ã®': 'î',
      'Ã¢': 'â',
      'Ã«': 'ë',
      'Ã¯': 'ï',
      'Ã¼': 'ü',
      'Ã¶': 'ö',
      'Ã¹': 'ù',
      'â€™': '’',
      'â€œ': '“',
      'â€': '”',
      'â€“': '–',
      'â€”': '—',
      'â€¢': '•',
      'â€¦': '…',
      Â: '',
      'Ã‰': 'É',
    };

    let fixedParagraph = input;

    for (const [wrongChar, correctChar] of Object.entries(replacements)) {
      const regex = new RegExp(wrongChar, 'g');
      fixedParagraph = fixedParagraph.replace(regex, correctChar);
    }

    return fixedParagraph;
  }
}
