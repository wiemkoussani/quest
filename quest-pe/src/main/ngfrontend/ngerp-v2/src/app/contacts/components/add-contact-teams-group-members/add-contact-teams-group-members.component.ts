import { Component, OnInit } from '@angular/core';
import { SearchService } from '../../../utils/services/search.service';
import { Window } from 'window-lib';
import { CustomSearchEntityEnum } from 'utils-lib';
@Component({
  selector: 'app-add-contact-teams-group-members',
  templateUrl: './add-contact-teams-group-members.component.html',
  styleUrls: ['./add-contact-teams-group-members.component.css'],
})
export class AddContactTeamsGroupMembersComponent extends Window implements OnInit {
  teamMembersGroupMember: any;
  searchingList: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT];

  constructor(public searchService: SearchService) {
    super();
  }

  ngOnInit(): void {}

  save() {
    if (this.teamMembersGroupMember != null) {
      console.log(this.teamMembersGroupMember);
      this.dataChangeEvent.emit(this.teamMembersGroupMember);
      this.closeEvent.emit();
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
