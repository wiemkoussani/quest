import { Parameter } from 'models-lib';

export class IcApproval {
  id: number;
  instrumentType: Parameter;
  lcyValue: number;
  fcyValue: number;
  coIcApproval: boolean;
  subIcApprovals: any[] = [];
  icApprovalInstrumentType: any = { id: null };
  hasFcy: boolean;
  fund: any;
  constructor() {}
}
