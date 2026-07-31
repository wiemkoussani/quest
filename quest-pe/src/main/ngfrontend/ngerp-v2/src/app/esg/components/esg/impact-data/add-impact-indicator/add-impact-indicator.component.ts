import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { ImpactDataIndicatorValue } from '../../../../models/impact-data-indicator-value';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-add-impact-indicator',
  templateUrl: './add-impact-indicator.component.html',
  styleUrls: ['./add-impact-indicator.component.css'],
})
export class AddImpactIndicatorComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  indicator: ImpactDataIndicatorValue;
  submittedIndicator: boolean;

  constructor(private globalMessageService: GlobalMessageService) {
    this.indicator = new ImpactDataIndicatorValue();
  }

  ngOnInit() {
    if (!isNil(this.data)) this.indicator = this.data;
  }

  save(invalidForm: boolean) {
    this.submittedIndicator = true;
    if (!this.validSave()) {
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
    this.dataChangeEvent.emit(this.indicator);
    this.closeEvent.emit();
  }

  validSave() {
    return !isNil(this.indicator.indicator.name) && this.indicator.indicator.name.length > 0;
  }

  cancel() {
    this.indicator = new ImpactDataIndicatorValue();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
}
