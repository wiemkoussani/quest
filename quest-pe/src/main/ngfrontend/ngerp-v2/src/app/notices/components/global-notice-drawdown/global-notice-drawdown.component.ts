import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver } from '@angular/core';
import { Window } from 'window-lib';
import { NoticesService } from '../../services/notices.service';
import { NoticeFilter } from '../../models/notice-filter';
import { NoticeDetailsComponent } from '../notice-details/notice-details.component';
import { Drawdown } from '../../models/drawdown';
@Component({
  selector: 'app-global-notice-drawdown',
  templateUrl: './global-notice-drawdown.component.html',
  styleUrls: ['./global-notice-drawdown.component.css'],
})
export class GlobalNoticeDrawdownComponent extends Window implements OnInit {
  @ViewChild('NoticesTable', { read: ViewContainerRef }) noticesContainerRef: ViewContainerRef;
  noticesComponent: NoticeDetailsComponent;
  filter: NoticeFilter = new NoticeFilter();
  displaySearch: boolean = false;

  constructor(private noticesService: NoticesService, private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit() {
    this.filter.funds.push(this.data.fund);
    this.getAllNotices();
  }

  getAllNotices() {
    this.noticesService.getAllNoticesDrawdown(this.filter).subscribe((res) => {
      this.injectNoticesTable(res['results']);
    });
  }

  injectNoticesTable(drawdowns: Drawdown[]) {
    this.noticesContainerRef.clear();
    const noticeDetailsFactory = this.componentFactoryResolver.resolveComponentFactory(NoticeDetailsComponent);
    const noticeDetailsComponentRef = this.noticesContainerRef.createComponent(noticeDetailsFactory);
    this.noticesComponent = noticeDetailsComponentRef.instance;
    this.noticesComponent.fund = this.data.fund;
    this.noticesComponent.data = { isGlobalByFund: true };
    this.noticesComponent.drawdowns = [];
    // console.log(drawdowns)
    drawdowns.forEach((drawdown) => {
      Object.keys(drawdown.statsByInvestor).map((key) => drawdown.stats.push(drawdown.statsByInvestor[key]));
    });
    console.log('drwdwns treated');
    this.noticesComponent.drawdowns = drawdowns;
    /* notices.map(notice=>{
      notice.drawdownList.forEach(entry=>{
        entry.date = notice.dueDate;
      });
      this.noticesComponent.drawdowns = [...this.noticesComponent.drawdowns,...notice.drawdownList];
    }); */
  }

  resetFilter() {
    this.filter = new NoticeFilter();
    this.filter.funds.push(this.data.fund);
  }

  filterTable() {
    this.getAllNotices();
  }

  exportTable() {
    this.noticesService.exportNoticeDetails(this.filter);
  }
}
