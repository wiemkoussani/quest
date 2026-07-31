import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ImageCropResizeComponent } from './image-crop-resize.component';

describe('ImageCropResizeComponent', () => {
  let component: ImageCropResizeComponent;
  let fixture: ComponentFixture<ImageCropResizeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ImageCropResizeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ImageCropResizeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
