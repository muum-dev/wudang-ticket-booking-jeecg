import type { Router } from 'vue-router';
import { getAuthCache } from '/@/utils/auth';
import { TOKEN_KEY } from '/@/enums/cacheEnum';

/**
 * 武当山票务：前后台互跳的统一入口。
 * 说明：
 *   1. 前台页面（/wds/home、/wds/booking、/wds/verify）走独立路由（ignoreAuth），不套后台 Layout，不会出现后台侧边栏；
 *   2. 后台页面（/wds/scenic 等）仍在 JeecgBoot Layout 下，受登录与菜单权限校验保护；
 *   3. 跳转一律走 router.push，由路由实例自行拼接 history / hash 前缀，兼容 createWebHistory 与 createWebHashHistory。
 */
export const FRONT_HOME_PATH = '/wds/home';
export const FRONT_BOOKING_PATH = '/wds/booking';
export const FRONT_VERIFY_PATH = '/wds/verify';
/** 后台“武当山票务”一级菜单下的默认首页 */
export const ADMIN_WDS_HOME_PATH = '/wds/scenic';

/** 是否已登录后台（本地已有 token） */
export function isAdminLogged(): boolean {
  return !!getAuthCache<string>(TOKEN_KEY);
}

/** 后台入口：已登录直接进后台首页，未登录去登录页（登录后仍由权限守卫校验菜单权限） */
export function adminEntryPath(): string {
  return isAdminLogged() ? ADMIN_WDS_HOME_PATH : '/login';
}

/** 从任意前台/后台页面进入后台管理 */
export function goAdmin(router: Router): void {
  router.push(adminEntryPath());
}

/** 从后台/核销工作台返回游客预约前台 */
export function goFrontBooking(router: Router): void {
  router.push(FRONT_BOOKING_PATH);
}
