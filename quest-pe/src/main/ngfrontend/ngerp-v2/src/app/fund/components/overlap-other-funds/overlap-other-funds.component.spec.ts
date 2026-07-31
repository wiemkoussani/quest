import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverlapOtherFundsComponent } from './overlap-other-funds.component';

describe('OverlapOtherFundsComponent', () => {
  let component: OverlapOtherFundsComponent;
  let fixture: ComponentFixture<OverlapOtherFundsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OverlapOtherFundsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OverlapOtherFundsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
