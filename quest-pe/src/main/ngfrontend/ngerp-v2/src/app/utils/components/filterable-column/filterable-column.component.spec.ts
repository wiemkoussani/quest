import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FilterableColumnComponent } from './filterable-column.component';

describe('FilterableColumnComponent', () => {
  let component: FilterableColumnComponent;
  let fixture: ComponentFixture<FilterableColumnComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FilterableColumnComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FilterableColumnComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
