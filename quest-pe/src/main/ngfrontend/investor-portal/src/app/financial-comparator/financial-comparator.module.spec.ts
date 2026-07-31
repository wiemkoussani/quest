import { FinancialComparatorModule } from './financial-comparator.module';

describe('FinancialComparatorModule', () => {
  let financialComparatorModule: FinancialComparatorModule;

  beforeEach(() => {
    financialComparatorModule = new FinancialComparatorModule();
  });

  it('should create an instance', () => {
    expect(financialComparatorModule).to.exist;
  });
});
