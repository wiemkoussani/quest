import { Component, OnInit, Output, EventEmitter, Input } from '@angular/core';
import { ConflectedContact } from '../../models/conflected-contact';
import { ConflectedContactService } from '../../services/conflected-contact.service';
import { OldContact } from '../../models/old-contact';
import { MergeContact } from '../../models/merge-contact';
@Component({
  selector: 'app-merge-contact',
  templateUrl: './merge-contact.component.html',
  styleUrls: ['./merge-contact.component.css'],
})
export class MergeContactComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();

  contactMap: any = {};
  mergeContact = new MergeContact();
  oldContact = new OldContact();
  conflectedContact = new ConflectedContact();
  done: boolean = false;
  constructor(private conflectedcontactservice: ConflectedContactService) {
    this.contactMap.firstName = false;
    this.contactMap.lastName = false;
    this.contactMap.employee = false;
    this.contactMap.mainMail = false;
    this.contactMap.phone = false;
    this.contactMap.jobTitle = false;
    this.contactMap.address = false;
  }
  @Output() closeEvent = new EventEmitter();

  ngOnInit() {
    this.conflectedContact = this.data;
    this.conflectedContact.employeeName = this.data.employee.name;
    this.conflectedcontactservice.getContact(this.conflectedContact.identicalContactId).subscribe((res) => {
      this.oldContact = res;
      this.oldContact.employeeName = res.employedBy.name;
      this.done = true;
    });
  }
  cancel() {
    this.closeEvent.emit();
  }

  saveContact(oldContactId: number, conflectedContactId: number) {
    if (this.mergeContact.conflictedFirstName == this.conflectedContact.firstName) {
      this.contactMap.firstName = true;
    }
    if (this.mergeContact.conflictedLastName == this.conflectedContact.lastName) {
      this.contactMap.lastName = true;
    }
    if (this.mergeContact.conflictedEmployee == this.conflectedContact.employeeName) {
      this.contactMap.employee = true;
    }
    if (this.mergeContact.conflictedMainMail == this.conflectedContact.email) {
      this.contactMap.mainMail = true;
    }
    if (this.mergeContact.conflictedPhone == this.conflectedContact.phone) {
      this.contactMap.phone = true;
    }
    if (this.mergeContact.conflictedJobTitle == this.conflectedContact.jobTitle) {
      this.contactMap.jobTitle = true;
    }
    if (this.mergeContact.conflictedAddress == this.conflectedContact.address) {
      this.contactMap.address = true;
    }

    console.log(this.contactMap);
    this.conflectedcontactservice.mergeContact(oldContactId, conflectedContactId, this.contactMap).subscribe(() => {});
    console.log(this.mergeContact);
    console.log(this.conflectedContact);
    this.dataChangeEvent.emit();
    this.closeEvent.emit();
  }
}
