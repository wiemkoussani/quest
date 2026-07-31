import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CustomFieldSet, CustomForm } from 'models-lib';
import { CdkDragDrop, moveItemInArray } from '@angular/cdk/drag-drop';
import { ConfirmationDialogService } from 'window-lib';

@Component({
  selector: 'app-update-field-set-dialog',
  templateUrl: './update-field-set-dialog.component.html',
  styleUrls: ['./update-field-set-dialog.component.css'],
})
export class UpdateFieldSetDialogComponent implements OnInit {
  @Input() data: {
    customForm: CustomForm;
    pickedFieldset: CustomFieldSet;
  };
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  updatedFieldsetName: string = '';
  staticFieldsetCounter: number = 0;
  errorMsg: string = '';
  orderErrorMsg: string = '';

  constructor(private confirmationDialogService: ConfirmationDialogService) {}

  ngOnInit(): void {
    this.updatedFieldsetName = this.data.pickedFieldset.fieldsetName;

    //Count number of static field-sets, so we assign the custom field-sets order correctly.
    this.staticFieldsetCounter = this.data.customForm.fieldSets.filter(
      (fieldset: CustomFieldSet) => fieldset.staticFieldset,
    ).length;
  }

  save() {
    this.updatedFieldsetName = this.updatedFieldsetName.trim().replace(/  +/g, ' ');

    if (this.updatedFieldsetName === '') {
      this.updatedFieldsetName = '';
      this.errorMsg = '* Fieldset name is empty!';
      return;
    }
    if (this.nameExist()) {
      this.errorMsg = '* Fieldset name already exists!';
      return;
    }

    this.data.pickedFieldset.fieldsetName = this.updatedFieldsetName;

    this.data.customForm.fieldSets = this.data.customForm.fieldSets.map((fieldset, index) => {
      if (!fieldset.staticFieldset) {
        fieldset.order = index;
      }
      return fieldset;
    });

    this.dataChangeEvent.emit(this.data.customForm);
    this.closeEvent.emit();
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }

  delete(fieldsetToDelete: CustomFieldSet) {
    let dialogConfirmationMsg: string = '';
    if (fieldsetToDelete.id == null || fieldsetToDelete.fields.length == 0) {
      dialogConfirmationMsg = 'Are you sure about deleting this Fieldset?';
    } else if (fieldsetToDelete.fields.length > 0) {
      dialogConfirmationMsg = `This Fieldset has ${fieldsetToDelete.fields.length} fields! \n
                              Are you sure about deleting this Fieldset?`;
    }
    this.confirmationDialogService.displayConfirmModal(dialogConfirmationMsg, null).subscribe(() => {
      for (let fieldset of this.data.customForm.fieldSets) {
        if (fieldset === fieldsetToDelete) {
          this.data.customForm.fieldSets = this.data.customForm.fieldSets.filter(
            (f) => f.fieldsetName !== fieldsetToDelete.fieldsetName,
          );
          if (fieldsetToDelete.id != null) {
            this.data.customForm.deletedFieldsetsIds.push(fieldsetToDelete.id);
            this.data.customForm.deletedFieldsIds = [
              ...this.data.customForm.deletedFieldsIds,
              ...fieldsetToDelete.fields.map((field) => field.id),
            ];
          }
          break;
        }
      }

      this.dataChangeEvent.emit(this.data.customForm);
      this.closeEvent.emit();
    });
  }

  nameExist() {
    for (let fieldset of this.data.customForm.fieldSets) {
      //If name was not updated, don't show message error.
      if (this.updatedFieldsetName === this.data.pickedFieldset.fieldsetName) return false;
      else if (fieldset.fieldsetName === this.updatedFieldsetName) return true;
    }
    return false;
  }

  drop(event: CdkDragDrop<string[]>) {
    //Drop custom fieldset only after the static fieldsets.
    if (event.currentIndex >= this.staticFieldsetCounter) {
      moveItemInArray(this.data.customForm.fieldSets, event.previousIndex, event.currentIndex);
      this.orderErrorMsg = '';
    } else {
      this.orderErrorMsg = "* You can't put custom fieldset above a predefined fieldset.";
    }
  }
}
