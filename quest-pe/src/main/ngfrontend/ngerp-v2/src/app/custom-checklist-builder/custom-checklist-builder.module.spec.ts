import { CustomChecklistBuilderModule } from './custom-checklist-builder.module';

describe('CustomChecklistBuilderModule', () => {
  let customChecklistBuilderModule: CustomChecklistBuilderModule;

  beforeEach(() => {
    customChecklistBuilderModule = new CustomChecklistBuilderModule();
  });

  it('should create an instance', () => {
    expect(customChecklistBuilderModule).to.exist;
  });
});
