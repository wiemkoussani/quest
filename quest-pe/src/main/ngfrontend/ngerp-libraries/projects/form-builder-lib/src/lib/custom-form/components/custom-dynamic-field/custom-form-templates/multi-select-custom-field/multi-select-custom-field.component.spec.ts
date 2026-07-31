import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MultiSelectCustomFieldComponent } from './multi-select-custom-field.component';

describe('MultiSelectCustomFieldComponent', () => {
  let component: MultiSelectCustomFieldComponent;
  let fixture: ComponentFixture<MultiSelectCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MultiSelectCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MultiSelectCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
