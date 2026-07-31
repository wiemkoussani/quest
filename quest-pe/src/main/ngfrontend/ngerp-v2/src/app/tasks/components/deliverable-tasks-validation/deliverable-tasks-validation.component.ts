import { Component, OnInit } from '@angular/core';
import { Window, ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { TasksService } from '../../services/tasks.service';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { FormBuilderService } from '../../../deliverables/services/form-builder.service';
import { ScenarioPeriod } from 'src/app/deliverables/models/scenario-period';
import { Subject } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { ReasonOfRejectionComponent } from '../reason-of-rejection/reason-of-rejection.component';
import { SMALL } from 'utils-lib';
import { REASON_OF_REJECTION_CONFIG } from '../../../pipeline/pipeline.config';

@Component({
  selector: 'app-deliverable-tasks-validation',
  templateUrl: './deliverable-tasks-validation.component.html',
  styleUrls: ['./deliverable-tasks-validation.component.css'],
})
export class DeliverableTasksValidationComponent extends Window implements OnInit {
  submitted: boolean = false;
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  excelLikeStates = new Subject<any>();
  footerShown: boolean = true;
  validationStep: string = 'validation';
  translateData: any;
  details: any;
  constructor(
    private translateService: TranslateService,
    private taskService: TasksService,
    private formBuilder: FormBuilderService,
    private moduleLoadService: ModuleLoadService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    super();
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }
  ngOnInit() {
    this.excelLikeStates.asObservable().subscribe((response) => {
      if (response.header == 'valid') {
        if (this.validationStep == 'validation') {
          this.sendTask();
        } else if (this.validationStep == 'post-validation') {
          this.confirmTask();
        }
      } else if (response.header == 'invalid') {
        this.confirmationDialogService.displayAlertModal(this.details.FILL_MANDATORY_FIELDS);
      }
    });
  }
  rejectTask() {
    this.confirmationDialogService.displayConfirmModal(this.translateData.REJECT_TASK).subscribe(() => {
      let data = {
        taskId: this.data.taskInstanceValidationRequestId,
        taskType: 'DELIVERABLE_TASK_INSTANCE_VALIDATION',
      };
      this.windowService
        .openWindow(
          ReasonOfRejectionComponent,
          data,
          this.windowConfigService.createConfig(SMALL, 'Reason of rejection'),
          REASON_OF_REJECTION_CONFIG,
        )
        .then((window) =>
          window.onDataChange.subscribe((res) => {
            this.closeEvent.emit();
            this.dataChangeEvent.emit('Rejection');
          }),
        );
    });
  }
  closeWindow() {
    this.closeEvent.emit();
  }
  sendTask() {
    this.confirmationDialogService.displayConfirmModal(this.translateData.SURE_TO_SUBMIT).subscribe(() => {
      this.taskService.submitTask(this.data.taskId).subscribe(
        () => {
          this.dataChangeEvent.emit('Validation');
          this.closeEvent.emit();
        },
        (err) => {
          if (err.status == 401) {
            this.dataChangeEvent.emit('Unauthorized');
            this.closeEvent.emit();
          }
        },
      );
    });
  }
  confirmTask() {
    this.confirmationDialogService.displayConfirmModal(this.details.CONFIRM_TASK).subscribe(() => {
      this.taskService.confirmDeliverableTask(this.data.taskInstanceValidationRequestId, 0).subscribe(
        () => {
          this.closeEvent.emit();
          this.dataChangeEvent.emit('Validation');
        },
        (msg) => {
          this.confirmationDialogService
            .displayConfirmModal(`${msg.error}<br> Would you like to <b>overwrite</b> old data ?`)
            .subscribe(() => {
              this.taskService.confirmDeliverableTask(this.data.taskInstanceValidationRequestId, 1).subscribe(() => {
                this.closeEvent.emit();
                this.dataChangeEvent.emit('Validation');
              });
            });
        },
      );
    });
  }
}
