import { Component, OnInit, Input, Output, EventEmitter, ViewChild } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { TrackedList } from '../../model/tracked_list';
import { AffinityService } from '../../service/affinity.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { FormGroup } from '@angular/forms';

@Component({
  selector: 'app-add-tracked-list',
  templateUrl: './add-tracked-list.component.html',
  styleUrls: ['./add-tracked-list.component.css'],
})
export class AddTrackedListComponent implements OnInit {
  @Input() data: TrackedList;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @ViewChild('TrackedListForm', { static: true }) trackedListForm: FormGroup;

  submitted: boolean;
  trackedList: TrackedList;
  fundName: any;
  constructor(
    public searchService: SearchService,
    private affinityService: AffinityService,
    private globalMessageService: GlobalMessageService,
  ) {
    this.trackedList = new TrackedList();
  }

  ngOnInit() {
    console.log(this.data);
    if (!isNil(this.data)) {
      this.affinityService.getFund(this.data.fundId).subscribe((res) => {
        console.log('fetched fund==>', res);
        this.fundName = res;
        this.trackedList = this.data;
        console.log(this.fundName);
      });
    }
  }

  save(inValid: boolean) {
    this.submitted = true;
    console.log(this.trackedList);
    if (inValid || !this.trackedListForm.valid) {
      return;
    }
    this.trackedList.fundName = this.fundName.name;
    this.trackedList.fundId = this.fundName.id;
    console.log('save');
    this.affinityService.saveTrackedList(this.trackedList).subscribe((res) => {
      console.log(res);
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
}
