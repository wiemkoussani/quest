import { Component, OnInit } from '@angular/core';
import { AffinityUser } from '../../model/affinity-user';
import { AffinityService } from '../../service/affinity.service';
import { WindowService, WindowConfigService } from 'window-lib';
import { AddTrackedListComponent } from '../add-tracked-list/add-tracked-list.component';
import { ADD_OTHER_TEAM } from 'src/app/user-management/user-management.config';
import { AddAffinityUserComponent } from '../add-affinity-user/add-affinity-user.component';

@Component({
  selector: 'app-affinity-user-list',
  templateUrl: './affinity-user-list.component.html',
  styleUrls: ['./affinity-user-list.component.css'],
})
export class AffinityUserListComponent implements OnInit {
  userList: AffinityUser[] = [];
  cols = [
    { field: 'user.firstName', header: 'FirstName' },
    { field: 'user.lastName', header: 'LastName' },
    { field: 'user.email', header: 'Email' },
  ];

  constructor(
    public affinityService: AffinityService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit() {
    this.getAffinityUserList();
  }

  getAffinityUserList() {
    this.affinityService.getAffinityUserLists().subscribe((res) => {
      console.log(res);
      this.userList = [...res];
    });
  }

  addUser() {
    this.windowService
      .openWindowDeprecated(
        AddAffinityUserComponent,
        null,
        this.windowConfigService.createConfig(ADD_OTHER_TEAM, 'Add'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          console.log(res);
          res.map((us) => {
            this.userList.push(us);
          });
        });
      });
  }

  delete(user: any) {
    this.affinityService.deleteAffinityUser(user.id).subscribe((res) => {
      this.getAffinityUserList();
    });
  }
}
