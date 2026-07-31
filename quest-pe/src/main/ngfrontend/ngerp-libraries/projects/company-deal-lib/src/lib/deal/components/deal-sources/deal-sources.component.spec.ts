import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealSourcesComponentComponent } from './deal-sources.component';

describe('DealSourcesComponentComponent', () => {
  let component: DealSourcesComponentComponent;
  let fixture: ComponentFixture<DealSourcesComponentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealSourcesComponentComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealSourcesComponentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
