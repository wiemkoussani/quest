import { FundShareholderModule } from './fund-shareholder.module';

describe('FundShareholderModule', () => {
  let fundShareholderModule: FundShareholderModule;

  beforeEach(() => {
    fundShareholderModule = new FundShareholderModule();
  });

  it('should create an instance', () => {
    expect(fundShareholderModule).to.exist;
  });
});
