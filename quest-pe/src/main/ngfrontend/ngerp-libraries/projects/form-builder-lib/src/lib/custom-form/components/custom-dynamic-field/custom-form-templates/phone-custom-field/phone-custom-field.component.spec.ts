import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PhoneCustomFieldComponent } from './phone-custom-field.component';

describe('PhoneCustomFieldComponent', () => {
  let component: PhoneCustomFieldComponent;
  let fixture: ComponentFixture<PhoneCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [PhoneCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PhoneCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
