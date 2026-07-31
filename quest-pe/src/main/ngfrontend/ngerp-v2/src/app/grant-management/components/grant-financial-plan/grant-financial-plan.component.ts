import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TreeNode } from 'primeng/api';
import { FinancialPlan, translationFinancialPlan } from '../../models/FinancialPlan';

@Component({
  selector: 'app-grant-financial-plan',
  templateUrl: './grant-financial-plan.component.html',
  styleUrls: ['./grant-financial-plan.component.css'],
})
export class GrantFinancialPlanComponent implements OnInit {
  @Input() financialPlan: FinancialPlan;

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  financialPlanColumns: { field: string; header: string; width: string }[];
  financialPlanTree: TreeNode[] = [];
  constructor() {}

  ngOnInit(): void {
    this.initializeFinancialPlanColumns();
    this.setFinancialPlanTree();
  }

  setFinancialPlanTree() {
    this.financialPlanTree = this.convertToTreeStructure(this.financialPlan);
  }
  initializeFinancialPlanColumns() {
    this.financialPlanColumns = [
      {
        field: 'Financials',
        header: 'Financials',
        width: '140px',
      },
      {
        field: 'Montant',
        header: 'Montant',
        width: '150px',
      },
      {
        field: 'Pourcentage',
        header: 'Pourcentage',
        width: '150px',
      },
    ];
  }
  calculateTotal(property: string): number {
    let total = 0;
    for (const key in this.financialPlan) {
      if (this.financialPlan.hasOwnProperty(key) && this.financialPlan[key][property]) {
        total += this.financialPlan[key][property];
      }
    }
    return property === 'percentage' ? Number((total * 100).toFixed(2)) : total;
  }
  convertToTreeStructure(obj) {
    const tree = [];
    for (const key in obj) {
      if (obj.hasOwnProperty(key)) {
        if (key != 'id') {
          const item = {
            label: this.getLabelForKey(key, 'label_fr'),
            amount: obj[key].amount,
            percentage: obj[key].percentage * 100,
          };
          tree.push(item);
        }
      }
    }
    return tree;
  }
  getLabelForKey(key: string, language: string): string {
    const translationEntry = translationFinancialPlan.find((entry) => entry.key === key);

    if (translationEntry && translationEntry.labels[language]) {
      return translationEntry.labels[language];
    }
    return key;
  }
}
