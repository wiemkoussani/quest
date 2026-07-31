import { Parameter } from 'models-lib';
import { FtiGrant } from './FtiGrant';

export class SustainableDevelopment extends FtiGrant {
  investmentAmount: number;
  benefitPercentage: number;
  premiumToBeVerified: number;
  category: Parameter;
}
