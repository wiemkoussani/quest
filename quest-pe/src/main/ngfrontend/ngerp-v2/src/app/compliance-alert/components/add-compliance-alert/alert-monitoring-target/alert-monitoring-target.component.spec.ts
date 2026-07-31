import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AlertMonitoringTargetComponent } from './alert-monitoring-target.component';

describe('AlertMonitoringTargetComponent', () => {
  let component: AlertMonitoringTargetComponent;
  let fixture: ComponentFixture<AlertMonitoringTargetComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AlertMonitoringTargetComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AlertMonitoringTargetComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
