import { Component, OnInit } from '@angular/core';

import { DealStatusHistory } from '../../models/deal-status-history';
import { Window } from 'window-lib';
import { DealService } from '../../services/deal.service';

@Component({
  selector: 'app-deal-status-history',
  templateUrl: './deal-status-history.component.html',
  styleUrls: ['./deal-status-history.component.css'],
})
export class DealStatusHistoryComponent extends Window implements OnInit {
  statusHistoryList: DealStatusHistory[];
  constructor(private dealService: DealService) {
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
    this.dealService
      .getDealStatusHistory(this.data.dealId)
      .toPromise()
      .then((res) => {
        res.map((statusHistory) => {
          this.statusHistoryList.push(statusHistory);
        });
      });
  }
}
