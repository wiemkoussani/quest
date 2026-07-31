/* tslint:disable:no-unused-variable */

import { TestBed, async, inject } from '@angular/core/testing';
import { MapChartServiceService } from './mapChartService.service';

describe('Service: MapChartService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [MapChartServiceService],
    });
  });

  it('should ...', inject([MapChartServiceService], (service: MapChartServiceService) => {
    expect(service).to.exist;
  }));
});
