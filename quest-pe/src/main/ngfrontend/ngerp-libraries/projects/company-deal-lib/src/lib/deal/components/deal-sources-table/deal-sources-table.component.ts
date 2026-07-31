import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import { DealSource } from 'models-lib';
import { DealSourcesComponent } from '../deal-sources/deal-sources.component';
import { ConfirmationDialogService, WindowService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';

@Component({
  selector: 'lib-deal-sources-table',
  templateUrl: './deal-sources-table.component.html',
  styleUrls: ['./deal-sources-table.component.css'],
})
export class DealSourcesTableComponent implements OnInit {
  @Input() displayed: boolean = true;
  @Input() required: boolean = false;
  @Input() readOnly: boolean = false;
  @Input() dealId: number = null;
  @Input() dealSources: any[] = [];
  @Output() dealSourcesChange = new EventEmitter();

  constructor(
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
  ) {}

  ngOnInit(): void {}

  addDealSource() {
    const data = {
      dealSource: new DealSource(),
      dealId: this.dealId,
      parameters: undefined,
    };
    const windowConfig: any = {
      width: 600,
      title: 'Deal Source',
      tutoInfo: INTRO_CONFIG_PIPELINE.manageDealSource,
    };

    this.windowService.openWindowDeprecated(DealSourcesComponent, data, windowConfig).then((dealSourceWindow) => {
      dealSourceWindow.onDataChange.subscribe((res: DealSource) => this.dealSources.unshift(res));
      this.dealSourcesChange.emit(this.dealSources);
    });
  }

  editDealSource(dealSource: DealSource, rowIndex: number) {
    const data = {
      dealSource,
      dealId: this.dealId,
      parameters: undefined,
    };
    const windowConfig = {
      width: 600,
      title: 'Deal source',
      tutoInfo: INTRO_CONFIG_PIPELINE.manageDealSource,
    };

    this.windowService.openWindowDeprecated(DealSourcesComponent, data, windowConfig).then((dealSourceWindow) => {
      dealSourceWindow.onDataChange.subscribe((res: DealSource) => (this.dealSources[rowIndex] = res));
      this.dealSourcesChange.emit(this.dealSources);
    });
  }

  deleteDealSource(selectedIndex: number) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this deal source ?')
      .subscribe(() => {
        this.dealSources = this.dealSources.filter((source, index) => index != selectedIndex);
        this.dealSourcesChange.emit(this.dealSources);
      });
  }
}
