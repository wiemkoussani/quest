import { Component, Input, OnInit } from '@angular/core';
import { OverviewMainterms } from 'models-lib';
import { CompanySize } from '../../../../models/overview/company-size';
import { Multiples } from '../../../../models/overview/multiples';
import { DealInfo } from '../../../../models/overview/deal-info';
import { CashInOut } from '../../../../models/overview/cash-in-out';
import { MainInformations } from '../../../../models/overview/main-informations';
import { CompanyProfile } from '../../../../models/overview/company-profile';
import { OverviewFieldsState } from '../../../../models/overview-fields-state';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-deal-company-dashboard-fields',
  templateUrl: './deal-company-dashboard-fields.component.html',
  styleUrls: ['./deal-company-dashboard-fields.component.css'],
})
export class DealCompanyDashboardFieldsComponent implements OnInit {
  @Input() overviewMainTerms: OverviewMainterms;
  @Input() companySize: CompanySize;
  @Input() multiples: Multiples;
  @Input() dealInfo: DealInfo;
  @Input() cashInOut: CashInOut;
  @Input() mainInformations: MainInformations;
  @Input() companyProfile: CompanyProfile;
  @Input() overviewFieldsState: OverviewFieldsState;
  @Input() keys: any = {};
  @Input() data: any = {};

  fullAddress: string = '-';
  constructor(public featureToggleService: FeatureToggleService) {}

  ngOnInit(): void {}
  getOwnerName(): string {
    let names = '-';
    if (!(this.mainInformations?.dealOwners?.length > 0)) return names;

    names = this.mainInformations.dealOwners[0].name;
    for (let index = 1; index < this.mainInformations.dealOwners.length; index++) {
      names += ` , ${this.mainInformations.dealOwners[index].name}`;
    }
    return names;
  }
}
