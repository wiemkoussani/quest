import { ExitModule } from './exit.module';

describe('ExitModule', () => {
  let exitModule: ExitModule;

  beforeEach(() => {
    exitModule = new ExitModule();
  });

  it('should create an instance', () => {
    expect(exitModule).to.exist;
  });
});
