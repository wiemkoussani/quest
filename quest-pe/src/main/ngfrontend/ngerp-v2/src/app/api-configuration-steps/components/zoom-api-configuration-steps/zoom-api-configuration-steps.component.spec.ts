import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ZoomApiConfigurationStepsComponent } from './zoom-api-configuration-steps.component';

describe('ZoomApiConfigurationStepsComponent', () => {
  let component: ZoomApiConfigurationStepsComponent;
  let fixture: ComponentFixture<ZoomApiConfigurationStepsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ZoomApiConfigurationStepsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ZoomApiConfigurationStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
