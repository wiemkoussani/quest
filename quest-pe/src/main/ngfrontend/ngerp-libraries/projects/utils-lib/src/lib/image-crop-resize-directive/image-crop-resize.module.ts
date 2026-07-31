import { ModuleWithProviders, NgModule } from '@angular/core';
import { ImageCropResizeComponent } from './components/image-crop-resize/image-crop-resize.component';
import { FileUploadModule } from 'ng2-file-upload';
import { TranslatePipeModule } from '../pipes/translate.pipe';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { ImageCropResizeDirective } from './directives/image-crop-resize.directive';
import { GalleriaModule } from 'primeng/galleria';

@NgModule({
  declarations: [ ImageCropResizeComponent, ImageCropResizeDirective],
  exports: [ImageCropResizeComponent, ImageCropResizeDirective],
  imports: [
    FileUploadModule,
    TranslatePipeModule,
    CommonModule,
    ButtonModule,
    DialogModule,
    GalleriaModule
  ],
  providers: [],
})
export class ImageCropResizeModule {
  public static forRoot(UploadService): ModuleWithProviders<any> {
    return {
      ngModule: ImageCropResizeModule,
      providers: [{ provide: 'UploadService', useClass: UploadService }],
    };
  }
}
