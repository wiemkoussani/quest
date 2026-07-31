import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InvestorVehiclesComponent } from './investor-vehicles.component';

describe('InvestorVehiclesComponent', () => {
  let component: InvestorVehiclesComponent;
  let fixture: ComponentFixture<InvestorVehiclesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [InvestorVehiclesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestorVehiclesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
