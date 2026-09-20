// import useDictStore from '@/store/modules/dict'
import { getDicts } from '@/api/system/dict/data'
import {
  ref,
  toRefs
} from "vue"
/**
 * 获取字典数据
 */
export function useDict(...args) {
  const res = ref({});
  return (() => {
    args.forEach((dictType, index) => {
      res.value[dictType] = [];
      // const dicts = useDictStore().getDict(dictType);
      // if (dicts) {
      //   res.value[dictType] = dicts;
      // } else {
      //   getDicts(dictType).then(resp => {
      //     res.value[dictType] = resp.data.map(p => ({ label: p.dictLabel, value: p.dictValue, elTagType: p.listClass, elTagClass: p.cssClass }))
      //     useDictStore().setDict(dictType, res.value[dictType]);
      //   })
      // }
      getDicts(dictType).then(resp => {
        console.log('字典返回',resp)
        res.value[dictType] = resp.data.map(p => ({ text: p.dictLabel, value: p.dictValue, elTagType: p.listClass, elTagClass: p.cssClass }))
        // useDictStore().setDict(dictType, res.value[dictType]);
      })
    })
    return toRefs(res.value);
  })()
}


export async function useDictSync(...args) {
    const res = {}
    // for遍历参数args
    for (const dictType of args) {
        res[dictType] = [];
        let resp = await getDicts(dictType);
        console.log('字典数据', resp);
        res[dictType] = resp.data.map(p => ({
            text: p.dictLabel,
            value: p.dictValue,
            elTagType: p.listClass,
            elTagClass: p.cssClass
        }));
    }
    console.log('同步字典数据', res)
    return res;
}