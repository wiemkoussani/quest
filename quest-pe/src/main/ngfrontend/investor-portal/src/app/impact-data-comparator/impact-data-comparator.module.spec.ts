import { ImpactDataComparatorModule } from './impact-data-comparator.module';

describe('ImpactDataComparatorModule', () => {
  let impactDataComparatorModule: ImpactDataComparatorModule;

  beforeEach(() => {
    impactDataComparatorModule = new ImpactDataComparatorModule();
  });

  it('should create an instance', () => {
    expect(impactDataComparatorModule).to.exist;
  });
});
