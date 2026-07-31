import { Component, OnInit } from '@angular/core';
import { CompanyStatusHistory } from '../../models/company-status-history';
import { CompanyService } from '../../services/company.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-task-status-details',
  templateUrl: './company-status-history.component.html',
  styleUrls: ['./company-status-history.component.css'],
})
export class CompanyStatusHistoryComponent extends Window implements OnInit {
  statusHistoryList: CompanyStatusHistory[];
  constructor(private companyService: CompanyService) {
    super();
  }

  ngOnInit() {
    this.loadStatusHistory();
  }
  loadStatusHistory() {
    this.statusHistoryList = [];
    this.getAllStatus();
  }

  async getAllStatus() {
    this.companyService
      .getCompanyStatusHistory(this.data.companyId)
      .toPromise()
      .then((res) => {
        res.map((statusHistory) => {
          this.statusHistoryList.push(statusHistory);
        });
      });
  }
}
