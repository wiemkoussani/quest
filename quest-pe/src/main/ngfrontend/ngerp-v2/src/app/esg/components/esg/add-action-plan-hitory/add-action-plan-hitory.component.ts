import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { EsgActionPlanHistory } from '../../../models/esg-action-plan-history';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-add-action-plan-hitory',
  templateUrl: './add-action-plan-hitory.component.html',
  styleUrls: ['./add-action-plan-hitory.component.css'],
})
export class AddActionPlanHitoryComponent implements OnInit {
  display: boolean;
  actionPlanHistory: EsgActionPlanHistory = new EsgActionPlanHistory();
  editMode: boolean = false;
  date = new Date();
  progress: number;
  data: any;
  @Output() notify = new EventEmitter<EsgActionPlanHistory>();
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
  ) {}
  ngOnInit() {
    if (this.data) {
      this.editMode = this.data.editMode;
      this.actionPlanHistory = this.data.actionPlanHistory;
    }
    if (this.editMode == true) {
      this.progress = this.actionPlanHistory.progress;
      this.date = new Date(this.actionPlanHistory.date);
    } else {
      this.progress = 50;
    }
  }
  save(invalidForm: boolean) {
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (!this.editMode) {
      this.actionPlanHistory.date = this.date.valueOf();
      this.actionPlanHistory.progress = this.progress;
      this.notify.emit(this.actionPlanHistory);
      this.dataChangeEvent.emit(this.actionPlanHistory);
      this.closeEvent.emit('close');
    } else {
      this.actionPlanHistory.date = this.date.valueOf();
      this.actionPlanHistory.progress = this.progress;
      this.dataChangeEvent.emit(this.actionPlanHistory);
      this.closeEvent.emit('close');
    }
  }
  cancel() {
    this.closeEvent.emit('close');
  }
}
