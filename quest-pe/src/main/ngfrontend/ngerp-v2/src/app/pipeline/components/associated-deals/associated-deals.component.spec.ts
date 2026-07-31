import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AssociatedDealsComponent } from './associated-deals.component';

describe('AssociatedDealsComponent', () => {
  let component: AssociatedDealsComponent;
  let fixture: ComponentFixture<AssociatedDealsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AssociatedDealsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AssociatedDealsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
