import { Component, OnInit } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-whitelist-management',
  templateUrl: './whitelist-management.component.html',
  styleUrls: ['./whitelist-management.component.css'],
})
export class WhitelistManagementComponent extends Window implements OnInit {
  submitted: boolean = false;
  excludedUsers: any[] = [];

  constructor(public searchService: SearchService) {
    super();
  }

  ngOnInit() {
    this.excludedUsers = [...this.data.users];
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    this.dataChangeEvent.emit(this.excludedUsers);
    this.closeEvent.emit();
  }
}
