import { Component, OnInit, Input } from '@angular/core';

@Component({
  selector: 'app-phone',
  templateUrl: './phone.component.html',
  styleUrls: ['./phone.component.css'],
})
export class PhoneComponent implements OnInit {
  @Input() phones: any[];
  myphones: string[] = [];
  newPhone: string = '+216';
  phone_number: string;
  editMode: boolean = false;
  editIndex: number = null;

  constructor() {}

  ngOnInit() {
    this.phones = [{ phonedata: '+26654852' }];
    this.phones.map((phone) => {
      this.myphones.push(phone.phonedata);
    });
  }

  add(phone: string) {
    if (!this.editMode) {
      this.myphones.push(phone);
      this.newPhone = '+216';
    } else {
      this.myphones[this.editIndex] = phone;
      this.newPhone = '+216';
      this.editMode = false;
    }
  }

  delete(index: number) {
    this.myphones.splice(index, 1);
  }
  edit(oldPhone: string, index: number) {
    this.newPhone = oldPhone;
    this.editMode = true;
    this.editIndex = index;
  }
}
