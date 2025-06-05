<template>
    <div>
        <a-input-search style="margin-bottom: 8px" placeholder="输入用户名" v-model="searchValue" @change="onSearchChange" />

        <a-tree :expanded-keys="expandedKeys" :auto-expand-parent="autoExpandParent" :tree-data="gData"
            :checkedKeys="checkedKeys" :multiple="multiple"
            :replaceFields="{ children: 'children', title: 'name', key: 'id' }" @expand="onExpand" @select="getTab">
            <template slot="title" slot-scope="{ name }">
                <span v-if="name.indexOf(searchValue) > -1">
                    {{ name.substr(0, name.indexOf(searchValue)) }}
                    <span style="color: #f50">{{ searchValue }}</span>
                    {{ name.substr(name.indexOf(searchValue) + searchValue.length) }}
                </span>
                <span v-else>{{ name }}</span>
            </template>
        </a-tree>
    </div>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import { SuperQuery } from '@/utils/superQueryUtil'

export default {
    data() {
        return {
            searchValue: '',
            autoExpandParent: true,
            expandedKeys: [],
            // 选中节点
            checkedKeys: [],
            gData: [],
            // 多选
            multiple: false,
            url: {
                list: '/sys/user/list'
            }
        };
    },
    created() {
        this.getUseList()
    },
    methods: {
        getUseList() {
            httpAction(this.url.list + `?mark=outside&pageSize=999999`, '', 'get').then((res) => {
                if (res.success) {
                    this.gData = res.result.records.map(item => {
                        return {
                            name: item.username,
                            ...item,
                            children: []
                        }
                    })
                }
            })
        },
        onSearchChange(e) {
            const value = e.target.value;
            if (value === null || value === undefined || value.trim() === '') {
                return;
            }
            // 找到匹配的元素主键
            let expandedKeys = this.dataList.filter(item => {
                return item.name.includes(value);
            }).map(item => item.id);

            Object.assign(this, {
                expandedKeys,
                searchValue: value,
                autoExpandParent: true,
            });
        },
        onExpand(expandedKeys) {
            this.expandedKeys = expandedKeys;
            this.autoExpandParent = false;
        },
        getTab(ids, e) {
            this.checkedKeys = ids;
            if (!this.multiple) {
                let tempId = this.checkedKeys[0];
                let data = this.gData.filter(item => item.id == tempId);
                this.$emit("myChange", data[0]);
            } else {

            }
        },
    },
};
</script>