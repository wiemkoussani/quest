import { AffinityPluginModule } from './affinity-plugin.module';

describe('AffinityPluginModule', () => {
  let affinityPluginModule: AffinityPluginModule;

  beforeEach(() => {
    affinityPluginModule = new AffinityPluginModule();
  });

  it('should create an instance', () => {
    expect(affinityPluginModule).to.exist;
  });
});
