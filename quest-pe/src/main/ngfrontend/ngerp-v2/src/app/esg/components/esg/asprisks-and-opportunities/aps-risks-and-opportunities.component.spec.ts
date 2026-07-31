import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApsRisksAndOpportunitiesComponent } from './aps-risks-and-opportunities.component';

describe('ASPRisksAndOpportunitiesComponent', () => {
  let component: ApsRisksAndOpportunitiesComponent;
  let fixture: ComponentFixture<ApsRisksAndOpportunitiesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ApsRisksAndOpportunitiesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ApsRisksAndOpportunitiesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
