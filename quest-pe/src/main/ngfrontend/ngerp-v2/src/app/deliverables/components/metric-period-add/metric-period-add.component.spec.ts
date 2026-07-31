import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MetricPeriodAddComponent } from './metric-period-add.component';

describe('MetricPeriodAddComponent', () => {
  let component: MetricPeriodAddComponent;
  let fixture: ComponentFixture<MetricPeriodAddComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MetricPeriodAddComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MetricPeriodAddComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
