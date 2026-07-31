import { Component, OnInit, ViewChild } from '@angular/core';
import { CommitteeTopicGrid } from '../../models/committee-topic-grid';
import { CommitteeService } from '../../services/committee.service';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { noop } from 'jquery';
import { CashflowFilter } from 'src/app/investment-cashflows/models/cashflow-filter';
import { FollowUpFilter } from '../../models/followup-filter';
import { filter, switchMap, tap } from 'rxjs/operators';
import { fromEvent, Subscription } from 'rxjs';
import { FilterContact } from 'src/app/crm-contact/models/filterContact';
import { PageQuery } from 'models-lib';
import { TableDirective } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { TableConfig } from '../../committee-config';

@Component({
  selector: 'app-committee-follow-up-topic',
  templateUrl: './committee-follow-up-topic.component.html',
  styleUrls: ['./committee-follow-up-topic.component.css'],
})
export class CommitteeFollowUpTopicComponent implements OnInit {
  @ViewChild('filterButton', { static: true }) filterButton;
  tableDirective: TableDirective;

  committees: CommitteeTopicGrid[] = [];
  committeeTypes: any[] = [];

  displayFilter: boolean;
  filterClicks: Subscription;
  filterForm: FormGroup = this.fb.group({ committeeType: [[]], startDate: [], endDate: [] });

  tableUtil = new TableUtil(
    this.committeService.loadCommitteeTopics,
    TableConfig.getCommitteeTopicsTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );

  constructor(
    private committeeService: CommitteeService,
    private committeService: CommitteeService,
    private fb: UntypedFormBuilder,
  ) {}

  ngOnInit() {
    this.committeService.getCommitteMemberTypesParameters().subscribe((res) => {
      this.committeeTypes = res;
    });

    this.filterClicks = fromEvent(this.filterButton.nativeElement, 'click')
      .pipe(
        tap(() => {
          let filter = this.filterForm.value;
          let followUpFilter: FollowUpFilter = filter;
          this.committeService.filter.next(followUpFilter);
        }),
        switchMap(() => this.tableDirective.getPage(this.tableDirective.initialPage)),
        tap((res) => {
          this.tableDirective.table.first = 0;
          this.tableDirective.currentPage = new PageQuery(1, 20, 0);
        }),
      )
      .subscribe();
  }

  resetFilter() {
    this.filterForm.patchValue({
      committeeType: [],
      startDate: null,
      endDate: null,
    });
  }
}
