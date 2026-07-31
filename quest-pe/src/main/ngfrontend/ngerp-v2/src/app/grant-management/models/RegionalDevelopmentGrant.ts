import { Parameter } from 'models-lib';
import { FtiGrant } from './FtiGrant';
import { InfrastructureExpenses } from './InfrastructureExpenses';

export class RegionalDevelopmentGrant extends FtiGrant {
  infrastructureExpenses: InfrastructureExpenses;
  type: Parameter;
  investmentAmount: number;
  benefitPercentage: number;
  premiumToBeVerified: number;
  hasInfrastructureRight: boolean;
}
