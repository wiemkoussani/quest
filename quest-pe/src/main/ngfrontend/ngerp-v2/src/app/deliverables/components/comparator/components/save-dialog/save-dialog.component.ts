import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { isNil } from 'lodash';
import { noop } from 'rxjs';

@Component({
  selector: 'app-save-dialog',
  templateUrl: './save-dialog.component.html',
  styleUrls: ['./save-dialog.component.css'],
})
export class SaveDialogComponent extends Window implements OnInit {
  configName: string;
  submitted: boolean;

  constructor() {
    super();
  }

  ngOnInit() {
    !isNil(this.data.configurationName) ? (this.configName = this.data.configurationName) : noop();
  }

  cancel() {
    this.closeEvent.emit();
  }

  saveConfiguration() {
    this.submitted = true;
    if (isNil(this.configName) || this.configName.length == 0) {
      return;
    }
    this.dataChangeEvent.emit(this.configName);
    this.cancel();
  }
}
