export enum PostVisibility {
  PRIVATE = 'PRIVATE',
  TEAM = 'TEAM',
  PUBLIC = 'PUBLIC',
}

export const PostVisibilityTranslationMap: Record<PostVisibility, string> = {
  [PostVisibility.PRIVATE]: 'FORUM.VISIBILITY.PRIVATE',
  [PostVisibility.TEAM]: 'FORUM.VISIBILITY.TEAM',
  [PostVisibility.PUBLIC]: 'FORUM.VISIBILITY.PUBLIC',
};
