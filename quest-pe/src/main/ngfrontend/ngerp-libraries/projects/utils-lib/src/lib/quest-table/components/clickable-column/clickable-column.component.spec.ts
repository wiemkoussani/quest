import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ClickableColumnComponent } from './clickable-column.component';

describe('ClickableColumnComponent', () => {
  let component: ClickableColumnComponent;
  let fixture: ComponentFixture<ClickableColumnComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ClickableColumnComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ClickableColumnComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
