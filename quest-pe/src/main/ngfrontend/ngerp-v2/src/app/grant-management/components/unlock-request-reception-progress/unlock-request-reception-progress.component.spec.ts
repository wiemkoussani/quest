import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UnlockRequestReceptionProgressComponent } from './unlock-request-reception-progress.component';

describe('UnlockRequestReceptionProgressComponent', () => {
  let component: UnlockRequestReceptionProgressComponent;
  let fixture: ComponentFixture<UnlockRequestReceptionProgressComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [UnlockRequestReceptionProgressComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UnlockRequestReceptionProgressComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
