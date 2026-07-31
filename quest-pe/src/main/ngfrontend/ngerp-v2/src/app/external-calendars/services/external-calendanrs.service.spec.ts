import { TestBed } from '@angular/core/testing';

import { ExternalCalendanrsService } from './external-calendanrs.service';

describe('ExternalCalendanrsService', () => {
  let service: ExternalCalendanrsService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ExternalCalendanrsService);
  });

  it('should be created', () => {
    expect(service).to.exist;
  });
});
