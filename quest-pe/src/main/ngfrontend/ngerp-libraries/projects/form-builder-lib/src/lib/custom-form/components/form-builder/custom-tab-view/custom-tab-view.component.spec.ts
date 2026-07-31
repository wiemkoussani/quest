import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomTabViewComponent } from './custom-tab-view.component';

describe('CustomTabViewComponent', () => {
  let component: CustomTabViewComponent;
  let fixture: ComponentFixture<CustomTabViewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CustomTabViewComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CustomTabViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
