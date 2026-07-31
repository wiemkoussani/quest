import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionRequestReservationsComponent } from './mission-request-reservations.component';

describe('MissionRequestReservationsComponent', () => {
  let component: MissionRequestReservationsComponent;
  let fixture: ComponentFixture<MissionRequestReservationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionRequestReservationsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionRequestReservationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
