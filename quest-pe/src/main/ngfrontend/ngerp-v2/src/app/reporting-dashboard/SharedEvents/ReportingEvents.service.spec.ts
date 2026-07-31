/* tslint:disable:no-unused-variable */

import { TestBed, async, inject } from '@angular/core/testing';
import { ReportingEventsService } from './ReportingEvents.service';

describe('Service: ReportingEvents', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ReportingEventsService],
    });
  });

  it('should ...', inject([ReportingEventsService], (service: ReportingEventsService) => {
    expect(service).to.exist;
  }));
});
