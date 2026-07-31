import { Currency } from 'models-lib';

export class CoInvestor {
  id: number;
  amount: number;
  currency: Currency;
  declined: boolean;
  instrument: string;
  instrumentParam: any;
  invited: boolean;
  made: boolean;
  name: any;
  reasonOfRejection: Text;
  sourcedBy: string;
  constructor() {}
}
