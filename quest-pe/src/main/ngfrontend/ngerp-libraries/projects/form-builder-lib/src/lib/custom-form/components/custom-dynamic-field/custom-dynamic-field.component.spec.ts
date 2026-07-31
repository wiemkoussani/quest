import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomDynamicFieldComponent } from './custom-dynamic-field.component';

describe('CustomDynamicFieldComponent', () => {
  let component: CustomDynamicFieldComponent;
  let fixture: ComponentFixture<CustomDynamicFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CustomDynamicFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CustomDynamicFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
