import { Parameter } from 'models-lib';

export class SubIcApproval {
  id: number;
  subInstrumentType: Parameter;
  lcyValue: number = 0;
  fcyValue: number = 0;
  icApprovalInstrumentType: any = { id: null };

  constructor() {}
}
