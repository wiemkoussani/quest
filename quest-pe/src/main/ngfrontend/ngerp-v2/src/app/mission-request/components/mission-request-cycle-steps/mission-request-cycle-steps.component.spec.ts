import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionRequestCycleStepsComponent } from './mission-request-cycle-steps.component';

describe('MissionRequestCycleStepsComponent', () => {
  let component: MissionRequestCycleStepsComponent;
  let fixture: ComponentFixture<MissionRequestCycleStepsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionRequestCycleStepsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionRequestCycleStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
