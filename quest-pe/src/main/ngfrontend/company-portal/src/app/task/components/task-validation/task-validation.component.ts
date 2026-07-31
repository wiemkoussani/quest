import { Component, OnInit } from '@angular/core';
import { Window, ConfirmationDialogService } from 'window-lib';
import { TaskService } from '../../services/task.service';
import { FormElement } from 'src/app/deliverables/models/form-schema';
import { TemplateDataDto } from 'src/app/deliverables/models/template-data-dto';
import { LazyLoadService } from '../../../utils/services/lazy-load.service';
import { FormBuilderService } from 'src/app/deliverables/services/form-builder.service';
import { ScenarioPeriod } from 'src/app/utils/models/scenario-period';

@Component({
  selector: 'app-task-validation',
  templateUrl: './task-validation.component.html',
  styleUrls: ['./task-validation.component.css'],
})
export class TaskValidationComponent extends Window implements OnInit {
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();

  constructor(
    private taskService: TaskService,
    private moduleLoadService: LazyLoadService,
    private formBuilder: FormBuilderService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super();
  }

  ngOnInit() {}

  cancel() {
    this.closeEvent.emit();
  }

  submitTask() {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to submit ?').subscribe(() => {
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
}
