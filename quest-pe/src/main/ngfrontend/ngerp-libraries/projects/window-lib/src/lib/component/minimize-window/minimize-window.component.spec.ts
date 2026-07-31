import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MinimizeWindowComponent } from './minimize-window.component';

describe('MinimizeWindowComponent', () => {
  let component: MinimizeWindowComponent;
  let fixture: ComponentFixture<MinimizeWindowComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MinimizeWindowComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MinimizeWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
