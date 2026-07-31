import { TeamManagement } from 'models-lib';

export class FundGrid {
  fundStatus: any;
  fundPerformance: any;
  grossIrr: number;
  grossMoic: number;
  investedCapital: number;
  id: number;
  name: string;
  netIrr: string;
  realizedValue: number;
  totalValue: number;
  totalCommitment: number;
  unrealizedValue: number;
  currency: string;
  team: TeamManagement;
  constructor() {}
}
