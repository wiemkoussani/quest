import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FroalaCustomFieldComponent } from './froala-custom-field.component';

describe('FroalaCustomFieldComponent', () => {
  let component: FroalaCustomFieldComponent;
  let fixture: ComponentFixture<FroalaCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FroalaCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FroalaCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
