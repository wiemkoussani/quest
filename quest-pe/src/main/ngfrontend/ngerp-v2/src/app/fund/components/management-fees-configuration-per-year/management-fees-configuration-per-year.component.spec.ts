import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ManagementFeesConfigurationPerYearComponent } from './management-fees-configuration-per-year.component';

describe('ManagementFeesConfigurationPerYearComponent', () => {
  let component: ManagementFeesConfigurationPerYearComponent;
  let fixture: ComponentFixture<ManagementFeesConfigurationPerYearComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ManagementFeesConfigurationPerYearComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManagementFeesConfigurationPerYearComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
