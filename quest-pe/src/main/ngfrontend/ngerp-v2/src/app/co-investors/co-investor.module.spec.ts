import { CoInvestorModule } from './co-investor.module';

describe('CoInvestorModule', () => {
  let coInvestorModule: CoInvestorModule;

  beforeEach(() => {
    coInvestorModule = new CoInvestorModule();
  });

  it('should create an instance', () => {
    expect(coInvestorModule).to.exist;
  });
});
