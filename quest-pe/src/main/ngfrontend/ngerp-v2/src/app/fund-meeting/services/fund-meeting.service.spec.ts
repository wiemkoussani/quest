import { TestBed, inject } from '@angular/core/testing';

import { FundMeetingService } from './fund-meeting.service';

describe('FundMeetingService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [FundMeetingService],
    });
  });

  it('should be created', inject([FundMeetingService], (service: FundMeetingService) => {
    expect(service).to.exist;
  }));
});
