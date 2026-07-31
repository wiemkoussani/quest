import { AfterViewChecked, AfterViewInit, Component, OnInit } from '@angular/core';
import { WatchList } from '../../models/watch-list';
import { ExitStartedService } from '../../services/exit-satrted.service';
import { ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { DealDetailsComponent } from '../../../pipeline/components/deal-details/deal-details.component';
import { DEAL_DETAILS_CONFIG, TableConfig } from '../../portfolio.config';
import { TableUtil } from '../../../utils/models/table-util';
import { DealVisibility, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableDirective } from 'utils-lib';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';

@Component({
  selector: 'app-watch-list',
  templateUrl: './watch-list.component.html',
  styleUrls: ['./watch-list.component.css'],
})
export class WatchListComponent implements OnInit {
  tableDirective: TableDirective;

  watchList: WatchList[] = [];

  tableUtil = new TableUtil(
    this.exitStartedService.getWatchList,
    this.exitStartedService.getWatchListTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );

  constructor(
    private exitStartedService: ExitStartedService,
    private windowConfigService: WindowConfigService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private windowService: WindowService,
    private overviewService: DealCompanyOverviewService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  items: any[];

  ngOnInit() {
    this.initButtons();
  }
  async editWatchList(data) {
    data.operation = 'profile';
    await this.overviewService
      .checkDealVisibility(data.id)
      .toPromise()
      .then((res) => {
        data.visibility = res.visibility;
      });
    if (data.visibility == DealVisibility.NONE) {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to view details');
      return;
    }
    this.windowService.openWindowDeprecated(DealDetailsComponent, data, DEAL_DETAILS_CONFIG);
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.WATCHLIST)
            .subscribe(),
      },
    ];
  }
}
