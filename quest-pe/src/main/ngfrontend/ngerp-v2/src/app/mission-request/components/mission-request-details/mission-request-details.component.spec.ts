import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionRequestDetailsComponent } from './mission-request-details.component';

describe('MissionRequestDetailsComponent', () => {
  let component: MissionRequestDetailsComponent;
  let fixture: ComponentFixture<MissionRequestDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionRequestDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionRequestDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
