import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TreeNode } from 'primeng/api';
import { InvestmentPlan, translationInvestmentPlan } from '../../models/InvestmentPlan';

@Component({
  selector: 'app-grant-investment-plan',
  templateUrl: './grant-investment-plan.component.html',
  styleUrls: ['./grant-investment-plan.component.css'],
})
export class GrantInvestmentPlanComponent implements OnInit {
  @Input() investmentPlan: InvestmentPlan;

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  investmentPlanColumns: { field: string; header: string; width: string }[];
  investmentPlanTree: TreeNode[] = [];

  constructor() {}

  ngOnInit(): void {
    this.initializeInvestmentPlanColumns();
    this.investmentPlanTree = this.convertToTreeStructure(this.investmentPlan);
  }
  initializeInvestmentPlanColumns() {
    this.investmentPlanColumns = [
      {
        field: 'Investments',
        header: 'Investments',
        width: '160px',
      },
      {
        field: "Apprové(décision d'attribution)",
        header: "Apprové(décision d'attribution)",
        width: '170px',
      },
      {
        field: 'Apprové(réalisé)',
        header: 'Apprové(réalisé)',
        width: '80px',
      },
    ];
  }
  calculateTotal(property: string): number {
    let total = 0;
    for (const key in this.investmentPlan) {
      if (this.investmentPlan.hasOwnProperty(key) && this.investmentPlan[key][property])
        total += this.investmentPlan[key][property];
    }
    return total;
  }

  convertToTreeStructure(obj) {
    const tree = [];
    for (const key in obj) {
      if (obj.hasOwnProperty(key)) {
        if (key != 'id') {
          const item = {
            label: this.getLabelForKey(key, 'label_fr'),
            awardDecision: obj[key].awardDecision,
            completed: obj[key].completed,
          };
          tree.push(item);
        }
      }
    }
    return tree;
  }

  getLabelForKey(key: string, language: string): string {
    const translationEntry = translationInvestmentPlan.find((entry) => entry.key === key);

    if (translationEntry && translationEntry.labels[language]) return translationEntry.labels[language];

    return key;
  }
}
