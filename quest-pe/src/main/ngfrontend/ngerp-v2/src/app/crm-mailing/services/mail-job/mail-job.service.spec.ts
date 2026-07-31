import { TestBed } from '@angular/core/testing';

import { MailJobService } from './mail-job.service';

describe('MailJobService', () => {
  let service: MailJobService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MailJobService);
  });

  it('should be created', () => {
    expect(service).to.exist;
  });
});
