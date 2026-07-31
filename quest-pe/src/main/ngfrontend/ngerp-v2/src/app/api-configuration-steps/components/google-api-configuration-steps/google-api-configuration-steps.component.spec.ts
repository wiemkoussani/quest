import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GoogleApiConfigurationStepsComponent } from './google-api-configuration-steps.component';

describe('GoogleApiConfigurationStepsComponent', () => {
  let component: GoogleApiConfigurationStepsComponent;
  let fixture: ComponentFixture<GoogleApiConfigurationStepsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GoogleApiConfigurationStepsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GoogleApiConfigurationStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
