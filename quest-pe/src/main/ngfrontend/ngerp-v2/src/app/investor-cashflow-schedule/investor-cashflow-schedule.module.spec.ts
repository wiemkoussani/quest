import { InvestorCashflowScheduleModule } from './investor-cashflow-schedule.module';

describe('InvestorCashflowScheduleModule', () => {
  let investorCashflowScheduleModule: InvestorCashflowScheduleModule;

  beforeEach(() => {
    investorCashflowScheduleModule = new InvestorCashflowScheduleModule();
  });

  it('should create an instance', () => {
    expect(investorCashflowScheduleModule).to.exist;
  });
});
