import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddOtherReservationComponent } from './add-other-reservation.component';

describe('AddOtherReservationComponent', () => {
  let component: AddOtherReservationComponent;
  let fixture: ComponentFixture<AddOtherReservationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddOtherReservationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddOtherReservationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
