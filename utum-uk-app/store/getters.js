const getters = {
  userId: state => state.user.userId,
  token: state => state.user.token,
  avatar: state => state.user.avatar,
  name: state => state.user.name,
  roles: state => state.user.roles,
  permissions: state => state.user.permissions,
  statusbar: state => state.sysinfo.statusbar,
  custombar: state => state.sysinfo.custombar,
  sysinfo: state => state.sysinfo.sysinfo,
  iosandroid: state => state.sysinfo.iosandroid,
  projectId: state => state.project.projectId,
  projectInfo: state => state.project.projectInfo,
  latestDesignList: state => state.borehole.latestDesignList,
}
export default getters
