import { Component, Input, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { DealDetailsComponent } from '../deal-details.component';
import { isNil } from 'lodash';

@Component({
  selector: 'app-deal-details-header',
  templateUrl: './deal-details-header.component.html',
  styleUrls: ['./deal-details-header.component.css'],
})
export class DealDetailsHeaderComponent implements OnInit {
  @Input() component: DealDetailsComponent;

  constructor() {}

  ngOnInit(): void {}

  handleDataUpdate(updatedDeal: any): void {
    if (this.component && updatedDeal) {
      if (updatedDeal.firstInvestmentEntity) {
        this.component.dealShortcut.funds = isNil(updatedDeal?.firstInvestmentEntity?.investmentEntity)
          ? ''
          : updatedDeal.firstInvestmentEntity.investmentEntity.name;
        if (updatedDeal.coInvestmentEntities != null) {
          updatedDeal.coInvestmentEntities.forEach((investment) => {
            this.component.dealShortcut.funds += `,${investment.investmentEntity.name}`;
          });
        }
      }
    }
  }
}
