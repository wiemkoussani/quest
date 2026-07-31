import { Component, OnInit } from '@angular/core';
import { Profile } from '../../models/Profile';
import { Window } from '../../../shared/components/window/component/window';
import { ProfileService } from '../../services/profile.service';

@Component({
  selector: 'app-fundprofile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css'],
})
export class FundProfileComponent extends Window implements OnInit {
  items: any[];
  profile: Profile = new Profile();

  constructor(private profileService: ProfileService) {
    super();
  }

  ngOnInit() {
    this.items = [];
    this.getFund();
  }

  getFund() {
    this.profileService.getFund(this.data.fundId).subscribe((res) => {
      this.profile = this.profile.convertFundDTO(res);
      this.items = [
        { label: 'First closing', value: this.profile.FirstClosingDate },
        { label: 'Last closing', value: this.profile.LastClosingDate },
        {
          label: 'End of Comm. Period',
          value: this.profile.EndOfCommitmentPeriod,
        },
        {
          label: 'End of follow-ons Period',
          value: this.profile.EndOfFollowOnPeriod,
        },
        { label: "Fund's term", value: this.profile.FundsTerm },
      ];
    });
  }
}
