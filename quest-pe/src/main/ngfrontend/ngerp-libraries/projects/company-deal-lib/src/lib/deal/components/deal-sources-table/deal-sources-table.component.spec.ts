import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealSourcesTableComponent } from './deal-sources-table.component';

describe('DealSourcesTableComponent', () => {
  let component: DealSourcesTableComponent;
  let fixture: ComponentFixture<DealSourcesTableComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealSourcesTableComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealSourcesTableComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
