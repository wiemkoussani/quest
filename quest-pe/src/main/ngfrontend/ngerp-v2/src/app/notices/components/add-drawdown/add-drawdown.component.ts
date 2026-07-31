import { Component, OnInit, Input } from '@angular/core';
import { isNil } from 'lodash';
import { Drawdown } from '../../models/drawdown';
import { Window } from 'window-lib';
import { NoticesService } from '../../services/notices.service';
import { MessageService, SelectItem } from 'primeng/api';
import { NOTICE_TYPES } from '../../notices-config';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-add-drawdown',
  templateUrl: './add-drawdown.component.html',
  styleUrls: ['./add-drawdown.component.css'],
})
export class AddDrawdownComponent extends Window implements OnInit {
  emptyAmount: any;
  submitted: boolean = false;
  drawdown: Drawdown = new Drawdown();
  noticeTypes: SelectItem[] = NOTICE_TYPES;
  type: any;

  constructor(private noticesService: NoticesService, private globalMessageService: GlobalMessageService) {
    super();
  }

  ngOnInit() {
    /*  !isNil(this.data)?this.drawdown=this.data:noop(); */
    if (this.data.isEditMode) {
      this.drawdown = this.data.entity;
      this.drawdown.type == 'DRAWDOWN'
        ? (this.type = { label: 'Drawdown', value: 'DRAWDOWN' })
        : (this.type = { label: 'Distribution', value: 'DISTRIBUTION' });
    }

    this.drawdown.date = !isNil(this.data.noticeDueDate)
      ? this.data.noticeDueDate
      : this.noticesService.noticeDueDate.getValue();
    console.log(this.type);
  }

  isValidSave() {
    return (
      !isNil(this.drawdown.label) &&
      !isNil(this.drawdown.date) &&
      !isNil(this.type) &&
      !isNil(this.type.label) &&
      this.type.label.length != 0
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    if (!this.isValidSave()) {
      return;
    }
    this.drawdown.type = this.type.value;
    this.dataChangeEvent.emit(this.drawdown);
    this.closeEvent.emit();
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  setLabel(event) {
    this.drawdown.label = event.label;
  }
}
