import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ObsoleteSelectionComponent } from './obsolete-selection.component';

describe('ObsoleteSelectionComponent', () => {
  let component: ObsoleteSelectionComponent;
  let fixture: ComponentFixture<ObsoleteSelectionComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ObsoleteSelectionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ObsoleteSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
