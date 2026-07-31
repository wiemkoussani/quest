import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OtherAddressesComponent } from './other-addresses.component';

describe('OtherAddressesComponent', () => {
  let component: OtherAddressesComponent;
  let fixture: ComponentFixture<OtherAddressesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OtherAddressesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OtherAddressesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
