import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InvestmentTimelineComponent } from './investment-timeline.component';

describe('InvestmentTimelineComponent', () => {
  let component: InvestmentTimelineComponent;
  let fixture: ComponentFixture<InvestmentTimelineComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [InvestmentTimelineComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestmentTimelineComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
