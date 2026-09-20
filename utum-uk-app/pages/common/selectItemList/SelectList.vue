<template>
  <view>
    <uni-search-bar @input="queryByParam" radius="5" placeholder="输入名称进行搜索" cancelButton="always"/>
    <view class="bore-none" v-if="filterItemList.length === 0">
      <view class="bore-none-text">
        暂无数据~
      </view>
    </view>
    <uni-list-item :clickable="true" @click="choseValue(item.value)" v-for="(item,index) in filterItemList"
                   :title="item.label"/>
  </view>
</template>

<script>

export default {
  /*
  uk-choseValue ： 公用页面 参数选择页

  页面传参
    id ： 查询字典参数
  组件参数：
    itemList 选择列表参数

  组件方法：
    getDict(code)  获得字典数据
    choseValue(item) 选择返回数据

    依赖：request中 getSysDict方法
   */
  options: {
    styleIsolation: 'shared'
  },
  data() {
    return {
      itemList: [],
      filterItemList: [],
    }
  },
  onLoad(option) {
    console.log(option, 'sssssssssssssssssssssssssssssssssssssss');
    if (option.selectValue) {
      let list = JSON.parse(option.selectValue)

      for (let i = 0; i < list.length; i++) {
        this.itemList.push({
          value: list[i].value,
          label: list[i].text,
        })
        this.filterItemList.push({
          value: list[i].value,
          label: list[i].text,
        })
      }
    }

    /*    if (option.id) {

          console.log(option.id);
          const id = option.id;
          this.getDict(id);
        }*/


  },
  methods: {
    /*    async getDict(code) {
          var _this = this;

          console.log(code)


          /!**
           * 字典操作不联网
           *!/
              // let res =    await API.dictionary.options({type:code})

          let dicList = Utils.storageUtils.dicGet(code)
          this.itemList = dicList
          console.log(dicList, '结果');
        },*/
    choseValue(value) {

      const eventChannel = this.getOpenerEventChannel();

      eventChannel.emit("someEvent", {
        data: value
      })
      uni.navigateBack({
        delta: 1
      })
    }, queryByParam(e) {
      this.filterItemList = this.itemList.filter(item => {
        return item.label.toLowerCase().indexOf(e.toLowerCase()) !== -1;
      })

    }
  }
}
</script>

<style>
</style>
