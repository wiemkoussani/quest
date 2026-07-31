import { Component, Input, OnInit, Output, EventEmitter } from '@angular/core';
import * as Highcharts from 'highcharts';
import { MenuItem } from 'primeng/api';
import { CurrencyConversionRates } from 'src/app/mission-request/models/Budget';
import { Expense } from 'src/app/mission-request/models/Expense';
@Component({
  selector: 'app-expenses-repartition-chart',
  templateUrl: './expenses-repartition-chart.component.html',
  styleUrls: ['./expenses-repartition-chart.component.css'],
})
export class ExpensesRepartitionChartComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  Highcharts: typeof Highcharts = Highcharts;
  chartConstructor = 'chart';
  chartOptions: Highcharts.Options = {};
  updateFromInput = false;
  expenses: Expense[] = [];
  expensesData: any;
  chartData: any;
  budgetCategories: any;
  categories: any;
  constructor() {}
  ngOnInit() {
    this.expenses = this.data.expensesDto.filter((expense) => expense.status == 'ACCEPTED');
    this.chartData = this.formatCategoryTotalCosts(this.expenses);
    this.expensesData = this.convertArrayToObject(this.chartData);
    this.initializeChart();
  }

  formatCategoryTotalCosts(expenses: Expense[]): { name: string; value: number }[] {
    const categoryMap: Map<string, number> = new Map();

    for (const expense of expenses) {
      const categoryName = expense.category.value;
      const currency = expense.currency.name;
      const conversionRate = CurrencyConversionRates[currency];
      const cost = expense.cost * conversionRate;
      if (categoryMap.has(categoryName)) {
        categoryMap.set(categoryName, categoryMap.get(categoryName)! + cost);
      } else {
        categoryMap.set(categoryName, cost);
      }
    }

    const formattedCategoryTotalCosts: { name: string; value: number }[] = Array.from(categoryMap.entries()).map(
      ([name, value]) => ({
        name,
        value,
      }),
    );

    return formattedCategoryTotalCosts;
  }
  initializeChart() {
    this.chartOptions = {
      chart: {
        type: 'pie',
      },
      title: {
        text: 'Expense Repartition by Category',
      },
      series: [
        {
          type: 'pie', // Specify the type as 'pie' here
          name: 'Categories',
          data: Object.keys(this.expensesData).map((category) => ({
            name: category,
            y: this.expensesData[category],
          })),
        },
      ],
    };
  }
  convertArrayToObject(array: { name: string; value: number }[]): {
    [key: string]: number;
  } {
    const result: { [key: string]: number } = {};

    for (const item of array) {
      result[item.name] = item.value;
    }

    return result;
  }
  setChartInstance(chart: Highcharts.Chart): void {}
}
