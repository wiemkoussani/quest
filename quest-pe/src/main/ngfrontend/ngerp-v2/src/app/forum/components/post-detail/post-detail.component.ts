import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { PostService } from '../../services/post.service';
import { Post } from '../../models/post';
import { UploadService } from '../../../utils/services/upload.service';
import { AddPostComponent } from '../add-post/add-post.component';
import { ADD_QUESTION_CONFIG } from '../../forum.config';
import { INTRO_CONFIG_MEDIA, WindowConfigService, WindowService } from 'window-lib';
import { CommentListComponent } from '../comment-list/comment-list.component';
import { UsersService } from '../../../user-management/services/users.services';
import { UserManagement } from 'models-lib';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-post-detail',
  templateUrl: './post-detail.component.html',
  styleUrls: ['./post-detail.component.css'],
})
export class PostDetailComponent extends AuditComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();

  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;

  posts: Post[] = [];
  loadedMembersImages = [];
  currentUser: UserManagement = new UserManagement();
  selectedPost: Post;

  isContainerEmpty = true;
  LoadViewByIndexMap: Map<number, any> = new Map();

  constructor(
    private postService: PostService,
    private uploadService: UploadService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private userService: UsersService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private elementRef: ElementRef,
    private renderer: Renderer2,
    sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.LoadViewByIndexMap.set(0, this.commentsListComponent);
  }

  ngOnInit(): void {
    this.getCurrentUser();
    this.getPosts();
  }

  getCurrentUser() {
    this.postService.getCurrentUser().subscribe((currentUser) => {
      this.currentUser = currentUser;
      this.getCurrentUserImage();
    });
  }

  getPosts() {
    if (this.data?.dealRelated) {
      this.getDealRelatedPosts();
    } else if (this.data?.entityRelated) {
      this.getEntityRelatedPosts();
    } else {
      this.getAllPosts();
    }
  }

  getUsersImages() {
    for (const post of this.posts) {
      if (post.author.image != null && !this.loadedMembersImages.includes(post.author)) {
        this.loadedMembersImages.push(post.author);
        this.downloadAndSetBlobPath(post.author.image);
      } else if (this.loadedMembersImages.includes(post.author)) {
        const matchingMember = this.loadedMembersImages.find((member) => member.id === post.author.id);
        if (matchingMember) {
          console.log(matchingMember);
          post.author.image.blobPath = matchingMember.image.blobPath;
        }
      }
    }
  }

  getCurrentUserImage() {
    if (this.currentUser.imageDto != null) {
      this.downloadAndSetBlobPath(this.currentUser.imageDto);
    }
  }

  addPost() {
    let data = { ...this.data, post: null };
    const windowConfig = this.windowConfigService.createConfig(ADD_QUESTION_CONFIG, 'Add');
    windowConfig.tutoInfo = INTRO_CONFIG_MEDIA.addPost;
    this.windowService.openWindow(AddPostComponent, data, windowConfig).then((window) => {
      window.onDataChange.subscribe((res) => {
        if (this.currentUser.imageDto != null) res.author.image.blobPath = this.currentUser.imageDto.blobPath;
        this.posts.unshift(res);
      });
    });
  }

  getSelectedPost(post) {
    this.selectedPost = post;
  }

  onTabChange() {
    this.container.clear();
    this.isContainerEmpty = false;
    this.LoadViewByIndexMap.get(0)();
  }

  commentsListComponent = () => {
    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(CommentListComponent);
    const commentsListComponent: ComponentRef<CommentListComponent> = profileFactory.create(
      this.container.parentInjector,
    );
    commentsListComponent.instance.data = {
      ...this.data,
      post: this.selectedPost,
      isOwner: this.isCurrentUserPostOwner(),
    };
    this.container.insert(commentsListComponent.hostView);
    commentsListComponent.instance.dataChangeEvent.subscribe(() => {
      this.container.clear();
      this.isContainerEmpty = true;
      this.getPosts();
    });
  };
  isCurrentUserPostOwner(): boolean {
    return this.selectedPost?.author?.id == this.currentUser?.id;
  }

  async downloadAndSetBlobPath(document) {
    const img = await this.uploadService.downloadFile(document.id).toPromise();
    let reader = new FileReader();
    reader.addEventListener('load', () => {
      document.blobPath = reader.result as string;
    });
    reader.readAsDataURL(img);
  }

  getAllPosts() {
    this.postService.getAllPosts().subscribe((posts) => {
      this.posts = posts;
      this.getUsersImages();
    });
  }

  getDealRelatedPosts() {
    this.postService.getPostsByDeal(this.data.deal?.id).subscribe((posts) => {
      this.posts = posts;
      this.getUsersImages();
    });
  }

  getEntityRelatedPosts() {
    this.postService.getPostsByEntity(this.data.entity.id).subscribe((posts) => {
      this.posts = posts;
      this.getUsersImages();
    });
  }
}
