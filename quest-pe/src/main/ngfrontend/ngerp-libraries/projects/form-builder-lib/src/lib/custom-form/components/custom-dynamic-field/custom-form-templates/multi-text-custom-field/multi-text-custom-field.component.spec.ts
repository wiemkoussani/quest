import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MultiTextCustomFieldComponent } from './multi-text-custom-field.component';

describe('MultiTextCustomFieldComponent', () => {
  let component: MultiTextCustomFieldComponent;
  let fixture: ComponentFixture<MultiTextCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MultiTextCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MultiTextCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
