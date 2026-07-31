import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { NoticesDialogComponent } from '../notices-dialog/notices-dialog.component';
import {
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
  INTRO_CONFIG_FUND,
  INTRO_CONFIG_ADMINISTRATION,
} from 'window-lib';
import {
  NOTICES_DIALOG_CONFIG,
  TableConfig,
  ADD_DRAWDOWN_CONFIG,
  NOTICE_REPORT_CONFIG,
  NOTICE_TEMPLATE_CONFIG,
} from '../../notices-config';
import { TableDirective, AuditComponent } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { NoticesService } from '../../services/notices.service';
import { Notice } from '../../models/notice';
import { NoticeFilter } from '../../models/notice-filter';
import { isNil, isUndefined } from 'lodash';
import { noop } from 'rxjs';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NoticePdfDataComponent } from '../notice-pdf-data/notice-pdf-data.component';
import { NoticePdfComponent } from '../notice-pdf/notice-pdf.component';
import { NoticeDistributionPdfComponent } from '../notice-distribution-pdf/notice-distribution-pdf.component';
import { NoticeReportConfigComponent } from '../notice-report-config/notice-report-config.component';
import { ImportTemplateMap } from 'src/app/utils/config/import-template-map';
import { ImportTemplateService } from 'src/app/utils/services/import-template.service';
import { switchMap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { NoticeImportTemplateConfigurationComponent } from '../notice-import-template-configuration/notice-import-template-configuration.component';
import { NoticeTemplateImportConfiguration } from '../../models/notice-template-import-configuration';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-notices-list',
  templateUrl: './notices-list.component.html',
  styleUrls: ['./notices-list.component.css'],
})
export class NoticesListComponent extends AuditComponent implements OnInit {
  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.noticesService.loadNoticesPage,
    this.noticesService.getNoticeTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  notices: Notice[] = [];
  noticeFilter: NoticeFilter = new NoticeFilter();
  uploadOn: boolean;
  componentName: any;

  constructor(
    private windowService: WindowService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    private noticesService: NoticesService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private templateImportService: ImportTemplateService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    console.log(this.data);
    this.noticesService.isGlobal = this.data.isGlobal;
    this.noticesService.readOnly = this.data.readOnly;
    this.noticesService.revisionId = this.data.revisionId;
    this.noticesService.fundId = this.data.id;
    !isNil(this.data.fund) ? this.noticeFilter.funds.push(this.data.fund) : noop();
    this.noticesService.filter.next(this.noticeFilter);
  }

  manageNotice(notice?: Notice) {
    var data: any = { fund: this.data.fund, isGlobal: this.data.isGlobal };
    !isNil(notice) ? (data.notice = notice) : noop();
    let windowConf = { ...NOTICES_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.manageNotice;
    this.windowService
      .openWindowDeprecated(
        NoticesDialogComponent,
        data,
        this.windowConfigService.createConfig(
          windowConf,
          !isNil(notice) ? this.componentName.EDIT_NOTICE : this.componentName.ADD_NOTICE,
        ),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
        });
      });
  }

  deleteNotice(notice: Notice) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this notice?').subscribe(() => {
      this.noticesService.deleteNotice(notice.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Notice deleted successfully',
          'Success',
        );
        this.tableDirective.reloadPage();
      });
    });
  }

  downloadNotice(notice: Notice) {
    var data: any = { fund: this.data.fund, notice };
    this.windowService
      .openWindowDeprecated(
        NoticePdfDataComponent,
        data,
        this.windowConfigService.createConfig(ADD_DRAWDOWN_CONFIG, this.componentName.NOTICE),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          res.type.label == 'Drawdown'
            ? this.invokeNoticePDFComponent(res, notice)
            : this.invokeDistributionNoticePDFComponent(res, notice);
        });
      });
  }

  invokeNoticePDFComponent(PDF_Data, notice: Notice) {
    var data: any = { preData: PDF_Data, fund: this.data.fund, notice };
    this.windowService
      .openWindowDeprecated(
        NoticePdfComponent,
        data,
        this.windowConfigService.createConfig(NOTICES_DIALOG_CONFIG, this.componentName.NOTICE_PDF),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          console.log(res);
        });
      });
  }

  invokeDistributionNoticePDFComponent(PDF_Data, notice: Notice) {
    var data: any = { preData: PDF_Data, fund: this.data.fund, notice };
    this.windowService
      .openWindowDeprecated(
        NoticeDistributionPdfComponent,
        data,
        this.windowConfigService.createConfig(NOTICES_DIALOG_CONFIG, this.componentName.NOTICE_PDF),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          console.log(res);
        });
      });
  }

  getConfig() {
    let data = { fundId: this.data.fund.id };
    this.windowService
      .openWindowDeprecated(
        NoticeReportConfigComponent,
        data,
        this.windowConfigService.createConfig(NOTICE_REPORT_CONFIG, this.componentName.NOTICE_REPORT_CONFIGURATION),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          console.log('res', res);
        });
      });
  }

  editDblClickEventHandler(notice: Notice) {
    this.data.isGlobal || (!this.data.isGlobal && this.hasUpdateOperationAccess()) ? this.manageNotice(notice) : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  viewHistory(cashflow?) {
    let title = 'Revisions';
    var data = { entity: cashflow, entityName: EntityAuditEnum.NOTICE };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  openFileImportWindow() {
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    let data = new ImportFileData('NOTICE', true, 'notices');
    data.relatedId = this.data.fund.id;
    this.windowService
      .openWindow(
        ImportFileWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Import ${this.data.fund.name} ${data.importName} File`),
      )
      .then((window) => {
        window.onDataChange.subscribe((close) => {
          setTimeout(() => {
            this.tableDirective.reloadPage();
          }, 500);
        });
      });
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
