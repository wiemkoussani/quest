import { Investor } from './Investor';

export class BankAccount {
  ibanNumber: number;
  accountNumber: number;
  adress: string = '';
  beneficiaryBank: string;
  beneficiaryName: string;
  codeSWIFT: string;
  documents: any[] = [];
  fundRaising: any;
  investor: Investor;
  id: number;
  investorId: number;
  investorVehicle: any;
  correspondentBank: string;
  correspondentBankAddress: string = '';
  correspondentBankCodeSWIFT: string;

  constructor() {}
}
