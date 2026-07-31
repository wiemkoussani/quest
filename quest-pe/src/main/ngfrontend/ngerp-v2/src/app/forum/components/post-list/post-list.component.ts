import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { WindowConfigService, WindowService, ConfirmationDialogService, DynamicWindowComponent } from 'window-lib';
import { PostService } from '../../services/post.service';
import { Post } from '../../models/post';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableDirective, handleSidebarItemsFocus } from 'utils-lib';
import { MenuItem } from 'primeng/api';
import { BlogDetailsTabs } from '../../models/BlogDetailsTabs';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { PostDetailComponent } from '../post-detail/post-detail.component';

@Component({
  selector: 'app-post-list',
  templateUrl: './post-list.component.html',
  styleUrls: ['./post-list.component.css'],
})
export class PostListComponent implements OnInit {
  @Input() reference: DynamicWindowComponent;
  @Input() data: any;

  @Output() close: EventEmitter<any> = new EventEmitter();

  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  tabConfigMap: Map<number, any> = new Map<number, any>();
  closeEvent: EventEmitter<any> = new EventEmitter();
  posts: Post[];
  componentName: any;
  category: any;
  comments: any[] = [];
  tableDirective: TableDirective;
  items: MenuItem[];

  constructor(
    private postService: PostService,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private moduleLoadService?: ModuleLoadService,
  ) {
    this.items = [
      {
        label: 'Posts',
        icon: 'pi pi-user',
        command: (event) => {
          this.onTabChange(BlogDetailsTabs.POSTS);
        },
      },
    ];
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createPostDetailComponent();
    this.setFirstItemStyleClass();
    handleSidebarItemsFocus();
  }

  setFirstItemStyleClass() {
    this.items[0].styleClass = 'selectedMenu';
  }
  onTabChange(tab: number) {
    this.setSelectedStyleClass(tab);
    this.container.clear();
    this.tabConfigMap.get(tab).injectionHandler();
  }

  setSelectedStyleClass(rank: number) {
    this.items.map((item) => {
      if (this.items.indexOf(item) == rank) {
        item.styleClass = 'selectedMenu';
      } else {
        item.styleClass = '';
      }
    });
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(BlogDetailsTabs.POSTS, { injectionHandler: this.createPostDetailComponent });
  }

  createPostDetailComponent = () => {
    this.moduleLoadService.loadModule(PostDetailComponent).then(() => {
      const postDetailFactory = this.moduleLoadService.cfr.resolveComponentFactory(PostDetailComponent);
      const postDetailComponentRef = this.container.createComponent(postDetailFactory);
      postDetailComponentRef.instance.data = { ...this.data };
      postDetailComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };

  closeWindow() {
    this.closeEvent.emit();
    this.close.emit('close');
    this.reference.display = false;
    this.windowService.removeFromActiveWindow(this.reference);
  }
}
