const columnsAll = {
    'fb': {
        columns: [
            {
                title: '#',
                dataIndex: '',
                key: 'rowIndex',
                width: 60,
                align: 'center',
                customRender: function (t, r, index) {
                    return parseInt(index) + 1
                },
            },
            {
                title: '订单号',
                align: 'center',
                dataIndex: 'orderNum',
            },
            {
                title: '状态',
                align: 'center',
                dataIndex: 'state_dictText',
                // dataIndex: 'state',
            },
            {
                title: '接单供应商',
                align: 'center',
                dataIndex: 'gysId_dictText',
                width: 500,
                scopedSlots: { customRender: 'gysId_dictText' },
            },
            {
                title: '交付时间',
                align: 'center',
                dataIndex: 'jfTime',
                customRender: function (text) {
                    return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
                },
            },
            {
                title: '备注',
                align: 'center',
                dataIndex: 'bz',
            },
            {
                title: '审核备注',
                dataIndex: 'shList',
                key: 'shList',
                align: 'center',
                scopedSlots: { customRender: 'shList' },
            },
            {
                title: '操作',
                dataIndex: 'action',
                align: 'center',
                // fixed: 'right',
                width: 147,
                scopedSlots: { customRender: 'action' },
            },
        ],
        innerColumns: [
            {
                title: '#',
                dataIndex: '',
                key: 'rowIndex',
                width: 60,
                align: 'center',
                customRender: function (t, r, index) {
                    return parseInt(index) + 1
                },
            },
            {
                title: '零件信息',
                dataIndex: 'product',
                key: 'product',
                width: 270,
                scopedSlots: { customRender: 'product' },
            },
            {
                title: '单价',
                dataIndex: 'price',
                key: 'price',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'price' },
            },
            {
                title: '数量',
                dataIndex: 'quantity',
                key: 'quantity',
                width: 150,
                align: 'center',
                scopedSlots: { customRender: 'quantity' },
            },
            {
                title: '小计',
                dataIndex: 'subtotal',
                key: 'subtotal',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'subtotal' },
            },
            {
                title: '备注',
                dataIndex: 'bz',
                key: 'bz',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'bz' },
            },
            {
                title: '交付记录',
                dataIndex: 'ztGoodsJfList',
                key: 'ztGoodsJfList',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'ztGoodsJfList' },
            },
        ]
    },
    'qrgys': {
        columns: [
            {
                title: '#',
                dataIndex: '',
                key: 'rowIndex',
                width: 60,
                align: 'center',
                customRender: function (t, r, index) {
                    return parseInt(index) + 1
                },
            },
            {
                title: '订单号',
                align: 'center',
                dataIndex: 'orderNum',
            },
            {
                title: '状态',
                align: 'center',
                dataIndex: 'state_dictText',
                // dataIndex: 'state',
            },
            {
                title: '接单供应商',
                align: 'center',
                dataIndex: 'gysId_dictText',
                width: 500,
                scopedSlots: { customRender: 'gysId_dictText' },
            },
            {
                title: '交付时间',
                align: 'center',
                dataIndex: 'jfTime',
                customRender: function (text) {
                    return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
                },
            },
            {
                title: '备注',
                align: 'center',
                dataIndex: 'bz',
            },
            {
                title: '审核备注',
                dataIndex: 'shList',
                key: 'shList',
                align: 'center',
                scopedSlots: { customRender: 'shList' },
            },
            {
                title: '操作',
                dataIndex: 'action',
                align: 'center',
                // fixed: 'right',
                width: 147,
                scopedSlots: { customRender: 'action' },
            },
        ],
        innerColumns: [
            {
                title: '#',
                dataIndex: '',
                key: 'rowIndex',
                width: 60,
                align: 'center',
                customRender: function (t, r, index) {
                    return parseInt(index) + 1
                },
            },
            {
                title: '零件信息',
                dataIndex: 'product',
                key: 'product',
                width: 270,
                scopedSlots: { customRender: 'product' },
            },
            {
                title: '单价',
                dataIndex: 'price',
                key: 'price',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'price' },
            },
            {
                title: '数量',
                dataIndex: 'quantity',
                key: 'quantity',
                width: 150,
                align: 'center',
                scopedSlots: { customRender: 'quantity' },
            },
            {
                title: '小计',
                dataIndex: 'subtotal',
                key: 'subtotal',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'subtotal' },
            },
            {
                title: '备注',
                dataIndex: 'bz',
                key: 'bz',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'bz' },
            },
            {
                title: '交付记录',
                dataIndex: 'ztGoodsJfList',
                key: 'ztGoodsJfList',
                width: 100,
                align: 'center',
                scopedSlots: { customRender: 'ztGoodsJfList' },
            },
        ]
    },

}
export default columnsAll