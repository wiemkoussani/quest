import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { ExpectedExitOutlook } from '../../models/expected-exit-outlook';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-add-expected-exit-outlook',
  templateUrl: './add-expected-exit-outlook.component.html',
  styleUrls: ['./add-expected-exit-outlook.component.css'],
})
export class AddExpectedExitOutlookComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  expectedExitOutlook: ExpectedExitOutlook;
  exitTypes: any[] = [];

  submitted: boolean;

  constructor(private globalMessageService: GlobalMessageService, private datePipe: DatePipe) {}

  ngOnInit(): void {
    console.log(this.expectedExitOutlook);
    this.exitTypes = this.data.exitTypes;
    this.expectedExitOutlook =
      this.data.expectedExitOutlook == undefined ? new ExpectedExitOutlook() : this.data.expectedExitOutlook;
    if (this.expectedExitOutlook.startProcessDate) {
      const startDate: string = this.datePipe.transform(
        this.expectedExitOutlook.startProcessDate,
        "EEE MMM dd yyyy HH:mm:ss 'GMT'Z (zzzz)",
      );

      this.expectedExitOutlook.startProcessDate = new Date(startDate);
    }
  }
  validSave(invalidForm: boolean): boolean {
    let isValid =
      !isNil(this.expectedExitOutlook.startProcessDate) &&
      this.expectedExitOutlook.expectedExits.length > 0;
    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }

    return isValid;
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.globalMessageService.NotificationPopupGenerator(
      NotificationStatusEnum.Success,
      NotificationTypeEnum.Save,
      EntityEnum.EXITOUTLOOK,
    );
    this.dataChangeEvent.emit(this.expectedExitOutlook);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
