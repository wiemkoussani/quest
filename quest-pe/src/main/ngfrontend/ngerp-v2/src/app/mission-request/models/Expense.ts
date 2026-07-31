import { AIUserDto, Parameter } from 'models-lib';

export class Expense {
  id: number;
  label: string;
  date: Date;
  category: Parameter;
  cost: number;
  currency: any;
  bill: Document[];
  status: string;
  validator: AIUserDto;
  constructor() {
    this.bill = [];
  }
}
