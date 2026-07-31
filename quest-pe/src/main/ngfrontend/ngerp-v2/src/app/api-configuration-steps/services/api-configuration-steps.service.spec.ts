import { TestBed } from '@angular/core/testing';

import { ApiConfigurationStepsService } from './api-configuration-steps.service';

describe('ApiConfigurationStepsService', () => {
  let service: ApiConfigurationStepsService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ApiConfigurationStepsService);
  });

  it('should be created', () => {
    expect(service).to.exist;
  });
});
