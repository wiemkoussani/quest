export interface PermissionServiceInterface {
  hasPermission(operation: string): boolean;
}
