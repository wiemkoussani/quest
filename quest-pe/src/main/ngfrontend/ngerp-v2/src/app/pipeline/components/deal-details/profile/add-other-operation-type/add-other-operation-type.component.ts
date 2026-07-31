import { Component, OnInit, Output, EventEmitter, Input } from '@angular/core';
import { isNil } from 'lodash';
import { NotificationStatusEnum, Parameter } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-add-other-operation-type',
  templateUrl: './add-other-operation-type.component.html',
  styleUrls: ['./add-other-operation-type.component.css'],
})
export class AddOtherOperationTypeComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  label: string;
  submitted: boolean;
  constructor(private globalMessageService: GlobalMessageService) {}

  ngOnInit() {}
  save(invalidForm) {
    this.submitted = true;
    if (isNil(this.label) || this.label.length == 0) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    let param = new Parameter();
    param.value = this.label;
    param.type = this.data.type;
    console.log('valid save!!', param);
    this.dataChangeEvent.emit(param);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
