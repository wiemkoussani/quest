import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PredominantSectorSelectionComponent } from './predominant-sector-selection.component';

describe('PredominantSectorSelectionComponent', () => {
  let component: PredominantSectorSelectionComponent;
  let fixture: ComponentFixture<PredominantSectorSelectionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [PredominantSectorSelectionComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PredominantSectorSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
