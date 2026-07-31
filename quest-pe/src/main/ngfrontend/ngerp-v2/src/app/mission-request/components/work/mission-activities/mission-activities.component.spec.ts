import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionActivitiesComponent } from './mission-activities.component';

describe('MissionActivitiesComponent', () => {
  let component: MissionActivitiesComponent;
  let fixture: ComponentFixture<MissionActivitiesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionActivitiesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionActivitiesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
