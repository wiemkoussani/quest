import { Parameter } from 'models-lib';
import { FtiGrant } from './FtiGrant';

export class PrioritySectors extends FtiGrant {
  investmentAmount: number;
  benefitPercentage: number;
  premiumToBeVerified: number;
  category: Parameter;
  subCategory: string;
}
