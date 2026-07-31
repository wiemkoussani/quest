import { Component, OnInit, ViewChild } from '@angular/core';
import { SpvService } from '../../services/spv.service';
import { SpvGrid } from '../../models/spv-grid';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_PORTFOLIO } from 'window-lib';
import { SpvDetailsComponent } from './spv-details/spv-details.component';
import { ProfileComponent } from './spv-details/profile/profile.component';
import { SPV_DETAILS_CONFIG, TableConfig } from '../../portfolio.config';
import { ComponentIdentifierForVisibilityEnum, NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { TableDirective, LARGE } from 'utils-lib';
import { TableUtil } from '../../../utils/models/table-util';
import { Subject } from 'rxjs';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { takeUntil } from 'rxjs/operators';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

import { OverlayPanel } from 'primeng/overlaypanel';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';
import { DocumentsService } from 'src/app/documents/services/documents.service';

@Component({
  selector: 'app-spv',
  templateUrl: './spv.component.html',
  styleUrls: ['./spv.component.css'],
})
export class SpvComponent implements OnInit {
  @ViewChild('filterButton', { static: true }) filterButton;

  tableDirective: TableDirective;
  spvList: SpvGrid[] = [];
  tableUtil: TableUtil;
  destroyed$: Subject<{}> = new Subject();
  items: any;
  documentSources: any[] = [];
  constructor(
    private spvService: SpvService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private moduleLoadService: ModuleLoadService,
    public globalDeleteService: GlobalDeleteService,
    public featureToggleService: FeatureToggleService,
    public documentService: DocumentsService,
  ) {}

  ngOnInit(): void {
    this.initButtons();
    this.tableUtil = new TableUtil(
      this.spvService.loadSpvPage,
      this.getSpvTableColumns,
      null,
      TableConfig.getSpvFieldMapping(),
    );
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadPage();
      });
    this.getSPVDocumentSources();
  }
  getSPVDocumentSources() {
    let sourceRelated = new DocumentSourceDto('SPV', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      console.log(res);
      this.documentSources = res;
    });
  }
  addSpv() {
    let windowConf = { ...SPV_DETAILS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.addSPV;
    this.moduleLoadService.originModule = 'PortfolioModule';
    let documentSource = this.documentService.findBySectionName(this.documentSources, 'SPV.SPV_ITEMS.SPV_DOCUMENTS');
    let data = { documentSource };
    this.windowService
      .openWindowDeprecated(ProfileComponent, data, this.windowConfigService.createConfig(windowConf, 'New spv'))
      .then((addSpvWindow) => {
        addSpvWindow.onDataChange.subscribe((res) => {
          this.windowService.removeFromActiveWindow(addSpvWindow);
          this.tableDirective.reloadPage();
        });
      });
  }

  editSpv(entity: any) {
    let windowConf = { ...SPV_DETAILS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.editSPV;
    let title: string = 'New SPV';
    let documentSource = this.documentService.findBySectionName(this.documentSources, 'SPV.SPV_ITEMS.SPV_DOCUMENTS');
    let data = { ...entity, documentSource };
    this.windowService
      .openWindowDeprecated(
        SpvDetailsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Edit ${entity.shortName}`),
      )
      .then((addSpvWindow) => {
        addSpvWindow.onDataChange.subscribe((res) => {
          this.windowService.removeFromActiveWindow(addSpvWindow);
          this.tableDirective.reloadPage();
        });
      });
  }

  removeSpv(id: number) {
    this.spvService.verifieSpvDealExistence(id).subscribe((res) => {
      if (!res.exist) {
        this.confirmationDialogService.displayConfirmModal('Do you really want to delete this SPV ?').subscribe(() => {
          this.spvService.removeSpv(id).subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'SPV deleted',
              'Success',
            );
            this.tableDirective.table.first = 0;
            this.tableDirective.getPage(this.tableDirective.initialPage);
          });
        });
      } else {
        this.confirmationDialogService.displayAlertModal('This SPV can not be deleted!');
      }
    });
  }

  viewHistory(spv?) {
    let title = 'Revisions';
    var data = { entity: spv, entityName: EntityAuditEnum.SPV };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(SPV_DETAILS_CONFIG, title),
      )
      .then(() => {});
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.SPV)
            .subscribe(),
      },
    ];
  }
  getSpvTableColumns = () => {
    let tableColumns = TableConfig.getSpvTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.SPV,
      tableColumns,
    );
  };
}
