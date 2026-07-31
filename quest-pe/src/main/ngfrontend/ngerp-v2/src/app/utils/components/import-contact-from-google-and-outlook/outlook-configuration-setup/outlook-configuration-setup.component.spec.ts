import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OutlookConfigurationSetupComponent } from './outlook-configuration-setup.component';

describe('OutlookConfigurationSetupComponent', () => {
  let component: OutlookConfigurationSetupComponent;
  let fixture: ComponentFixture<OutlookConfigurationSetupComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OutlookConfigurationSetupComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OutlookConfigurationSetupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
