import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MicrosoftApiConfigurationStepsComponent } from './microsoft-api-configuration-steps.component';

describe('MicrosoftApiConfigurationStepsComponent', () => {
  let component: MicrosoftApiConfigurationStepsComponent;
  let fixture: ComponentFixture<MicrosoftApiConfigurationStepsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MicrosoftApiConfigurationStepsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MicrosoftApiConfigurationStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
