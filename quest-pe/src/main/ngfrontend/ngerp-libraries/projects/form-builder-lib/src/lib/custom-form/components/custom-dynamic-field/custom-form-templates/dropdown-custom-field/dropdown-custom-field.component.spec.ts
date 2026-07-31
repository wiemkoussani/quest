import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DropdownCustomFieldComponent } from './dropdown-custom-field.component';

describe('DropdownCustomFieldComponent', () => {
  let component: DropdownCustomFieldComponent;
  let fixture: ComponentFixture<DropdownCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DropdownCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DropdownCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
