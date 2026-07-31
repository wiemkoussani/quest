export class OverviewIcApprovalDto {
  icApproval: boolean;
  icApprovalDate: number;
  quasiEqLcy: number;
  quasiEqFcy: number;
  eqLcy: number;
  eqFcy: number;
  coInvEqLcy: number;
  coInvQuasiEqLcy: number;
  coInvEqFcy: number;
  coInvQuasiEqFcy: number;
  icApprovals: any[] = [];
  fund: any;

  constructor() {}
}
