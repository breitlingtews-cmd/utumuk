import hasRole from './permission/hasRole'
import hasPermi from './permission/hasPermi'
import copyText from './common/copyText'
import checkLogin from './common/checkLogin'
import preReClick from './common/preReClick'

export default function directive(app){
  app.directive('hasRole', hasRole)
  app.directive('hasPermi', hasPermi)
  app.directive('copyText', copyText)
  app.directive('checkLogin', checkLogin)
  app.directive('preReClick', preReClick)
}