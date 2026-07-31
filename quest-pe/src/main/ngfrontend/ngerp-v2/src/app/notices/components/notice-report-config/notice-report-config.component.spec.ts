import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NoticeReportConfigComponent } from './notice-report-config.component';

describe('NoticeReportConfigComponent', () => {
  let component: NoticeReportConfigComponent;
  let fixture: ComponentFixture<NoticeReportConfigComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NoticeReportConfigComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NoticeReportConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
