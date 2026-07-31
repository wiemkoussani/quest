import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionReservationsComponent } from './mission-reservations.component';

describe('MissionReservationsComponent', () => {
  let component: MissionReservationsComponent;
  let fixture: ComponentFixture<MissionReservationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionReservationsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionReservationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
