import { Component, OnInit, Input } from '@angular/core';

@Component({
  selector: 'app-mail',
  templateUrl: './mail.component.html',
  styleUrls: ['./mail.component.css'],
})
export class MailComponent implements OnInit {
  @Input() emails: any[];
  myemails: string[] = [];
  newEmail: string = '';
  validmail: boolean = true;
  editMode: boolean = false;
  editIndex: number = null;

  constructor() {}

  ngOnInit() {
    this.emails.map((email) => {
      this.myemails.push(email.emaildata);
    });
  }

  add(email: string) {
    if (!this.editMode) {
      this.myemails.push(email);
      this.newEmail = '';
    } else {
      this.myemails[this.editIndex] = email;
      this.newEmail = '';
      this.editMode = false;
    }
  }
  validateEmail() {
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    this.validmail = re.test(String(this.newEmail).toLowerCase());
    return re.test(String(this.newEmail).toLowerCase());
  }
  delete(index: number) {
    this.myemails.splice(index, 1);
  }
  edit(oldEmail: string, index: number) {
    this.newEmail = oldEmail;
    this.editMode = true;
    this.editIndex = index;
  }
}
