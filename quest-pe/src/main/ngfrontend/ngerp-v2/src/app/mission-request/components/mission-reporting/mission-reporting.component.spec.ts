import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionReportingComponent } from './mission-reporting.component';

describe('MissionReportingComponent', () => {
  let component: MissionReportingComponent;
  let fixture: ComponentFixture<MissionReportingComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionReportingComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionReportingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
