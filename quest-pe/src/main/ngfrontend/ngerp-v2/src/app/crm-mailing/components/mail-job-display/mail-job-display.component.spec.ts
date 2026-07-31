import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MailJobDisplayComponent } from './mail-job-display.component';

describe('MailJobDisplayComponent', () => {
  let component: MailJobDisplayComponent;
  let fixture: ComponentFixture<MailJobDisplayComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MailJobDisplayComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MailJobDisplayComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
