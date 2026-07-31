import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EditRendererComponent } from './edit-renderer.component';

describe('EditRendererComponent', () => {
  let component: EditRendererComponent;
  let fixture: ComponentFixture<EditRendererComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EditRendererComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditRendererComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
