import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantOrderViewComponent } from './grant-order-view.component';

describe('GrantOrderViewComponent', () => {
  let component: GrantOrderViewComponent;
  let fixture: ComponentFixture<GrantOrderViewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantOrderViewComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantOrderViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
