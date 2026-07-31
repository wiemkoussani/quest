import { Component, OnInit, ViewChild } from '@angular/core';
import { ConflectedContact } from '../../models/conflected-contact';
import { ConflectedContactService } from '../../services/conflected-contact.service';
import { Table } from 'primeng/table';
import { SelectItem } from 'primeng/api';
import { ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { MergeContactComponent } from '../merge-contact/merge-contact.component';
import { MERGE_CONTACT_CONFIG } from '../../merge-config';

@Component({
  selector: 'app-conflicted-contact',
  templateUrl: './conflicted-contact.component.html',
  styleUrls: ['./conflicted-contact.component.css'],
})
export class ConflictedContactComponent implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;

  conflectedcontactList: ConflectedContact[];
  cols: any[];
  totalRecords: number;
  itemPerPage: number = 10;
  data: any;
  strategies: SelectItem[];
  strategiesSameMail: SelectItem[];
  constructor(
    private conflectedcontactservice: ConflectedContactService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.cols = [
      { field: 'FirstName', header: 'FirstName' },
      { field: 'LastName', header: 'LastName' },
      { field: 'EmployedBy', header: 'EmployedBy' },
      { field: 'Type', header: 'Type' },
      { field: 'JobTitle', header: 'JobTitle' },
      { field: 'Email', header: 'Email' },
      { field: 'Phone', header: 'Phone' },
    ];
    this.strategies = [];
    this.conflectedcontactList = [];
    this.strategiesSameMail = [];
  }

  ngOnInit() {
    this.getConflectedcontact();
    this.strategies = [
      { label: 'Discard First', value: 'Discard' },
      { label: 'Keep first', value: 'Keep first' },
      { label: 'Merge', value: 'Merge' },
      { label: 'Keep both', value: 'Keep both' },
    ];

    this.strategiesSameMail = [
      { label: 'Discard', value: 'Discard' },
      { label: 'Keep first', value: 'Keep first' },
      { label: 'Merge', value: 'Merge' },
    ];
  }
  getConflectedcontact() {
    this.conflectedcontactList = [];
    this.conflectedcontactservice.getAllConflectedcontact(this.itemPerPage, 1).subscribe((res) => {
      this.totalRecords = res['count'];
      this.conflectedcontactList = res['results'];
    });
  }

  getPage(event) {
    this.table.value = this.conflectedcontactList;
    this.table.totalRecords = this.totalRecords;
    if (event.first == 0) {
    } else {
      this.conflectedcontactservice
        .getAllConflectedcontact(this.itemPerPage, event.first / this.itemPerPage + 1)
        .subscribe((res) => {
          this.totalRecords = res.count;
          this.setPage(res['results'], event.first / this.itemPerPage + 1);
        });
    }
  }
  setPage(data, page) {
    let index: number = (page - 1) * 10;
    if (this.conflectedcontactList[index] == undefined) {
      data.map((ConflectedContact) => {
        this.conflectedcontactList[index] = ConflectedContact;
        index++;
      });
    }
  }

  resolve(conflectedContact) {
    if (conflectedContact.strategy == 'Merge') {
      this.windowService
        .openWindowDeprecated(MergeContactComponent, conflectedContact, MERGE_CONTACT_CONFIG)
        .then((addWindow) => {
          addWindow.onDataChange.subscribe(() => {
            this.getConflectedcontact();
          });
        });
    } else {
      this.confirmationDialogService
        .displayConfirmModal('Do you really want to resolve this contact ?')
        .subscribe(() => {
          if (conflectedContact.strategy == 'Discard') {
            this.conflectedcontactservice
              .discardFirst(conflectedContact.identicalContactId, conflectedContact.id)
              .subscribe((rs) => {
                this.getConflectedcontact();
              });
          }
          if (conflectedContact.strategy == 'Keep first') {
            this.conflectedcontactservice.keepFirst(conflectedContact.id).subscribe((rs) => {
              this.getConflectedcontact();
            });
          }
          if (conflectedContact.strategy == 'Keep both') {
            this.conflectedcontactservice
              .keepboth(conflectedContact.identicalContactId, conflectedContact.id)
              .subscribe((rs) => {
                this.getConflectedcontact();
              });
          }
        });
    }
  }

  getStrategies(conflectedContact) {
    if (conflectedContact.sameMailTest) {
      return this.strategiesSameMail;
    }
    return this.strategies;
  }
}
