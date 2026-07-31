import { ConfigHistoryModule } from './config-history.module';

describe('ConfigHistoryModule', () => {
  let configHistoryModule: ConfigHistoryModule;

  beforeEach(() => {
    configHistoryModule = new ConfigHistoryModule();
  });

  it('should create an instance', () => {
    expect(configHistoryModule).to.exist;
  });
});
