import { Component, OnInit, Input, Output, EventEmitter, ElementRef, Renderer2 } from '@angular/core';
import { ActionsStepsService } from '../../services/actions-steps.service';
import { Action } from 'src/app/actions-steps/models/action';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { noop } from 'rxjs';
import { ActionParameters } from '../../models/action-parameters';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditsService } from 'src/app/utils/services/audits.service';

@Component({
  selector: 'app-actions-steps-dialog',
  templateUrl: './actions-steps-dialog.component.html',
  styleUrls: ['./actions-steps-dialog.component.css'],
})
export class ActionsStepsDialogComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  actionParameters: ActionParameters = new ActionParameters();
  action: Action = new Action();
  submitted: boolean = false;

  constructor(
    sharedService: SharedAuditService,
    private actionsStepsService: ActionsStepsService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.data.isAddMode ? this.initializeNewAction() : noop();
    this.data.isEditMode ? (this.action = Object.assign(new Action(), this.data.action)) : noop();
    this.getActionParameters();
  }

  initializeNewAction() {
    this.action.progress = 50;
    this.action.actionDate = new Date();
  }

  getActionParameters() {
    this.actionsStepsService.getActionParameters().subscribe((res) => {
      res['owners'].map((user) => {
        user.name = `${user.firstName} ${user.lastName}`;
        this.actionParameters.owners.push(user);
      });
    });
  }

  saveAction(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validActionSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (!isNil(this.data.dealId)) {
      this.actionsStepsService.saveAction(this.data.dealId, this.action).subscribe((res) => {
        this.emitAction(res);
      });
    } else if (!isNil(this.data.companyId)) {
      this.actionsStepsService.saveCompanyAction(this.data.companyId, this.action).subscribe((res) => {
        this.emitAction(res);
      });
    } else {
      this.emitAction(this.action);
    }
  }

  emitAction(action) {
    this.dataChangeEvent.emit(action);
    this.closeEvent.emit();
  }

  validActionSave() {
    return (
      !isNil(this.action.actionDate) &&
      !isNil(this.action.note) &&
      this.action.note.length != 0 &&
      !isNil(this.action.comment) &&
      this.action.comment.length != 0
    );
  }

  cancel() {
    this.closeEvent.emit();
  }
}
