import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { isNil } from 'lodash';
import { ImpactAccident } from '../../../../models/impact-accident';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-add-impact-accident',
  templateUrl: './add-impact-accident.component.html',
  styleUrls: ['./add-impact-accident.component.css'],
})
export class AddImpactAccidentComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  accident: ImpactAccident;
  submittedAccident: boolean;

  constructor(private globalMessageService: GlobalMessageService) {
    this.accident = new ImpactAccident();
  }

  ngOnInit() {
    if (!isNil(this.data)) this.accident = this.data;
  }

  save(invalidForm: boolean) {
    this.submittedAccident = true;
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
    this.dataChangeEvent.emit(this.accident);
    this.closeEvent.emit();
  }
  validSave(): any {
    return !isNil(this.accident.indicator.accidentType) && this.accident.indicator.accidentType.length > 0;
  }

  cancel() {
    this.accident = new ImpactAccident();
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
}
