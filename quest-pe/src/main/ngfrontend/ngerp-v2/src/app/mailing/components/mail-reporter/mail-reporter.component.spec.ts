import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MailReporterComponent } from './mail-reporter.component';

describe('UserMailsComponent', () => {
  let component: MailReporterComponent;
  let fixture: ComponentFixture<MailReporterComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MailReporterComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MailReporterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
