import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MultipleAddressComponent } from './multiple-address.component';

describe('MultipleAddressComponent', () => {
  let component: MultipleAddressComponent;
  let fixture: ComponentFixture<MultipleAddressComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MultipleAddressComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MultipleAddressComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
