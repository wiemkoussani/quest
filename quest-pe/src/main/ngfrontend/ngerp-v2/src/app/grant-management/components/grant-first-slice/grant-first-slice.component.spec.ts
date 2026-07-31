import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantFirstSliceComponent } from './grant-first-slice.component';

describe('GrantFirstSliceComponent', () => {
  let component: GrantFirstSliceComponent;
  let fixture: ComponentFixture<GrantFirstSliceComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantFirstSliceComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantFirstSliceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
