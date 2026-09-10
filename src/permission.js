import router from './router'
import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isHttp } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import useUserStore from '@/store/modules/user'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permission'
import useProjectStore from '@/store/modules/project'

NProgress.configure({ showSpinner: false });

const whiteList = ['/login', '/register','/cropWechatLogin',"/cropWeChatLoginSuccess","/cropWechatBinding","/cropWeChatBindingSuccess","/wxwork/approval","/wxwork/original-approval"];

/**
 * 路由检测菜单变化
 * @param path
 */
function switchMenu(path) {
  const regexHome = /^\/home/;
  const regexProject = /^\/project/;
  const regexUser = /^\/user/;
  const permissionStore = usePermissionStore()
  console.log('跳转路由', path)
  if(regexHome.test(path)||path == '/index'||regexUser.test(path)){
    permissionStore.defaultRoutes = permissionStore.homeRouters
  } else if(regexProject.test(path)){
    permissionStore.defaultRoutes = permissionStore.projectRouters
  } else {
    permissionStore.defaultRoutes = permissionStore.adminRouters
  }
}

router.beforeEach((to, from, next) => {
  switchMenu(to.path)
  NProgress.start()
  if (getToken()) {
    to.meta.title && useSettingsStore().setTitle(to.meta.title)
    /* has token*/
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else if (whiteList.indexOf(to.path) !== -1) {
      console.log('路由成功')
      next()
    } else {
      if (useUserStore().roles.length === 0) {
        isRelogin.show = true
        // 判断当前用户是否已拉取完user_info信息
        useUserStore().getInfo().then(() => {
          isRelogin.show = false
          usePermissionStore().generateRoutes().then(accessRoutes => {
            // 根据roles权限生成可访问的路由表
            accessRoutes.forEach(route => {
              if (!isHttp(route.path)) {
                router.addRoute(route) // 动态添加可访问路由表
              }
            })
            console.log('路由成功')
            next({ ...to, replace: true }) // hack方法 确保addRoutes已完成
          })
        }).catch(err => {
          useUserStore().logOut().then(() => {
            ElMessage.error(err)
            next({ path: '/' })
          })
        })
      } else {
        // 判断是否为项目页面，若是则检查并更新项目配置
        const regexProject = /^\/project/
        if (regexProject.test(to.path)) {
          const projectStore = useProjectStore()
          if (!projectStore.id) {
            // 没有项目ID，重定向到首页
            next({ path: '/home' })
            NProgress.done()
            return
          }
          // 有项目ID，异步更新项目配置（不阻塞路由跳转）
          projectStore.fetchAndUpdateProjectInfo(projectStore.id)
        }
        console.log('路由成功')
        next()
      }
    }
  } else {
    // 没有token
    if (whiteList.indexOf(to.path) !== -1) {
      // 在免登录白名单，直接进入
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`) // 否则全部重定向到登录页
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})
