export class WindowUtil {
  private static readonly asideMenuWidth = 136;
  private static readonly limit = { minWidth: 180, maxWidth: window.innerWidth - WindowUtil.asideMenuWidth };

  static getWidth(coefficient: number, minWidth: number, maxWidth: number) {
        let innerWidth: number = window.innerWidth;
        if (((coefficient / 100) * innerWidth) < minWidth) { return minWidth; }
        else if (((coefficient / 100) * innerWidth) > maxWidth) { return maxWidth; }
         return (coefficient / 100) * innerWidth;
    }

  static percentageToWidth(percentage: number) {
    return this.getWidth(percentage, WindowUtil.limit.minWidth, WindowUtil.limit.maxWidth);
  }
}
