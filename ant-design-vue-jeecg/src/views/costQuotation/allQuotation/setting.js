// 文件列表表格列定义
export const fileListColumns = [
  {
    title: '序号',
    dataIndex: 'index',
    key: 'index',
    width: 50,
    customRender: (text, record, index) => `${index + 1}`
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    align: 'center',
    width: 180
  },
  {
    title: '文件名',
    dataIndex: 'name',
    align: 'center'
  }
]
// 表头
export const columnsDefalut = [
  {
    title: '#',
    dataIndex: '',
    key: 'rowIndex',
    width: 60,
    align: 'center',
    customRender: function(t, r, index) {
      return parseInt(index) + 1
    }
  },
  {
    title: '单号',
    align: 'center',
    dataIndex: 'id'
  },
  {
    title: '强瑞编码',
    align: 'center',
    dataIndex: 'qrbm',
    scopedSlots: { customRender: 'qrbm' }
  },
  {
    title: '状态',
    align: 'center',
    dataIndex: 'state_dictText'
  },
  {
    title: '创建时间',
    align: 'center',
    dataIndex: 'createTime'
  },
  {
    title: '客户信息',
    align: 'center',
    dataIndex: 'kh_dictText'
  },
  // {
  //   title: '已审核报价数量',
  //   align: 'center',
  //   dataIndex: 'ybjNum',
  // },
  // {
  //   title: '零件数量',
  //   align: 'center',
  //   dataIndex: 'ljNum',
  // },
  // {
  //   title: '总费用',
  //   align: 'center',
  //   dataIndex: 'fyTotal',
  // },
  {
    title: '总数量',
    align: 'center',
    dataIndex: 'totalNum',
    width: 150
  },
  {
    title: '识别进度',
    align: 'center',
    dataIndex: 'sbProgress',
    width: 150,
    scopedSlots: { customRender: 'sbProgress' }
  },
  {
    title: '报价进度',
    align: 'center',
    dataIndex: 'progress',
    width: 150,
    scopedSlots: { customRender: 'progress' }
  },
  {
    title: '操作',
    dataIndex: 'action',
    align: 'center',
    fixed: 'right',
    width: 147,
    scopedSlots: { customRender: 'action' }
  }
]
// leftColumns
export const leftColumns = [
  {
    title: '#',
    dataIndex: '',
    key: 'rowIndex',
    width: 60,
    align: 'center',
    customRender: function(t, r, index) {
      return parseInt(index) + 1
    }
  },
  {
    title: '单号',
    align: 'center',
    dataIndex: 'id'
  }
]
