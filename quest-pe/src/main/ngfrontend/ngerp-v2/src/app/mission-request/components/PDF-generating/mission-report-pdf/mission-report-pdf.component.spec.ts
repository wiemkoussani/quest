import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionReportPdfComponent } from './mission-report-pdf.component';

describe('MissionReportPdfComponent', () => {
  let component: MissionReportPdfComponent;
  let fixture: ComponentFixture<MissionReportPdfComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionReportPdfComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionReportPdfComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
