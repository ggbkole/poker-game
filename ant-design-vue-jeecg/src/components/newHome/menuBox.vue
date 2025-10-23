<template>
  <div :class="{
    'menuBox': true,
    'menuBox2': routerPath === '/newHomes/liveQuotation/index',
  }">
    <div class="menuList">
      <h3>{{ title }}</h3>
      <div class="menuAll">
        <a-menu style="width: 100%" :inlineIndent="50" :open-keys.sync="openKeys" :selectedKeys="selectedKeys"
          mode="inline" @click="handleClick">
          <a-sub-menu v-for="item in menuArr" :key="item.id" :disabled="true">
            <template slot="title">
              <span style="font-size: 16px;color: #000;">
                <a-icon v-show="item.icon" :type="item.icon" style="font-size: 17px;" />
                {{ item.title }}
              </span>
            </template>
            <template v-if="item.children && item.children.length > 0">
              <a-menu-item v-for="subItem in item.children" :key="subItem.id" :href="subItem.url">
                <span style="font-size: 16px;">
                  {{ subItem.title }}
                </span>
              </a-menu-item>
            </template>

          </a-sub-menu>
        </a-menu>
      </div>
    </div>
    <div class="contBox">
      <router-view></router-view>
    </div>
  </div>
</template>

<script>
// import { navBar, NavTitle, Footer } from '@/components/newHome'
export default {
  components: {
  },
  data () {
    return {
      menuArr: [],
      selectedKeys: [],
      openKeys: [],
      title: '',
      routerPath: '',
      menuObj: {
        myOrder: {
          title: '我的订单',
          menu: [
            {
              title: '业务操作',
              icon: 'menu',
              id: '1',
              children: [
                { title: '报价', url: '/newHomes/myOrder/bj', id: '1-1' },
                { title: '直接订购', url: '/newHomes/myOrder/submit', id: '1-2' },
              ]
            },
            {
              title: '业务记录',
              icon: 'profile',
              id: '2',
              children: [
                { title: '报价记录', url: '/newHomes/myOrder/bjList', id: '2-1' },
                { title: '订购记录', url: '/newHomes/myOrder/submitList', id: '2-2' }
              ]
            }
          ],
        },
        PersonalCenter: {
          title: '用户中心',
          menu: [
            {
              title: '会员信息',
              icon: 'menu',
              id: '3',
              children: [
                { title: '个人资料', url: '/newHomes/PersonalCenter/index', id: '3-1' },
                { title: '修改密码', url: '/newHomes/PersonalCenter/EditPwd', id: '3-2' },
                { title: '收货地址', url: '/newHomes/PersonalCenter/addree', id: '3-3' },
                { title: '发票信息', url: '/newHomes/PersonalCenter/InvoiceInfo', id: '3-4' },
              ]
            },
          ],
        },
        liveQuotation: {
          title: '实时报价',
          menu: [
            {
              title: '报价信息',
              icon: 'menu',
              id: '4',
              children: [
                { title: 'CNC全部报价', url: '/newHomes/liveQuotation/index', id: '4-1' },
              ]
            },
          ],
        }
      },
    }
  },

  watch: {
    $route: {
      handler: function (to, from) {
        console.log('menuBox路由变化了:', to, from);
        // 可以在这里访问路由编号，例如 to.params.id 或 to.query.id
        console.log('menuBox路由名称:', to.name);
        console.log('menuBox路由路径:', to.path);
        console.log('menuBox路由参数:', to.params);
        console.log('menuBox查询参数:', to.query);
        this.routerPath = to.path
        this.title = ''
        this.menuArr = []
        for (let key in this.menuObj) {
          if (to.path.indexOf(key) !== -1) {
            this.menuArr = this.menuObj[key].menu
            this.title = this.menuObj[key].title
          }
        }
        this.openKeys = this.menuArr.map(item => item.id)
        this.menuArr.forEach(item => {
          if (item.children && item.children.length > 0) {
            item.children.forEach(subItem => {
              if (to.path.indexOf(subItem.url) !== -1) {
                this.selectedKeys = [subItem.id]
              }
            })
          }
        })

      },
      immediate: true // 立即执行一次，这样在组件挂载时也能获取当前路由信息
    }
  },
  methods: {
    handleClick (e) {
      console.log('click', e);
      this.menuArr.forEach(item => {
        // 递归遍历菜单，找到匹配的路由并跳转
        this.menuTraverse(item, e.key)
      })
    },
    // 递归遍历菜单，找到匹配的路由并跳转
    menuTraverse (item, key) {
      if (item.id === key) {
        this.$router.push({ path: item.url })
        return
      }
      if (item.children && item.children.length > 0) {
        item.children.forEach(subItem => {
          this.menuTraverse(subItem, key)
        })
      }
    },

  },
}
</script>

<style scoped>
p,
h3 {
  margin: 0;
}

::v-deep .ant-menu-submenu-arrow {
  display: none !important;
}

::v-deep .ant-menu-submenu-disabled>.ant-menu-submenu-title {
  cursor: default !important;
}

::v-deep .ant-menu-item-disabled,
.ant-menu-submenu-disabled {
  cursor: default !important;
}

.menuBox {
  display: flex;
  padding: 20px 5% 20px 20%;
  background: radial-gradient(circle at 80% 20%, rgba(120, 160, 255, 0.12), transparent 30%),
    linear-gradient(321deg, #dbe9fd, #fff);
  min-height: 50vh;
}

.menuBox2 {
  padding: 20px 5% 20px 5%;

}

.menuList {
  width: 250px;
  border-radius: 20px;
  background: #ffffff;
  margin-right: 10px;
  height: 80%;
  padding-bottom: 50px;
}

.menuList h3 {
  line-height: 70px;
  border-radius: 20px 20px 0 0;
  background: #4280ff;
  color: #fff;
  text-align: center;
  font-size: 22px;
}

.menuAll {
  height: calc(100% - 70px);
  min-height: 500px;
}

.contBox {
  width: calc(100% - 250px - 10px);
  border-radius: 20px;
}
</style>
