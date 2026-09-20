import user from '@/store/modules/user'
import sysinfo from '@/store/modules/sysinfo'
import project from '@/store/modules/project'
import location from '@/store/modules/location'
import settings from '@/store/modules/settings'
import borehole from '@/store/modules/borehole'
import networkstatus from '@/store/modules/networkstatus'
import getters from './getters'
import {createStore} from "vuex";

const store = createStore({
    modules: {
        user,
        sysinfo,
        project,
        location,
        settings,
        borehole,
        networkstatus
    },
    getters
});
export default store;
