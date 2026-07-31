import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FundFeesComponent } from './fund-fees.component';

describe('FundFeesComponent', () => {
  let component: FundFeesComponent;
  let fixture: ComponentFixture<FundFeesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FundFeesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FundFeesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
