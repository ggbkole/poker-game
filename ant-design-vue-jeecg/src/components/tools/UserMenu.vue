<template>
  <div class="user-wrapper" :class="theme">
    <span class="action" @click="getQueryCf">
      <!-- <a class="logout_title" href="javascript:;" @click="jump">
        <a-icon type="swap"/>
        <span v-if="isDesktop()">&nbsp;切换至地图</span>
      </a> -->
      <div>
        <a-popover v-model="visible" placement="bottomRight" trigger="click" v-if="true" :destroyInactivePanel="true">
          <template slot="content">
            <div style="overflow-y: scroll; width: 450px; height: 400px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15)">
              <p
                style="cursor: pointer"
                class="pstyle"
                v-for="(i, key) in dataList"
                :key="i.szh + key"
                @click="copyText(i.szh + '-' + i.title)"
              >
                <span>
                  <span @click.stop="copyText(i.szh)">{{ i.szh }}</span> -
                  <span @click.stop="copyText(i.title)">{{ i.title }}</span>
                </span>
                <span style="display: flex; align-items: center; gap: 8px">
                  <!-- ({{ i.count }}) -->
                  <a-badge :count="i.count" />
                  <!-- <a href="javascript:;" style="margin-left: 2px" @click="judetails(item.label, i)">跳转</a> -->
                  <a href="javascript:;" style="margin-left: 2px" @click="judetails('', i)">跳转</a>
                </span>
              </p>
              <!-- v-model="activeKey"  -->
              <!-- accordion -->
              <a-collapse v-if="false">
                <a-collapse-panel :header="item.label" v-for="(item, index) in dataList" :key="index">
                  <!-- + ` (${item.value.length})` -->
                  <!-- <span slot="extra">{{ item.value.length }}</span> -->
                  <a-badge slot="extra" :count="item.value.length"> </a-badge>

                  <p
                    style="cursor: pointer"
                    class="pstyle"
                    v-for="(i, key) in item.value"
                    :key="i.szh + key"
                    @click="copyText(i.szh + '-' + i.title)"
                  >
                    <span>
                      <span @click.stop="copyText(i.szh)">{{ i.szh }}</span> -
                      <span @click.stop="copyText(i.title)">{{ i.title }}</span>
                    </span>
                    <span>
                      ({{ i.count }})
                      <a href="javascript:;" style="margin-left: 2px" @click="judetails(item.label, i)">跳转</a>
                    </span>
                  </p>
                </a-collapse-panel>
              </a-collapse>
            </div>
            <!-- <p v-for="(item, index) in dataList" :key="index">{{ item.label }}</p> -->
          </template>
          <template slot="title">
            <div style="display: flex; justify-content: space-between">
              <span>重复的列表数据</span>
              <a-icon @click="hide" type="close-circle" />
              <!-- <span @click="hide">关闭</span> -->
            </div>
          </template>
          <a-badge :count="total">
            <a-icon :style="{ fontSize: '20px' }" type="exception" />
          </a-badge>
        </a-popover>
      </div>
    </span>

    <!-- update_begin author:zhaoxin date:20191129 for: 做头部菜单栏导航 -->
    <!-- update-begin author:sunjianlei date:20191@20 for: 解决全局样式冲突的问题 -->
    <!-- <span class="action" @click="showClick">
      <a-icon type="search"></a-icon>
    </span> -->
    <!-- update-begin author:sunjianlei date:20200219 for: 菜单搜索改为动态组件，在手机端呈现出弹出框 -->
    <!-- <component :is="searchMenuComp" v-show="searchMenuVisible || isMobile()" class="borders" :visible="searchMenuVisible" title="搜索菜单" :footer="null" @cancel="searchMenuVisible=false">
      <a-select
        class="search-input"
        showSearch
        :showArrow="false"
        placeholder="搜索菜单"
        optionFilterProp="children"
        :filterOption="filterOption"
        :open="isMobile()?true:null"
        :getPopupContainer="(node) => node.parentNode"
        :style="isMobile()?{width: '100%',marginBottom:'50px'}:{}"
        @change="searchMethods"
        @blur="hiddenClick"
      >
        <a-select-option v-for="(site,index) in searchMenuOptions" :key="index" :value="site.id">{{site.meta.title}}</a-select-option>
      </a-select>
    </component> -->
    <!-- update-end author:sunjianlei date:20200219 for: 菜单搜索改为动态组件，在手机端呈现出弹出框 -->
    <!-- update-end author:sunjianlei date:20191220 for: 解决全局样式冲突的问题 -->
    <!-- update_end  author:zhaoxin date:20191129 for: 做头部菜单栏导航 -->
    <!-- <span class="action">
      <a class="logout_title" target="_blank" href="http://doc.jeecg.com">
        <a-icon type="question-circle-o"></a-icon>
      </a>
    </span> -->
    <header-notice class="action" />
    <a-dropdown>
      <span class="action action-full ant-dropdown-link user-dropdown-menu">
        <!-- <a-avatar class="avatar" size="small" :src="getAvatar()"/> -->
        <span v-if="isDesktop()">欢迎您，{{ nickname() }}</span>
      </span>
      <a-menu slot="overlay" class="user-dropdown-menu-wrapper">
        <!-- <a-menu-item key="0">
          <router-link :to="{ name: 'account-center' }">
            <a-icon type="user"/>
            <span>个人中心</span>
          </router-link>
        </a-menu-item>
        <a-menu-item key="1">
          <router-link :to="{ name: 'account-settings-base' }">
            <a-icon type="setting"/>
            <span>账户设置</span>
          </router-link>
        </a-menu-item>
        <a-menu-item key="3"  @click="systemSetting">
           <a-icon type="tool"/>
           <span>系统设置</span>
        </a-menu-item> -->
        <a-menu-item key="4" @click="updatePassword">
          <a-icon type="setting" />
          <span>密码修改</span>
        </a-menu-item>
        <a-menu-item key="5" @click="updateCurrentDepart">
          <a-icon type="cluster" />
          <span>切换部门</span>
        </a-menu-item>
        <a-menu-item key="6" @click="clearCache">
          <a-icon type="sync" />
          <span>清理缓存</span>
        </a-menu-item>
        <!-- <a-menu-item key="2" disabled>
          <a-icon type="setting"/>
          <span>测试</span>
        </a-menu-item>
        <a-menu-divider/>
        <a-menu-item key="3">
          <a href="javascript:;" @click="handleLogout">
            <a-icon type="logout"/>
            <span>退出登录</span>
          </a>
        </a-menu-item>-->
      </a-menu>
    </a-dropdown>
    <span class="action">
      <a class="logout_title" href="javascript:;" @click="handleLogout">
        <a-icon type="logout" />
        <span v-if="isDesktop()">&nbsp;退出登录</span>
      </a>
    </span>
    <user-password ref="userPassword"></user-password>
    <depart-select ref="departSelect" :closable="true" title="部门切换"></depart-select>
    <setting-drawer ref="settingDrawer" :closable="true" title="系统设置"></setting-drawer>

    <!-- 全体预览 -->
    <AllPreview :visible="pdfIsShow" :url-arr="pdfList" @close="pdfIsOn"></AllPreview>

    <!-- 错误弹框 -->
    <Exportimporterror></Exportimporterror>
  </div>
