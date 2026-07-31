import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { ShareholdingService } from '../../services/shareholding.service';
import { Item } from '../../../utils/components/process-items/ordered-items.component';

@Component({
  selector: 'app-add-captables-info-name',
  templateUrl: './add-captables-info-name.component.html',
  styleUrls: ['./add-captables-info-name.component.css'],
})
export class AddCaptablesInfoNameComponent implements OnInit {
  CapTable: any;
  submitted: boolean = false;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  data: any;
  editMode: boolean = false;
  constructor(private globalMessageService: GlobalMessageService, private shareholdingService: ShareholdingService) {}

  ngOnInit(): void {
    console.log(this.data);
    if (this.data != null && this.data.item != null) {
      this.CapTable = { name: this.data.item.value, id: this.data.item.id };
    } else {
      this.CapTable = { id: null, name: '' };
    }
  }

  validSave(invalidForm: boolean): boolean {
    let isValid = !isNil(this.CapTable.name) && this.CapTable.name.length != 0;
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
    if (this.CapTable.name != null) {
      this.CapTable.name = this.CapTable.name.replace(/\//g, ' ');
      this.dataChangeEvent.emit(this.CapTable);
      this.closeEvent.emit();
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
}
