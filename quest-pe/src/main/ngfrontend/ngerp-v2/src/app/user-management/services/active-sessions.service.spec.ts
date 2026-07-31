import { TestBed } from '@angular/core/testing';

import { ActiveSessionsService } from './active-sessions.service';

describe('ActiveSessionsService', () => {
  let service: ActiveSessionsService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ActiveSessionsService);
  });

  it('should be created', () => {
    expect(service).to.exist;
  });
});
