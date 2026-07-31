import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { Budget, CurrencyConversionRates } from 'src/app/mission-request/models/Budget';
import { Expense } from 'src/app/mission-request/models/Expense';
import * as Highcharts from 'highcharts';
@Component({
  selector: 'app-table-budgets-expenses',
  templateUrl: './table-budgets-expenses.component.html',
  styleUrls: ['./table-budgets-expenses.component.css'],
})
export class TableBudgetsExpensesComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  chartConstructor = 'chart';
  Highcharts: typeof Highcharts = Highcharts;
  chartOptions: Highcharts.Options = {};
  chartBarOptions: Highcharts.Options = {};
  updateFromInput = false;
  expenses: Expense[] = [];
  budgets: Budget[] = [];
  budgetData: any;
  expensesData: any;
  chartData: any;
  budgetCategories: any;
  feedback: string = '';
  categories: any;
  hideChart: boolean = false;
  dataBar: any;
  tabConfigMap: Map<number, any> = new Map<number, any>();
  constructor() {}
  ngOnInit() {
    this.expenses = this.data.expensesDto.filter((expense) => expense.status == 'ACCEPTED');

    this.budgets = this.data.budget;
    this.chartData = this.formatCategoryTotalCosts(this.expenses);
    this.budgetData = this.formatBudgetCategoryTotalCosts();
    this.categories = this.getUniqueCategories();
    this.expenses = this.data.expensesDto.filter((expense) => expense.status == 'ACCEPTED');
    this.expensesData = this.convertArrayToObject(this.chartData);
    this.prepareDataForBarChart();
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

  getUniqueCategories() {
    const categoryNames = new Set([
      ...this.chartData.map((expense) => expense.name),
      ...this.budgetData.map((budget) => budget.name),
    ]);
    return Array.from(categoryNames).map((name) => ({ name }));
  }

  getBudgetValue(category) {
    const budget = this.budgetData.find((b) => b.name === category.name);
    return budget ? budget.value : 0;
  }

  getExpenseValue(category) {
    const expense = this.chartData.find((e) => e.name === category.name);
    return expense ? expense.value : 0;
  }

  getTotalBudgetValue() {
    return this.budgets.reduce((total, budget) => total + budget.value, 0);
  }

  getTotalExpenseValue() {
    return this.expenses.reduce((total, expense) => total + expense.cost, 0);
  }

  getRestitutionExceededValue(category) {
    const budgetValue = this.getBudgetValue(category);
    const expenseValue = this.getExpenseValue(category);
    return budgetValue >= expenseValue ? '+' : '-';
  }

  getRestitutionExceededTotal() {
    const totalBudget = this.getTotalBudgetValue();
    const totalExpense = this.getTotalExpenseValue();
    return totalBudget >= totalExpense ? '+' : '-';
  }

  getDifferenceValue(category) {
    const budgetValue = this.getBudgetValue(category);
    const expenseValue = this.getExpenseValue(category);
    return budgetValue - expenseValue;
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
