import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DynamicWindowHeaderComponent } from './dynamic-window-header.component';

describe('DynamicWindowHeaderComponent', () => {
  let component: DynamicWindowHeaderComponent;
  let fixture: ComponentFixture<DynamicWindowHeaderComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DynamicWindowHeaderComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DynamicWindowHeaderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
