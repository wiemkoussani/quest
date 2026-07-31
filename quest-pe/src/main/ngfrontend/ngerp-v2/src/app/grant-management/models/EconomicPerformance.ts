import { Parameter } from 'models-lib';
import { FtiGrant } from './FtiGrant';

export class EconomicPerformance extends FtiGrant {
  investmentAmount: number;
  benefitPercentage: number;
  premiumToBeVerified: number;
  type: Parameter;
  category: Parameter;
  subCategory: string;
}
