import { Component, EventEmitter, Input, OnInit } from '@angular/core';
import { CustomGridsterComponent } from '../../../models/custom-gridster-component';
import { GridsterConfig, GridsterItem } from 'angular-gridster2';
import { GridsterConfigService } from 'src/app/reporting-dashboard/services/gridster-config.service';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';

@Component({
  selector: 'app-grids',
  templateUrl: './grids.component.html',
  styleUrls: ['./grids.component.css'],
})
export class GridsComponent implements OnInit {
  @Input() reportingType: number;
  @Input() customGridsterComponents: CustomGridsterComponent[];
  @Input() usedWidgets;
  @Input() widgetsMap;
  @Input() initializer;
  @Input() editMode = true;

  draggedWidget: any;
  gridsterOptions: GridsterConfig;
  gridResizeEvent: EventEmitter<any> = new EventEmitter();
  itemResizeEvent: EventEmitter<any> = new EventEmitter();

  constructor(
    private gridsterConfigService: GridsterConfigService,
    private reportingEvents: ReportingEventsService,
    private eventService: ReportingEventsService,
  ) {
    this.gridsterOptions = this.gridsterConfigService.gridsterLayoutOptions;
  }

  ngOnInit() {
    this.gridsterOptions.gridSizeChangedCallback = this.gridSizeChanged.bind(this);
    this.gridsterOptions.resizable.stop = this.itemResizeEventStop.bind(this);
  }

  gridSizeChanged() {
    this.gridResizeEvent.emit(1000);
  }

  itemResizeEventStop(item: GridsterItem) {
    this.itemResizeEvent.emit(item);
    this.reportingEvents.dashboardResized.next(true);
  }

  reflow() {
    this.gridsterOptions.api.resize();
    this.gridResizeEvent.emit(500);
  }

  dropGridsterItemContent(i: number) {
    this.customGridsterComponents[i].key = this.draggedWidget;
    this.customGridsterComponents[i] = { ...this.customGridsterComponents[i] };
  }


  removeItem(index: number) {
    this.customGridsterComponents.splice(index, 1);
  }

  clearCell(index: number) {
    this.customGridsterComponents[index].key = undefined;
    this.customGridsterComponents[index].initData = undefined;
    this.customGridsterComponents[index] = { ...this.customGridsterComponents[index] };
  }

  addGridsterItem(): void {
    this.customGridsterComponents.push({
      cols: 2,
      rows: 2,
      x: 0,
      y: 0,
      id: undefined,
      key: undefined,
      initData: undefined,
    });
  }

  clearAll() {
    this.customGridsterComponents = [];
    this.eventService.onClearAll.next('clear');
  }

  onDataChangeHandler($event, i) {
    this.customGridsterComponents[i].data = $event;
  }
}
