import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MassMailingWizardComponent } from './mass-mailing-wizard.component';

describe('MassMailingWizardComponent', () => {
  let component: MassMailingWizardComponent;
  let fixture: ComponentFixture<MassMailingWizardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MassMailingWizardComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MassMailingWizardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
