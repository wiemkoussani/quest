import { AIUserDto, Parameter } from 'models-lib';
import { DealSignatureAndApproval } from './deal-signature-approval';

export class Signature {
  id: number;

  permanentMember: AIUserDto;

  exCommiteeTitle: Parameter;

  voting: boolean;

  privateEquityTitle: String;

  comments: string;

  signature: boolean;

  committeeType: Parameter;

  approved: boolean;

  dealSignatureAndApprovals: DealSignatureAndApproval[] = [];

  constructor() {}
}
