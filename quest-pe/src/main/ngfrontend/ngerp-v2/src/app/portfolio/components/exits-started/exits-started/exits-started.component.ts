import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ExitStartedService } from '../../../services/exit-satrted.service';
import { ConfirmationDialogService, Window, WindowConfigService, WindowService } from 'window-lib';
import { DealDetailsComponent } from '../../../../pipeline/components/deal-details/deal-details.component';
import { DEAL_DETAILS_CONFIG } from '../../../portfolio.config';
import { FilterService, TableDirective } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { TableConfig } from '../exit-started.config';
import { DealVisibility, PageQuery } from 'models-lib';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';

@Component({
  selector: 'app-exits-started',
  templateUrl: './exits-started.component.html',
  styleUrls: ['./exits-started.component.css'],
})
export class ExitsStartedComponent extends Window implements OnInit {
  @Input() deal: any;
  tableDirective: TableDirective;
  records: number = 0;
  tableUtil = new TableUtil(
    this.exitStartedService.loadExitStartedsPage,
    TableConfig.getExitStartedTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  @Output() editEvent = new EventEmitter<any>();
  value: any[] = [];
  @ViewChild('ExitDeal', { read: ViewContainerRef, static: true }) exitDeal: ViewContainerRef;

  constructor(
    private exitStartedService: ExitStartedService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    private overviewService: DealCompanyOverviewService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super();
  }

  ngOnInit() {}

  async editExitStarted(data) {
    data.operation = 'exit';
    await this.overviewService
      .checkDealVisibility(data.id)
      .toPromise()
      .then((res) => {
        data.visibility = res.visibility;
      });
    if (data.visibility == DealVisibility.NONE || data.visibility == DealVisibility.PARTIAL) {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to view details');
      return;
    }
    this.windowService.openWindowDeprecated(DealDetailsComponent, data, DEAL_DETAILS_CONFIG);
  }
}
