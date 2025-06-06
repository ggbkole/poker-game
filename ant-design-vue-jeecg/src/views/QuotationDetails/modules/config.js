export const columnsCopy = [
    // {
    //   title: '#',
    //   dataIndex: '',
    //   key: 'rowIndex',
    //   width: 60,
    //   align: 'center',
    //   customRender: function(t, r, index) {
    //     return parseInt(index) + 1
    //   }
    // },
    {
        title: '报价单id',
        align: 'center',
        dataIndex: 'zttlBjdId'
    },
    {
        title: '名称',
        align: 'center',
        dataIndex: 'mc'
    },
    {
        title: '编号',
        align: 'center',
        dataIndex: 'bh'
    },
    {
        title: '3D文件',
        align: 'center',
        dataIndex: 'threeDFile'
    },
    {
        title: '采购方',
        align: 'center',
        dataIndex: 'cgf'
    },
    {
        title: '体积（cm³）',
        align: 'center',
        dataIndex: 'tj'
    },
    {
        title: '表面积（cm²）',
        align: 'center',
        dataIndex: 'bmj'
    },
    {
        title: '尺寸（mm）',
        align: 'center',
        dataIndex: 'cc'
    },
    {
        title: '毛重（kg）',
        align: 'center',
        dataIndex: 'mz'
    },
    {
        title: '净重（kg）',
        align: 'center',
        dataIndex: 'jz'
    },
    {
        title: '材料',
        align: 'center',
        dataIndex: 'cl'
    },
    {
        title: '表面处理',
        align: 'center',
        dataIndex: 'bmcl'
    },
    {
        title: '热处理',
        align: 'center',
        dataIndex: 'rcl'
    },
    {
        title: '机床',
        align: 'center',
        dataIndex: 'jc'
    },
    {
        title: '精度',
        align: 'center',
        dataIndex: 'jdu'
    },
    {
        title: '表面粗糙度',
        align: 'center',
        dataIndex: 'bmccd'
    },
    {
        title: '备注要求',
        align: 'center',
        dataIndex: 'bzyq'
    },
    {
        title: '数量',
        align: 'center',
        dataIndex: 'sl'
    },
    {
        title: '单价',
        align: 'center',
        dataIndex: 'dj'
    },
    {
        title: '总价',
        align: 'center',
        dataIndex: 'zj'
    },
    {
        title: '时间',
        align: 'center',
        dataIndex: 'sj'
    },
    {
        title: '材料费（元）',
        align: 'center',
        dataIndex: 'clf'
    },
    {
        title: '表处费（元）',
        align: 'center',
        dataIndex: 'bcf'
    },
    {
        title: '热处费（元）',
        align: 'center',
        dataIndex: 'rcf'
    },
    {
        title: '机加费（元）',
        align: 'center',
        dataIndex: 'jjf'
    },
    {
        title: '人工费（元）',
        align: 'center',
        dataIndex: 'rgf'
    },
    {
        title: '其他费（元）',
        align: 'center',
        dataIndex: 'qtf'
    },
    {
        title: '折扣&调价费用（元）',
        align: 'center',
        dataIndex: 'zk'
    },
    {
        title: '管理费&利润（元）',
        align: 'center',
        dataIndex: 'glf'
    },
    {
        title: '材料费占比',
        align: 'center',
        dataIndex: 'clfzb'
    },
    {
        title: '表处费占比',
        align: 'center',
        dataIndex: 'bcfzb'
    },
    {
        title: '热处费占比',
        align: 'center',
        dataIndex: 'rcfzb'
    },
    {
        title: '机加费占比',
        align: 'center',
        dataIndex: 'jjfzb'
    },
    {
        title: '人工费占比',
        align: 'center',
        dataIndex: 'rgfzb'
    },
    {
        title: '其他费占比',
        align: 'center',
        dataIndex: 'qtfzb'
    },
    {
        title: '状态',
        align: 'center',
        dataIndex: 'zt'
    },
    {
        title: '进度',
        align: 'center',
        dataIndex: 'jd'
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

export const columns = [
    // {
    //   title: '#',
    //   dataIndex: '',
    //   key: 'rowIndex',
    //   width: 60,
    //   align: 'center',
    //   customRender: function(t, r, index) {
    //     return parseInt(index) + 1
    //   }
    // },
    {
        title: '状态',
        align: 'center',
        dataIndex: 'status',
        scopedSlots: { customRender: 'status' },
        width: 40,
    },
    {
        title: '文件',
        align: 'center',
        dataIndex: 'file',
        scopedSlots: { customRender: 'file' },
    },
    {
        title: '模型/图纸',
        align: 'center',
        dataIndex: 'bmclmc',
        scopedSlots: { customRender: 'imgSlot' }
    },
    {
        title: '加工要求',
        align: 'center',
        dataIndex: 'jgyq',
        scopedSlots: { customRender: 'jgyq' },
    },
    {
        title: '报价信息',
        align: 'center',
        dataIndex: 'bjxx',
        scopedSlots: { customRender: 'bjxx' },
    },
    {
        title: '费用（元）',
        align: 'center',
        dataIndex: 'fy',
        scopedSlots: { customRender: 'fy' },
    },
    {
        title: '占比（%）',
        dataIndex: 'zb',
        scopedSlots: { customRender: 'zb' },
    },

    // {
    //     title: '进度',
    //     align: 'center',
    //     dataIndex: 'progress',
    //     scopedSlots: { customRender: 'progress' }
    // },
    {
        title: '操作',
        dataIndex: 'action',
        align: 'center',
        fixed: 'right',
        width: 100,
        scopedSlots: { customRender: 'action' }
    }
]