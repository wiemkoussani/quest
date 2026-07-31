import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { Role } from 'models-lib';

@Component({
  selector: 'app-role-dialog',
  templateUrl: './role-dialog.component.html',
  styleUrls: ['./role-dialog.component.css'],
})
export class RoleDialogComponent extends Window implements OnInit {
  selectedRoles: Role[] = [];

  constructor() {
    super();
  }

  ngOnInit() {
    console.log(this.data);
  }

  cancel() {
    this.closeEvent.emit();
  }

  isValidSave(): boolean {
    return this.selectedRoles.length != 0;
  }

  save() {
    if (this.isValidSave()) {
      this.dataChangeEvent.emit(this.selectedRoles);
      this.closeEvent.emit();
    }
  }
}
