import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import {
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  WindowConfig,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AddInstrumentComponent } from '../add-instrument/add-instrument.component';
import { InstrumentInfo } from '../../models/instrumentInfo';
import { AuditComponent, ContentUtil, TableDirective } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { InstrumentsService } from '../../services/instruments.service';
import { TableConfig } from '../../instrument-config';
import { ComponentIdentifierForVisibilityEnum, EntityAuditEnum, TableColumn } from 'models-lib';
import { OverlayPanel } from 'primeng/overlaypanel';
import { InstrumentEditComponent } from '../instrument-edit/instrument-edit.component';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { TranslateService } from '@ngx-translate/core';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { takeUntil } from 'rxjs/operators';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-instrument-list',
  templateUrl: './instrument-list.component.html',
  styleUrls: ['./instrument-list.component.css'],
})
export class InstrumentListComponent extends AuditComponent implements OnInit, OnDestroy {
  destroyed$: Subject<{}> = new Subject();
  tableDirective: TableDirective;
  instruments: InstrumentInfo[] = [];
  translationData: any;
  tableUtil = new TableUtil(
    this.instrumentService.getInstrumentPage,
    this.instrumentService.getInstrumentsTableColumns,
    TableConfig.converter,
    new Map<string, string>(),
  );
  items: any;
  translateItems: any;
  waitingForExport = false;
  Operations = Operations;
  constructor(
    private translateService: TranslateService,
    private exportBackendService: ExportBackendService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public instrumentService: InstrumentsService,
    sharedService: SharedAuditService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private translate: TranslateService,
    public featureToggleService: FeatureToggleService,
    private globalDeleteService: GlobalDeleteService,
  ) {
    super(sharedService);
    this.translateService.get('INSTRUMENT').subscribe((res) => {
      this.translationData = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateItems = res;
    });
  }

  ngOnInit(): void {
    this.setTranslationData();
    this.instrumentService.companyId = this.data?.companyId;
    this.instrumentTemplates = TableConfig.getInstrumentTableColumns(this.featureToggleService);
    this.initButtons().then();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadTable();
      });
  }

  addInstrument() {
    const INSTRUMENT_ADD_CONFIG: WindowConfig = {
      width: 600,
      title: this.translationData.ADD_INSTRUMENT_WINDOW,
    };

    const windowConf = { ...INSTRUMENT_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addInstrument;
    this.windowService
      .openWindow(
        AddInstrumentComponent,
        this.data,
        this.windowConfigService.createConfig(windowConf, this.translationData.ADD_INSTRUMENT_WINDOW),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((instrument) => {
          this.tableDirective.reloadTable();
          this.editInstrument(instrument);
        });
      });
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  editInstrument(instrument: InstrumentInfo) {
    const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
      width: 600,
      title: 'Update Instrument',
    };
    const windowConf = { ...INSTRUMENT_UPDATE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editInstrument;
    let data: any = {
      instrumentId: instrument.id,
      type: instrument.instrumentType,
      relatedToEntity: this.data?.relatedToEntity,
    };
    if (instrument) {
      data = { ...data, isReadOnlyAccessRights: !this.isInstrumentEditable(instrument) };
    }

    this.windowService
      .openWindow(InstrumentEditComponent, data, this.windowConfigService.createConfig(windowConf, 'Update Instrument'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe(() => {
          this.tableDirective.reloadTable();
        });
      });
  }

  setTranslationData() {
    this.translationData = this.translate.instant('INSTRUMENT');
  }

  viewHistory(instrument?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: instrument, entityName: EntityAuditEnum.INSTRUMENT };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.INSTRUMENTS)
            .subscribe(),
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportInstruments();
        },
      },
    ];
  }
  exportInstruments() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'instruments',
        this.instrumentService.filter.getValue(),
        this.tableDirective.tableColumns,
        'Instruments.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  isInstrumentViewable(instrument: InstrumentInfo) {
    return instrument.permissionLevel > 1;
  }

  isInstrumentEditable(instrument: InstrumentInfo) {
    return instrument.permissionLevel > 2;
  }

  isInstrumentDeletable(instrument: InstrumentInfo): boolean {
    return instrument.permissionLevel === 4;
  }
  protected readonly ContentUtil = ContentUtil;
  instrumentTemplates: TableColumn[] = [];

  ngOnDestroy(): void {
    this.destroyed$.next(true);
  }
}
