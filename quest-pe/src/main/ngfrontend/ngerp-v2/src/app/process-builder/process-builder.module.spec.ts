import { ProcessBuilderModule } from './process-builder.module';

describe('ProcessBuilderModule', () => {
  let processBuilderModule: ProcessBuilderModule;

  beforeEach(() => {
    processBuilderModule = new ProcessBuilderModule();
  });

  it('should create an instance', () => {
    expect(processBuilderModule).to.exist;
  });
});
