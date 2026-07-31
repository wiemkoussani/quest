import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { initializeConfiguration } from 'src/app/utils/config/app-initializer';
import { GrantTask } from '../../models/GrantTask';
import { GrantStepValidationService } from '../../services/grant-step-validation.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-grant-step-validation',
  templateUrl: './grant-step-validation.component.html',
  styleUrls: ['./grant-step-validation.component.css'],
})
export class GrantStepValidationComponent extends Window implements OnInit {
  comment: string = '';
  reasonOfRejection: string = '';
  grantTask: GrantTask;
  stepId: number;
  stepName: string;
  taskProcessable = true;

  constructor(private grantStepValidationService: GrantStepValidationService) {
    super();
  }

  ngOnInit(): void {
    this.initializeConfigurations();
  }

  initializeConfigurations() {
    if (this.data !== null) {
      this.grantTask = this.data.grantTask;
      this.stepId = this.data.idStep;
      this.stepName = this.data.stepName;
    }
  }

  submit() {
    if (this.isTaskProcessable()) {
      this.grantTask.validation = true;
      this.grantStepValidationService
        .saveStepValidation(this.grantTask, this.stepId, this.comment, this.reasonOfRejection)
        .subscribe(() => {
          this.dataChangeEvent.emit();
        });
      this.closeEvent.emit();
    }
  }

  reject() {
    if (this.isTaskProcessable()) {
      this.grantTask.validation = false;
      this.grantStepValidationService
        .saveStepValidation(this.grantTask, this.stepId, this.comment, this.reasonOfRejection)
        .subscribe(() => {
          this.dataChangeEvent.emit();
        });
      this.closeEvent.emit();
    }
  }

  isTaskProcessable() {
    if (this.taskProcessable) {
      this.taskProcessable = false;
      return true;
    }
    return false;
  }
}
