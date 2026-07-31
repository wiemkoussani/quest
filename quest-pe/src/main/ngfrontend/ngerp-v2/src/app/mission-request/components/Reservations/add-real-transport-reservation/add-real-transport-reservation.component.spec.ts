import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddRealTransportReservationComponent } from './add-real-transport-reservation.component';

describe('AddRealTransportReservationComponent', () => {
  let component: AddRealTransportReservationComponent;
  let fixture: ComponentFixture<AddRealTransportReservationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddRealTransportReservationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddRealTransportReservationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
