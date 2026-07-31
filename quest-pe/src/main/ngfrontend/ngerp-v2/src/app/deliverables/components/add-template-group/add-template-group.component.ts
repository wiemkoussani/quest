import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';

@Component({
  selector: 'app-add-template-group',
  templateUrl: './add-template-group.component.html',
  styleUrls: ['./add-template-group.component.css'],
})
export class AddTemplateGroupComponent extends Window implements OnInit {
  title: string;
  submitted: boolean = false;

  constructor() {
    super();
  }

  ngOnInit() {}

  cancel() {
    this.closeEvent.emit();
  }

  save(invalid: any) {
    this.dataChangeEvent.emit(this.title);
    this.closeEvent.emit();
  }
}
