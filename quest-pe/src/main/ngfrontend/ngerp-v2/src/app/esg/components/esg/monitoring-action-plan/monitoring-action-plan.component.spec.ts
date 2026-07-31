import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MonitoringActionPlanComponent } from './monitoring-action-plan.component';

describe('MonitoringActionPlanComponent', () => {
  let component: MonitoringActionPlanComponent;
  let fixture: ComponentFixture<MonitoringActionPlanComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MonitoringActionPlanComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MonitoringActionPlanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
