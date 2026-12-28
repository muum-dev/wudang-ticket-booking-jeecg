import type { AppRouteRecordRaw, AppRouteModule } from '/@/router/types';

import { PAGE_NOT_FOUND_ROUTE, REDIRECT_ROUTE } from '/@/router/routes/basic';

import { mainOutRoutes } from './mainOut';
import { PageEnum } from '/@/enums/pageEnum';
import { t } from '/@/hooks/web/useI18n';

const modules = import.meta.glob('./modules/**/*.ts', { eager: true });

const routeModuleList: AppRouteModule[] = [];

// 加入到路由集合中
Object.keys(modules).forEach((key) => {
  const mod = (modules as Recordable)[key].default || {};
  const modList = Array.isArray(mod) ? [...mod] : [mod];
  routeModuleList.push(...modList);
});

export const asyncRoutes = [PAGE_NOT_FOUND_ROUTE, ...routeModuleList];

export const RootRoute: AppRouteRecordRaw = {
  path: '/',
  name: 'Root',
  redirect: PageEnum.BASE_HOME,
  meta: {
    title: 'Root',
  },
};

export const LoginRoute: AppRouteRecordRaw = {
  path: '/login',
  name: 'Login',
  //新版后台登录，如果想要使用旧版登录放开即可
  // component: () => import('/@/views/sys/login/Login.vue'),
  component: () => import('/@/views/system/loginmini/MiniLogin.vue'),
  meta: {
    title: t('routes.basic.login'),
  },
};

//update-begin---author:wangshuai ---date:20220629  for：auth2登录页面路由------------
export const Oauth2LoginRoute: AppRouteRecordRaw = {
  path: '/oauth2-app/login',
  name: 'oauth2-app-login',
  //新版钉钉免登录，如果想要使用旧版放开即可
  // component: () => import('/@/views/sys/login/OAuth2Login.vue'),
  component: () => import('/@/views/system/loginmini/OAuth2Login.vue'),
  meta: {
    title: t('routes.oauth2.login'),
  },
};
//update-end---author:wangshuai ---date:20220629  for：auth2登录页面路由------------

/**
 * 【通过token直接静默登录】流程办理登录页面 中转跳转
 */
export const TokenLoginRoute: AppRouteRecordRaw = {
  path: '/tokenLogin',
  name: 'TokenLoginRoute',
  component: () => import('/@/views/sys/login/TokenLoginPage.vue'),
  meta: {
    title: '带token登录页面',
    ignoreAuth: true,
  },
};
// 武当山票务：独立前台入口（不进后台菜单、不套后台 Layout，免登录直接访问）
// 1) 票务首页：/wds/home  2) 门票预订页：/wds/tickets  3) 预约填写页：/wds/booking
// 4) 核销工作台：/wds/verify  5) 后台管理：/ 下的 JeecgBoot 菜单
export const WdsHomeRoute: AppRouteRecordRaw = {
  path: '/wds/home',
  name: 'WdsHomePage',
  component: () => import('/@/views/wds/home/index.vue'),
  meta: {
    title: '武当山票务',
    ignoreAuth: true,
  },
};

export const WdsTicketsRoute: AppRouteRecordRaw = {
  path: '/wds/tickets',
  name: 'WdsTicketsPage',
  component: () => import('/@/views/wds/tickets/index.vue'),
  meta: {
    title: '武当山门票预订',
    ignoreAuth: true,
  },
};

export const WdsBookingRoute: AppRouteRecordRaw = {
  path: '/wds/booking',
  name: 'WdsBookingPage',
  component: () => import('/@/views/wds/booking/index.vue'),
  meta: {
    title: '游客预约',
    ignoreAuth: true,
  },
};

export const WdsVerifyRoute: AppRouteRecordRaw = {
  path: '/wds/verify',
  name: 'WdsVerifyPage',
  component: () => import('/@/views/wds/verify/index.vue'),
  meta: {
    title: '票务核销',
    ignoreAuth: true,
  },
};

// Basic routing without permission
export const basicRoutes = [
  LoginRoute,
  RootRoute,
  ...mainOutRoutes,
  REDIRECT_ROUTE,
  PAGE_NOT_FOUND_ROUTE,
  TokenLoginRoute,
  Oauth2LoginRoute,
  WdsHomeRoute,
  WdsTicketsRoute,
  WdsBookingRoute,
  WdsVerifyRoute,
];
