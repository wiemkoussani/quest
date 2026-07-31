import { ComparatorModule } from './comparator.module';

describe('ComparatorModule', () => {
  let comparatorModule: ComparatorModule;

  beforeEach(() => {
    comparatorModule = new ComparatorModule();
  });

  it('should create an instance', () => {
    expect(comparatorModule).to.exist;
  });
});