</template>

<script>
import HeaderNotice from './HeaderNotice'
import UserPassword from './UserPassword'
import SettingDrawer from '@/components/setting/SettingDrawer'
import DepartSelect from './DepartSelect'
import { mapActions, mapGetters, mapState } from 'vuex'
import { mixinDevice } from '@/utils/mixin.js'
import { getFileAccessHttpUrl, getAction } from '@/api/manage'
import Vue from 'vue'
import { UI_CACHE_DB_DICT_DATA } from '@/store/mutation-types'
import AllPreview from '@/components/common/AllPreview'
import Exportimporterror from '@/components/common/Exportimporterror'
import { postAction } from '../../api/manage'

export default {
  name: 'UserMenu',
  mixins: [mixinDevice],
  data() {
    return {
      // update-begin author:sunjianlei date:20200219 for: 头部菜单搜索规范命名 --------------
      searchMenuOptions: [],
      searchMenuComp: 'span',
      searchMenuVisible: false,
      // update-begin author:sunjianlei date:20200219 for: 头部菜单搜索规范命名 --------------
      dataList: [],
      activeKey: '',
      visible: false,
    }
  },
  components: {
    HeaderNotice,
    UserPassword,
    DepartSelect,
    AllPreview,
    Exportimporterror,
    SettingDrawer,
  },
  props: {
    theme: {
      type: String,
      required: false,
      default: 'dark',
    },
  },
  /* update_begin author:zhaoxin date:20191129 for: 做头部菜单栏导航*/
  created() {
    let lists = []
    this.searchMenus(lists, this.permissionMenuList)
    this.searchMenuOptions = [...lists]
    this.getQueryCf()
  },
  mounted() {
    //如果是单点登录模式
    if (process.env.VUE_APP_SSO == 'true') {
      let depart = this.userInfo().orgCode
      if (!depart) {
        this.updateCurrentDepart()
      }
    }
  },
  computed: {
    ...mapState({
      // 后台菜单
      permissionMenuList: (state) => state.user.permissionList,
      // 全局附件预览
      pdfIsShow: (state) => state.AllPreviewX.pdfIsShow,
      pdfList: (state) => state.AllPreviewX.pdfList,
    }),
    total() {
      if (this.dataList.length > 0) {
        // const arr = this.dataList.map((item) => item.value).flat()
        return this.dataList.length
      } else {
        return 0
      }
    },
  },
  /* update_end author:zhaoxin date:20191129 for: 做头部菜单栏导航*/
  watch: {
    // update-begin author:sunjianlei date:20200219 for: 菜单搜索改为动态组件，在手机端呈现出弹出框
    device: {
      immediate: true,
      handler() {
        this.searchMenuVisible = false
        this.searchMenuComp = this.isMobile() ? 'a-modal' : 'span'
      },
    },
    // update-end author:sunjianlei date:20200219 for: 菜单搜索改为动态组件，在手机端呈现出弹出框
  },
  methods: {
    judetails(label, i) {
      console.log(label, i)
      const params = {
        // id: itemInfo.id,
        szh: i.szh,
        title: i.title,
        disableRequest: true,
      }
      console.log('params', params)
      this.$router.push({ path: `/costQuotation/searchQuotation/searchQuotationList`, params })
      // this.$router.push({ name: `costQuotation-searchQuotation-searchQuotationList`, params })
      this.$nextTick(() => {
        setTimeout(() => {
          this.$bus.$emit('cfhandle', params)
        }, 300)
      })
      return
      getAction('/ZtKhBj/ztKhBj/list', { id: label }).then((res) => {
        if (res.code === 200) {
          const { records } = res.result
          if (records.length) {
            const itemInfo = records[0]
            // console.log('itemInfo-----------', this.itemInfo)
            window.localStorage.setItem('itemInfo', JSON.stringify(itemInfo))
            // this.$router.push({ name: `QuotationDetails?szh=${i.szh}&title=${i.title}`, params: { id: itemInfo.id } })
            const params = {
              id: itemInfo.id,
              szh: i.szh,
              title: i.title,
              disableRequest: true,
            }
            console.log('params', params)
            this.$router.push({ name: `QuotationDetails`, params })
            this.$nextTick(() => {
              setTimeout(() => {
                this.$bus.$emit('cfhandle', params)
              }, 300)
            })
          }
        }
      })
    },
    hide() {
      console.log(111)
      this.visible = false
    },
    getQueryCf() {
      postAction('/ZtKhBj/ztLjbj/queryCf', {}).then((res) => {
        if (res.success) {
          console.log('1111', res.result)
          if (res.result) {
            const list = Object.keys(res.result).map((key) => {
              return {
                label: key,
                value: res.result[key],
              }
            })
            if (list.length) {
              // const arr = this.countDuplicates([
              //   {
              //     label: '20250902171426352765',
              //     value: [
              //       {
              //         szh: '1H00994728-1',
              //         main_id: '20250902171426352765',
              //         title: '56前挡固定块',
              //       },
              //       {
              //         szh: '1H00994728-1',
              //         main_id: '20250902171426352765',
              //         title: '56前挡固定块',
              //       },
              //       {
              //         szh: '297180858113-3',
              //         main_id: '20250902171426352765',
              //         title: '固定块A',
              //       },
              //       {
              //         szh: '297180858113-3',
              //         main_id: '20250902171426352765',
              //         title: '固定块A',
              //       },
              //     ],
              //   },
              //   {
              //     label: '20250917141153777000',
              //     value: [
              //       {
              //         szh: '1H00994728-16',
              //         main_id: '20250902171426352765',
              //         title: '56前挡固定块',
              //       },
              //       {
              //         szh: '1H00994728-16',
              //         main_id: '20250902171426352765',
              //         title: '56前挡固定块',
              //       },
              //       {
              //         szh: '297180858113-32',
              //         main_id: '20250902171426352765',
              //         title: '固定块A',
              //       },
              //       {
              //         szh: '297180858113-32',
              //         main_id: '20250902171426352765',
              //         title: '固定块A',
              //       },
              //     ],
              //   },
              // ])
              const arr = this.countDuplicates2(list)
              console.log('arr', arr)
              this.dataList = arr
              console.log('this.dataList', this.dataList)
              // if (this.datalist) console.log('dataList', this.dataList)
              // console.log('dataList', JSON.stringify(this.dataList))
            } else {
              this.dataList = []
            }
          }
          // this.$store.commit('queryCf', res.result)
        }
      })
    },
    countDuplicates(data) {
      const result = {}
      data.forEach((item) => {
        const label = item.label
        const valueCounts = {}
        item.value.forEach((v) => {
          const key = `${v.szh}|${v.title}` // 使用 szh 和 title 组合作为唯一键
          if (valueCounts[key]) {
            valueCounts[key].count++
          } else {
            valueCounts[key] = {
              szh: v.szh,
              title: v.title,
              count: 1,
            }
          }
        })
        result[label] = Object.values(valueCounts)
      })
      if (result) {
        return Object.keys(result).map((key) => {
          return {
            label: key,
            value: result[key],
          }
        })
      } else {
        return []
      }
    },
    countDuplicates2(data) {
      const counts = new Map()
      // 遍历外部数组
      for (const item of data) {
        // 检查 item.value 是否存在且为数组
        if (Array.isArray(item.value)) {
          // 遍历内部 value 数组
          for (const subItem of item.value) {
            // 确保 szh 和 title 字段存在
            if (subItem.szh && subItem.title) {
              // 创建一个唯一的 key，使用 | 分隔 szh 和 title
              const key = `${subItem.szh}|${subItem.title}`

              // 如果 key 已经在 Map 中，增加其计数，否则初始化为 1
              counts.set(key, (counts.get(key) || 0) + 1)
            }
          }
        }
      }
      // 将 Map 转换为一个更易读的数组对象格式
      const result = []
      for (const [key, count] of counts.entries()) {
        const [szh, title] = key.split('|')
        result.push({
          szh,
          title,
          count,
        })
      }

      return result
    },
    pdfIsOn() {
      let obj = {
        show: false,
        list: [],
      }
      this.$store.commit('pdfIsOn', obj)
    },

    jump() {
      let data = JSON.parse(localStorage.getItem('pro__Access-Token'))
      let token = data.value
      let info = {
        Token: token,
        type: 'pc',
        'Tenant-Id': '',
        parameter: '',
        // 第三方信息
        tripartiteInfo: {
          Token: '',
          type: '',
          'Tenant-Id': '',
        },
      }
      let mapUrl = window._CONFIG['blmap_base'] + encodeURIComponent(JSON.stringify(info))
      window.open(mapUrl, 'mapSystem')
    },
    /* update_begin author:zhaoxin date:20191129 for: 做头部菜单栏导航*/
    showClick() {
      this.searchMenuVisible = true
    },
    hiddenClick() {
      this.shows = false
    },
    /* update_end author:zhaoxin date:20191129 for: 做头部菜单栏导航*/
    ...mapActions(['Logout']),
    ...mapGetters(['nickname', 'avatar', 'userInfo']),
    getAvatar() {
      return getFileAccessHttpUrl(this.avatar())
    },
    handleLogout() {
      const that = this

      this.$confirm({
        title: '提示',
        content: '真的要注销登录吗 ?',
        onOk() {
          return that
            .Logout({})
            .then(() => {
              // update-begin author:scott date:20211223 for:【JTC-198】退出登录体验不好
              //that.$router.push({ path: '/user/login' });
              window.location.reload()
              // update-end author:scott date:20211223 for:【JTC-198】退出登录体验不好
            })
            .catch((err) => {
              that.$message.error({
                title: '错误',
                description: err.message,
              })
            })
        },
        onCancel() {},
      })
    },
    updatePassword() {
      let username = this.userInfo().username
      this.$refs.userPassword.show(username)
    },
    updateCurrentDepart() {
      this.$refs.departSelect.show()
    },
    systemSetting() {
      this.$refs.settingDrawer.showDrawer()
    },
    /* update_begin author:zhaoxin date:20191129 for: 做头部菜单栏导航*/
    searchMenus(arr, menus) {
      for (let i of menus) {
        if (!i.hidden && 'layouts/RouteView' !== i.component) {
          arr.push(i)
        }
        if (i.children && i.children.length > 0) {
          this.searchMenus(arr, i.children)
        }
      }
    },
    filterOption(input, option) {
      return option.componentOptions.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
    },
    // update_begin author:sunjianlei date:20191230 for: 解决外部链接打开失败的问题
    searchMethods(value) {
      let route = this.searchMenuOptions.filter((item) => item.id === value)[0]
      //update-begin-author:sunjianlei date:20220111 for: 【JTC-702】【菜单搜索】菜单搜索里点击跳转的菜单，无法将Token信息传递过去
      if (route.component.includes('layouts/IframePageView')) {
        this.$router.push(route)
      } else {
        this.$router.push({ path: route.path })
      }
      //update-end-author:sunjianlei date:20220111 for: 【JTC-702】【菜单搜索】菜单搜索里点击跳转的菜单，无法将Token信息传递过去
      this.searchMenuVisible = false
    },
    // update_end author:sunjianlei date:20191230 for: 解决外部链接打开失败的问题
    /*update_end author:zhaoxin date:20191129 for: 做头部菜单栏导航*/
    /*update_begin author:liushaoqian date:20200507 for: 刷新缓存*/
    clearCache() {
      getAction('sys/dict/refleshCache')
        .then((res) => {
          if (res.success) {
            //重新加载缓存
            getAction('sys/dict/queryAllDictItems').then((res) => {
              if (res.success) {
                Vue.ls.remove(UI_CACHE_DB_DICT_DATA)
                Vue.ls.set(UI_CACHE_DB_DICT_DATA, res.result, 7 * 24 * 60 * 60 * 1000)
              }
            })
            this.$message.success('刷新缓存完成！')
          }
        })
        .catch((e) => {
          this.$message.warn('刷新缓存失败！')
          console.log('刷新失败', e)
        })
    },
    /*update_end author:liushaoqian date:20200507 for: 刷新缓存*/
    // 拷贝文本
    async copyText(text) {
      try {
        await navigator.clipboard.writeText(text)
      } catch (err) {
        // console.error('复制失败: ', err)
        this.fallbackCopy(text)
      }
    },
    fallbackCopy(text) {
      // 兼容方案：创建隐藏 textarea 手动执行 execCommand
      const textarea = document.createElement('textarea')
      textarea.value = text
      textarea.style.position = 'fixed'
      textarea.style.opacity = '0'
      document.body.appendChild(textarea)
      textarea.focus()
      textarea.select()
      try {
        const ok = document.execCommand('copy')
        console.log(ok ? '已复制到剪贴板' : '复制失败，请手动复制')
      } catch (e) {
        console.log('复制失败，请手动复制')
      }
      document.body.removeChild(textarea)
    },
  },
}
</script>

<style lang="less" scoped>
/* update_begin author:zhaoxin date:20191129 for: 让搜索框颜色能随主题颜色变换*/
/* update-begin author:sunjianlei date:20191220 for: 解决全局样式冲突问题 */
.user-wrapper .search-input {
  width: 180px;
  color: inherit;

  /deep/ .ant-select-selection {
    background-color: inherit;
    border: 0;
    border-bottom: 1px solid white;
    &__placeholder,
    &__field__placeholder {
      color: inherit;
    }
  }
}
/* update-end author:sunjianlei date:20191220 for: 解决全局样式冲突问题 */
/* update_end author:zhaoxin date:20191129 for: 让搜索框颜色能随主题颜色变换*/
</style>

<style scoped>
.logout_title {
  color: inherit;
  text-decoration: none;
}
.pstyle {
  cursor: pointer;
  border-radius: 5px;
  padding: 5px 20px;
  margin-bottom: 5px;
  display: flex;
  justify-content: space-between;
  border-bottom: 1px solid #00000030;
}
.pstyle:hover {
  background: #00000030;
}
</style>
