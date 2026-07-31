import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantStepValidationComponent } from './grant-step-validation.component';

describe('GrantStepValidationComponent', () => {
  let component: GrantStepValidationComponent;
  let fixture: ComponentFixture<GrantStepValidationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantStepValidationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantStepValidationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
