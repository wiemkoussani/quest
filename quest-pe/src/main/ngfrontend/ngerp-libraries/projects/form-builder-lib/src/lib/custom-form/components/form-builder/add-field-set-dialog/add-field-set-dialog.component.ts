import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import { CustomFieldSet, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { globalMessageServiceInterface } from '../../../interfaces/global-message-service.interface';

@Component({
  selector: 'app-add-field-set-dialog',
  templateUrl: './add-field-set-dialog.component.html',
  styleUrls: ['./add-field-set-dialog.component.css'],
})
export class AddFieldSetDialogComponent implements OnInit {
  @Input() data: CustomFieldSet[];
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  newFieldset: CustomFieldSet;
  errorMsg: string = '';
  constructor(@Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface) {}

  ngOnInit(): void {
    const htmlID: string = Date.now().toString() + Math.random().toString();
    this.newFieldset = <CustomFieldSet>{
      id: null,
      htmlId: htmlID,
      fieldsetName: '',
      order: this.data.length,
      staticFieldset: false,
      fields: [],
    };
  }

  save() {
    if (this.newFieldset.fieldsetName.trim() === '') {
      this.newFieldset.fieldsetName = '';
      this.errorMsg = '* Fieldset name is empty!';
      return;
    }
    if (this.nameExist()) {
      this.errorMsg = '* Fieldset name already exists!';
      return;
    }
    this.newFieldset.fieldsetName = this.newFieldset.fieldsetName.trim().replace(/  +/g, ' ');
    this.globalMessageService.NotificationPopupGenerator(
      NotificationStatusEnum.Success,
      NotificationTypeEnum.Save,
      EntityEnum.FIELDSET,
    );
    this.dataChangeEvent.emit(this.newFieldset);
    this.closeEvent.emit();
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }

  nameExist() {
    for (let fieldset of this.data) {
      if (fieldset.fieldsetName === this.newFieldset.fieldsetName) {
        return true;
      }
    }
    return false;
  }

  /*    drop(event: CdkDragDrop<string[]>) {
        console.log("event.previousIndex: " + event.previousIndex)
        console.log("event.currentIndex: " + event.currentIndex)
        moveItemInArray(this.data, event.previousIndex, event.currentIndex);
    }*/
}
