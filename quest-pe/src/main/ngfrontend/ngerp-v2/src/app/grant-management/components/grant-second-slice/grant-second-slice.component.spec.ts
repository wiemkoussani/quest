import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantSecondSliceComponent } from './grant-second-slice.component';

describe('GrantSecondSliceComponent', () => {
  let component: GrantSecondSliceComponent;
  let fixture: ComponentFixture<GrantSecondSliceComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantSecondSliceComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantSecondSliceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
