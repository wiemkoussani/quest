import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { FeesHistory } from '../../models/fees-history';
import { WindowService, WindowConfigService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { AddFeesHistoryComponent } from '../add-fees-history/add-fees-history.component';
import { ADD_FEES_HISTORY_CONFIG } from '../../fees-config';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { EntityAuditEnum, STableConfig } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { FeesService } from '../../services/fees.service';

@Component({
  selector: 'app-fees-history',
  templateUrl: './fees-history.component.html',
  styleUrls: ['./fees-history.component.css'],
})
export class FeesHistoryComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  feesHistories: FeesHistory[];

  cols: any[];
  waitingForExport = false;
  tableColumns = this.feesService.getFeesHistoryTableColumns();

  sTableConfig: STableConfig = {
    includeVisibilityModification: false,
    includePagination: false,
    isNoRecordsVisible: true,
  };

  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private feesService: FeesService,
    sharedService: SharedAuditService,
    private exportBackendService: ExportBackendService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.feesHistories = [];
  }

  ngOnInit() {
    this.feesHistories = this.data.histories;
  }
  addHistory() {
    let windowConf = { ...ADD_FEES_HISTORY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addFeeHistory;
    this.windowService
      .openWindowDeprecated(
        AddFeesHistoryComponent,
        null,
        this.windowConfigService.createConfig(windowConf, 'Add fees history'),
      )
      .then((feesHistoryWindow) => {
        feesHistoryWindow.onDataChange.subscribe((res) => {
          this.feesHistories.push(res);
        });
      });
  }
  editHistory(feesHistory, index) {
    let windowConf = { ...ADD_FEES_HISTORY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editFeeHistory;
    this.windowService
      .openWindowDeprecated(
        AddFeesHistoryComponent,
        feesHistory,
        this.windowConfigService.createConfig(windowConf, 'Edit fees history'),
      )
      .then((feesHistoryWindow) => {
        feesHistoryWindow.onDataChange.subscribe((res) => {
          this.feesHistories[index] = res;
        });
      });
  }

  viewHistory(feesHistory?) {
    const title = 'Revisions';
    const data = { entity: feesHistory, entityName: EntityAuditEnum.FEES_HISTORY };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  save() {
    this.dataChangeEvent.emit(this.feesHistories);
    this.closeEvent.emit();
  }

  removeHistory(rowIndex) {
    this.feesHistories.splice(rowIndex, 1);
  }

  cancel() {
    this.closeEvent.emit();
  }

  exportFeesHistory() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity('', `portfolio/fees-history/${this.data.feesId}`, null, this.tableColumns, 'feesHistory.csv')
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }
}
