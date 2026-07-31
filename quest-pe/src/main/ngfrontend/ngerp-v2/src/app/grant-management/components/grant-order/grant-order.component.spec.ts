import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantOrderComponent } from './grant-order.component';

describe('GrantOrderComponent', () => {
  let component: GrantOrderComponent;
  let fixture: ComponentFixture<GrantOrderComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantOrderComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantOrderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
