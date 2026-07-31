import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditInvestmentTimelineComponent } from './edit-investment-timeline.component';

describe('EditInvestmentTimelineComponent', () => {
  let component: EditInvestmentTimelineComponent;
  let fixture: ComponentFixture<EditInvestmentTimelineComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditInvestmentTimelineComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditInvestmentTimelineComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
