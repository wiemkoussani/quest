import { TestBed, inject } from '@angular/core/testing';

import { ProcessBuilderService } from './process-builder.service';

describe('ProcessBuilderService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ProcessBuilderService],
    });
  });

  it('should be created', inject([ProcessBuilderService], (service: ProcessBuilderService) => {
    expect(service).to.exist;
  }));
});
