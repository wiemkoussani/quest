import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddRealOtherReservationComponent } from './add-real-other-reservation.component';

describe('AddRealOtherReservationComponent', () => {
  let component: AddRealOtherReservationComponent;
  let fixture: ComponentFixture<AddRealOtherReservationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddRealOtherReservationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddRealOtherReservationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
