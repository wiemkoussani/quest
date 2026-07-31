import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EditMondatoryComponent } from './edit-mondatory.component';

describe('EditMondatoryComponent', () => {
  let component: EditMondatoryComponent;
  let fixture: ComponentFixture<EditMondatoryComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EditMondatoryComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditMondatoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
