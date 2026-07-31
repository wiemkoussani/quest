import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionReportFeedbackComponent } from './mission-report-feedback.component';

describe('MissionReportFeedbackComponent', () => {
  let component: MissionReportFeedbackComponent;
  let fixture: ComponentFixture<MissionReportFeedbackComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionReportFeedbackComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionReportFeedbackComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
