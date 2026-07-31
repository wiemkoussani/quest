import { Component, OnInit } from '@angular/core';
import { AffinityService } from '../../service/affinity.service';
import { TrackedList } from '../../model/tracked_list';
import { AddTrackedListComponent } from '../add-tracked-list/add-tracked-list.component';
import { WindowService, WindowConfigService } from 'window-lib';
import { ADD_OTHER_TEAM } from 'src/app/user-management/user-management.config';
import { FailedTask } from '../../model/failed-tasks';

@Component({
  selector: 'app-tracked-lists',
  templateUrl: './tracked-lists.component.html',
  styleUrls: ['./tracked-lists.component.css'],
})
export class TrackedListsComponent implements OnInit {
  trackedLists: TrackedList[] = [];
  cols = [
    { field: 'affinityId', header: 'List id' },
    { field: 'name', header: 'Name' },
    { field: 'fundName', header: 'Fund Name' },
  ];

  constructor(
    public affinityService: AffinityService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit() {
    this.affinityService.getTrackedLists().subscribe((res) => {
      this.trackedLists = res;
    });
  }

  add() {
    this.windowService
      .openWindowDeprecated(AddTrackedListComponent, null, this.windowConfigService.createConfig(ADD_OTHER_TEAM, 'Add'))
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          console.log(res);
          this.trackedLists.push(res);
        });
      });
  }
  edit(list: TrackedList, index: number) {
    this.windowService
      .openWindowDeprecated(
        AddTrackedListComponent,
        list,
        this.windowConfigService.createConfig(ADD_OTHER_TEAM, 'Edit'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.trackedLists[index] = res;
        });
      });
  }
}
