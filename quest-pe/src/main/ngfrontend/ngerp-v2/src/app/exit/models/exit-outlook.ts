import { ExpectedExitOutlook } from './expected-exit-outlook';
import { SubmittedForm } from 'models-lib';

export class ExitOutlook {
  id: number;
  active: boolean;
  company: any[];
  startProcessDate: Date;
  done: Text;
  expectedExitOne: any;
  expectedExitQuarter: string;
  expectedExitTwo: any;
  nextStep: any[];
  potential: string;
  year: number;
  expectedExitsOne: any[];
  expectedExitsTwo: any[];
  expectedExitThree: string;
  expectedExitOutlookList: ExpectedExitOutlook[] = [];
  submittedCustomFields: SubmittedForm;

  constructor() {}
}
