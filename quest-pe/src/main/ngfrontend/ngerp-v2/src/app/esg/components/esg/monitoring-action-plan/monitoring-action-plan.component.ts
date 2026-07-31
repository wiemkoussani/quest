import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  Input,
  Output,
  EventEmitter,
} from '@angular/core';
import { AddActionPlanHitoryComponent } from '../add-action-plan-hitory/add-action-plan-hitory.component';
import { EsgActionPlanHistory } from '../../../models/esg-action-plan-history';
import { EDIT_ACTION_PLAN_HISTORY_DIALOG_CONFIG, ADD_ACTION_PLAN_HISTORY_DIALOG_CONFIG } from '../esg-config';
import { WindowService, WindowConfigService } from 'window-lib';

@Component({
  selector: 'app-monitoring-action-plan',
  templateUrl: './monitoring-action-plan.component.html',
  styleUrls: ['./monitoring-action-plan.component.css'],
})
export class MonitoringActionPlanComponent implements OnInit {
  // @Input() addedActionPlanHitory : EsgActionPlanHistory ;
  @Output() notify = new EventEmitter<Array<EsgActionPlanHistory>>();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  @ViewChild('addActionPlanHistory', { read: ViewContainerRef, static: true })
  addActionPlanHistoryContainerRef: ViewContainerRef;
  addActionPlanHitoryComponent: AddActionPlanHitoryComponent;
  display: boolean;
  data: any;
  actionPlanHistorys = new Array<EsgActionPlanHistory>();
  history = new EsgActionPlanHistory();
  editMode: boolean = false;
  editIndex: number;
  @Output() dataChangeEvent = new EventEmitter();

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private windowService?: WindowService,
    private windowConfigService?: WindowConfigService,
  ) {}
  colsMonitoring: any[];

  ngOnInit() {
    this.colsMonitoring = [
      { field: 'date', header: 'Date' },
      { field: 'Progress', header: 'Progress' },
      { field: 'description', header: 'Description' },
    ];
    this.actionPlanHistorys = this.data.actionPlanHistorys;
    if (!this.actionPlanHistorys) {
      this.actionPlanHistorys = [];
    }
  }

  add() {
    if (!this.editMode) {
      this.insertaddActionPlanHistory();
    }
  }
  save() {
    this.dataChangeEvent.emit(this.actionPlanHistorys);
    this.closeEvent.emit('close');
  }
  insertaddActionPlanHistory() {
    this.windowService
      .openWindowDeprecated(AddActionPlanHitoryComponent, null, ADD_ACTION_PLAN_HISTORY_DIALOG_CONFIG)
      .then((actionPlanHistoryWindow) => {
        actionPlanHistoryWindow.onDataChange.subscribe((res) => {
          this.actionPlanHistorys.push(res);
        });
      });
  }
  deleteHistoryActionPlan(history) {
    this.actionPlanHistorys.splice(history.index, 1);
  }
  editHistoryActionPlan(history) {
    this.editIndex = this.actionPlanHistorys.indexOf(history);
    let data: any = {};
    data.actionPlanHistory = history;
    data.editMode = true;
    this.windowService
      .openWindowDeprecated(AddActionPlanHitoryComponent, data, EDIT_ACTION_PLAN_HISTORY_DIALOG_CONFIG)
      .then((actionPlanHistoryWindow) => {
        actionPlanHistoryWindow.onDataChange.subscribe((res) => {
          this.actionPlanHistorys[this.editIndex] = res;
        });
      });
    this.editMode = false;
  }
  cancel() {
    this.closeEvent.emit('close');
  }
}
