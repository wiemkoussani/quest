import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { Window } from 'window-lib';
import { isNil } from 'lodash';
import { SearchDirective } from 'utils-lib';

@Component({
  selector: 'app-add-team-member',
  templateUrl: './add-team-member.component.html',
  styleUrls: ['./add-team-member.component.css'],
})
export class AddTeamMemberComponent extends Window implements OnInit {
  teamMember: any;
  @ViewChild('searchDirective', { static: true }) schDirective: SearchDirective;
  filtredUsers: any[] = [];
  usersList: any[];
  teamMemberUser: any;
  teamMemberUsers: any;

  constructor() {
    super();
    this.usersList = [];
  }

  ngOnInit(): void {
    console.log(this.data);
    this.usersList = this.data.usersList;
    this.teamMember = this.data.teamMember;
    this.teamMemberUsers = this.data.teamMemberUsers;
    this.getTeamMemberUser(this.teamMember, this.teamMemberUsers);
  }

  getTeamMemberUser(teamMember: any, teamMemberUsers: any[]) {
    if (teamMember.type != null && teamMember.type === 'Simple' && this.teamMemberUsers.length !== 0) {
      this.teamMemberUser = this.teamMemberUsers[0];
    }
  }

  save() {
    if (this.teamMemberUser != null) {
      this.dataChangeEvent.emit(this.teamMemberUser);
      this.closeEvent.emit();
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  searchUsersByPosition(event: any, positions: any[]) {
    let users: any[] = [];
    let result = [];
    event.query.length > 0
      ? this.usersList
          .filter((o) =>
            this.normalizeString(o['fullName'].toLowerCase()).includes(this.normalizeString(event.query.toLowerCase())),
          )
          .map((o) => users.push(o))
      : (users = [...this.usersList]);
    if (positions == null) positions = [];
    positions.length > 0
      ? positions.map((position) => {
          users
            .filter((user) => !isNil(user.position) && user.position.id == position.id)
            .map((usr) => {
              result.push(usr);
            });
          this.filtredUsers = [...result];
        })
      : (this.filtredUsers = [...users]);
  }

  normalizeString(str: string): string {
    return str
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();
  }
}
