import { isNil } from 'lodash';

export class CapitalCallDistChartData {
  years: string[];
  capitalCallAmount: number[];
  residualAmount: number[];
  distributedAmount: number[];
  sum: number[];
  netCashflow: number[];
  minX: number;
  maxX: number;
  title: string;

  constructor(title?: string) {
    this.years = [];
    this.capitalCallAmount = [];
    this.residualAmount = [];
    this.distributedAmount = [];
    this.sum = [];
    this.netCashflow = [];
    this.minX = 0;
    this.maxX = 2;
    this.title = !isNil(title) ? title : '';
  }
}
