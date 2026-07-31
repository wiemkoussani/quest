import { TestBed, inject } from '@angular/core/testing';

import { ConfigHistoryService } from './config-history.service';

describe('ConfigHistoryService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ConfigHistoryService],
    });
  });

  it('should be created', inject([ConfigHistoryService], (service: ConfigHistoryService) => {
    expect(service).to.exist;
  }));
});
