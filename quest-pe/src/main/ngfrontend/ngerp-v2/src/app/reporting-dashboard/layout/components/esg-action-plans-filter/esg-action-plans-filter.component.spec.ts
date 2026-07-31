import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EsgActionPlansFilterComponent } from './esg-action-plans-filter.component';

describe('EsgActionPlansFilterComponent', () => {
  let component: EsgActionPlansFilterComponent;
  let fixture: ComponentFixture<EsgActionPlansFilterComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EsgActionPlansFilterComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EsgActionPlansFilterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
