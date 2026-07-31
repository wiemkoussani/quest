import { ScenarioPeriod } from './scenario-period';

export interface SubmissionAtPeriod {
  submission: string;
  period: ScenarioPeriod;
  consultationDate: Date;
}
