import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NoticeDistributionPdfComponent } from './notice-distribution-pdf.component';

describe('NoticeDistributionPdfComponent', () => {
  let component: NoticeDistributionPdfComponent;
  let fixture: ComponentFixture<NoticeDistributionPdfComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NoticeDistributionPdfComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NoticeDistributionPdfComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
