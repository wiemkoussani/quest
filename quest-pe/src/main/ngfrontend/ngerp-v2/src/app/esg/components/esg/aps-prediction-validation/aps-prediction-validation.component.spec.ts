import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApsPredictionValidationComponent } from './aps-prediction-validation.component';

describe('ApsPredictionValidationComponent', () => {
  let component: ApsPredictionValidationComponent;
  let fixture: ComponentFixture<ApsPredictionValidationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ApsPredictionValidationComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ApsPredictionValidationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
