import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { Budget, CurrencyConversionRates } from 'src/app/mission-request/models/Budget';
import { Expense } from 'src/app/mission-request/models/Expense';
import * as Highcharts from 'highcharts';
@Component({
  selector: 'app-expenses-budgets-barchart',
  templateUrl: './expenses-budgets-barchart.component.html',
  styleUrls: ['./expenses-budgets-barchart.component.css'],
})
export class ExpensesBudgetsBarchartComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  Highcharts: typeof Highcharts = Highcharts;
  chartConstructor = 'chart';
  chartBarOptions: Highcharts.Options = {};
  updateFromInput = false;
  mission: any;
  expenses: Expense[] = [];
  budgets: Budget[] = [];
  budgetData: any;
  expensesData: any;
  chartData: any;
  constructor() {}

  ngOnInit() {
    this.expenses = this.data.expensesDto.filter((expense) => expense.status == 'ACCEPTED');

    this.budgets = this.data.budget;
    this.chartData = this.formatCategoryTotalCosts(this.expenses);
    this.budgetData = this.formatBudgetCategoryTotalCosts();
    this.expensesData = this.convertArrayToObject(this.chartData);
    this.prepareDataForBarChart();
  }

  // PIE CHART: Expenses By Category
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
  convertArrayToObject(array: { name: string; value: number }[]): {
    [key: string]: number;
  } {
    const result: { [key: string]: number } = {};

    for (const item of array) {
      result[item.name] = item.value;
    }

    return result;
  }
  setChartInstance(chart: Highcharts.Chart): void {
    // Optional: Access to the chart instance
  }
  // Budget and expenses per category TABLE
  formatBudgetCategoryTotalCosts(): { name: string; value: number }[] {
    const categoryMap: Map<string, number> = new Map();

    for (const budget of this.budgets) {
      const categoryName = budget.category.value;
      const currency = budget.currency.name;
      const conversionRate = CurrencyConversionRates[currency];
      const value = budget.value * conversionRate;
      if (categoryMap.has(categoryName)) {
        categoryMap.set(categoryName, categoryMap.get(categoryName)! + value);
      } else {
        categoryMap.set(categoryName, value);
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

  prepareDataForBarChart() {
    const categories = Array.from(
      new Set([...this.chartData.map((item) => item.name), ...this.budgetData.map((item) => item.name)]),
    );

    const data = categories.map((category) => {
      const expenseItem = this.chartData.find((item) => item.name === category);
      const budgetItem = this.budgetData.find((item) => item.name === category);
      return {
        name: category,
        expense: expenseItem ? expenseItem.value : 0,
        budget: budgetItem ? budgetItem.value : 0,
      };
    });

    this.chartBarOptions = {
      chart: {
        type: 'bar',
      },
      title: {
        text: 'Expense vs. Budget',
      },
      yAxis: {
        title: {
          text: 'Value',
        },
      },
      xAxis: {
        categories,
      },

      plotOptions: {
        column: {
          grouping: false, // Disable default grouping
          borderWidth: 0,
        },
      },
      series: [
        {
          name: 'Budget',
          data: data.map((item) => item.budget),
          type: 'bar', // Set the type here
        },
        {
          name: 'Expense',
          data: data.map((item) => item.expense),
          type: 'bar', // Set the type here
        },
      ],
    };
  }
}
