import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { SpvDetailsComponent } from './spv-details.component';

describe('SpvDetailsComponent', () => {
  let component: SpvDetailsComponent;
  let fixture: ComponentFixture<SpvDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [SpvDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpvDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
