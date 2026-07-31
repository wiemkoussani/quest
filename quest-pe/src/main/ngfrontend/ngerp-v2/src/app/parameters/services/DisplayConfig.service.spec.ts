/* tslint:disable:no-unused-variable */

import { TestBed, async, inject } from '@angular/core/testing';
import { DisplayConfigService } from './DisplayConfig.service';

describe('Service: DisplayConfig', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [DisplayConfigService],
    });
  });

  it('should ...', inject([DisplayConfigService], (service: DisplayConfigService) => {
    expect(service).to.exist;
  }));
});
