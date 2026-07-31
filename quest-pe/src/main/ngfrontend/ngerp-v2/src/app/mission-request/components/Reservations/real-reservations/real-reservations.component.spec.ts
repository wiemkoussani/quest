import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RealReservationsComponent } from './real-reservations.component';

describe('RealReservationsComponent', () => {
  let component: RealReservationsComponent;
  let fixture: ComponentFixture<RealReservationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RealReservationsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RealReservationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
