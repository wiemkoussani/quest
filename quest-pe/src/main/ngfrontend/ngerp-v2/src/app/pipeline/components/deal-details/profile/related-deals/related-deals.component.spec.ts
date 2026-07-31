import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RelatedDealsComponent } from './related-deals.component';

describe('RelatedDealsComponent', () => {
  let component: RelatedDealsComponent;
  let fixture: ComponentFixture<RelatedDealsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RelatedDealsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RelatedDealsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
