import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MassMailingWizardStepperComponent } from './mass-mailing-wizard-stepper.component';

describe('MassMailingWizardStepperComponent', () => {
  let component: MassMailingWizardStepperComponent;
  let fixture: ComponentFixture<MassMailingWizardStepperComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MassMailingWizardStepperComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MassMailingWizardStepperComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
