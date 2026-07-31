import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RadioCustomFieldComponent } from './radio-custom-field.component';

describe('RadioCustomFieldComponent', () => {
  let component: RadioCustomFieldComponent;
  let fixture: ComponentFixture<RadioCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RadioCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RadioCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
