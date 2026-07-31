import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EconomicPerformanceInfoComponent } from './economic-performance-info.component';

describe('EconomicPerformanceInfoComponent', () => {
  let component: EconomicPerformanceInfoComponent;
  let fixture: ComponentFixture<EconomicPerformanceInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EconomicPerformanceInfoComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EconomicPerformanceInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
