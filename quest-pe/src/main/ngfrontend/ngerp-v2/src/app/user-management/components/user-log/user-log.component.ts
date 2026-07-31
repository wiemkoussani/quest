import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { UsersService } from '../../services/users.services';
import { UserLog } from '../../models/user-log';
import { MailHistory } from '../../models/MailHistory';

@Component({
  selector: 'app-user-log',
  templateUrl: './user-log.component.html',
  styleUrls: ['./user-log.component.css'],
})
export class UserLogComponent extends Window implements OnInit {
  totalRecords: number = 0;
  recordsPerPage: number = 10;
  logs: UserLog[];
  userHistory: MailHistory;
  constructor(private userService: UsersService) {
    super();
  }

  ngOnInit() {
    this.userHistory = this.data;
    console.log('hello bb');
    console.log(this.userHistory);
    console.log(this.data);
    console.log('hello bb');

    this.userService.getUserLogList(this.data.user.id, 1, this.recordsPerPage).subscribe((res) => {
      this.totalRecords = res['count'];
      this.logs = [...res.results];
    });
  }

  onPageChange(event) {
    if (event.first == 0) {
    } else {
      this.userService
        .getUserLogList(this.data.user.id, event.first / this.recordsPerPage + 1, this.recordsPerPage)
        .subscribe((res) => {
          this.setPage(res['results'], event.first / this.recordsPerPage + 1);
        });
    }
  }
  setPage(data, page) {
    let index: number = (page - 1) * this.recordsPerPage;
    if (this.logs[index] == undefined) {
      data.map((log) => {
        this.logs[index] = log;
        index++;
      });
    }
  }
}
