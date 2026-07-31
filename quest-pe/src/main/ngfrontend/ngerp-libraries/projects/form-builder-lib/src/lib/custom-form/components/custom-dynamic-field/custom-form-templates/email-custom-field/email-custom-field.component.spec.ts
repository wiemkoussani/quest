import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EmailCustomFieldComponent } from './email-custom-field.component';

describe('EmailCustomFieldComponent', () => {
  let component: EmailCustomFieldComponent;
  let fixture: ComponentFixture<EmailCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EmailCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EmailCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
