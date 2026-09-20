import vue from '@vitejs/plugin-vue'

import createAutoImport from './auto-import'
import createSvgIcon from './svg-icon'
import createCompression from './compression'
import createSetupExtend from './setup-extend'
// import usePluginImport from 'vite-plugin-importer'
export default function createVitePlugins(viteEnv, isBuild = false) {
    const vitePlugins = [vue({
        template: {
            compilerOptions: {
                isCustomElement: (tag) => tag.startsWith('r-')
            }
        }
    })]
    vitePlugins.push(createAutoImport())
    vitePlugins.push(createSetupExtend())
    vitePlugins.push(createSvgIcon(isBuild))
    // vitePlugins.push(usePluginImport({
    //     libraryName: 'view-ui-plus',
    //     libraryDirectory: "src/components"
    // }))
    isBuild && vitePlugins.push(...createCompression(viteEnv))
    return vitePlugins
}
