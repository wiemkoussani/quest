import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddTransportReservationComponent } from './add-transport-reservation.component';

describe('AddTransportReservationComponent', () => {
  let component: AddTransportReservationComponent;
  let fixture: ComponentFixture<AddTransportReservationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddTransportReservationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddTransportReservationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
