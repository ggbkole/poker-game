<template>
  <a-card :bordered="false" style="min-height: 100%">
    <a-spin :spinning="spinning">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper" style="margin-bottom: 24px">
        <a-form layout="inline" @keyup.enter.native="searchQuery">
          <a-row :gutter="24" style="display: flex; gap: 10px; flex-wrap: wrap; align-items: center">
            <a-col :span="16" style="display: flex; gap: 1%; align-items: center">
              <a-radio-group button-style="solid" v-model="currantType" @change="handleChange">
                <a-radio-button :value="item.value" v-for="item in statusList" :key="item.value">
                  {{ item.title }}
                </a-radio-button>
              </a-radio-group>
              <span> 试制号</span>
              <a-input style="width: 150px" allow-clear v-model.trim="queryParam.szh" placeholder="试制号" />
              <span> 零件名称</span>
              <a-input
                style="width: 150px; margin: 0 10px"
                allow-clear
                v-model.trim="queryParam.title"
                placeholder="零件名称"
              />
              <span>文件名：</span>
              <j-input
                allow-clear
                style="width: 150px; margin-right: 10px"
                placeholder="文件名"
                v-model.trim="queryParam.name"
              ></j-input>
              <!-- <a-input
            allow-clear
            style="width: 150px; margin-right: 10px"
            placeholder="加工时长"
            v-model="jgTime1"
          ></a-input> -->

              <!-- <a-button type="primary" @click="searchQuery()" icon="search">查询</a-button> -->
            </a-col>
            <!-- <a-col :span="5"> -->
            <a-button type="primary" @click="searchQuery(1)" icon="search">查询</a-button>
            <a-button type="primary" @click="searchReset" icon="reload" style="margin: 0 8px">重置</a-button>
            <a-dropdown v-if="selectedRowKeys.length > 0">
              <template>
                <a-menu slot="overlay">
                  <!-- <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />批量删除</a-menu-item> -->
                  <a-menu-item key="1" v-if="username === whiteName" @click="batchRecognize(selectionRows)"
                    ><a-icon type="redo" />批量识别</a-menu-item
                  >
                  <a-menu-item key="1-1" v-if="username === whiteName" @click="batchRecognize(selectionRows, 1)"
                    ><a-icon type="redo" />批量识别stp</a-menu-item
                  >
                  <a-menu-item key="2" v-if="username === whiteName" @click="batchMatch(selectionRows)"
                    ><a-icon type="retweet" />批量匹配</a-menu-item
                  >
                  <a-menu-item key="3" @click="batchDownAllFiles(selectionRows)"
                    ><a-icon type="cloud-download" />批量下载压缩包</a-menu-item
                  >
                  <a-menu-item key="4" @click="batchDownAllFiles(selectionRows, 'pdf')"
                    ><a-icon type="cloud-download" />批量下载pdf</a-menu-item
                  >
                  <a-menu-item key="5" @click="batchDownAllFiles(selectionRows, 'stp')"
                    ><a-icon type="cloud-download" />批量下载stp</a-menu-item
                  >
                </a-menu>
              </template>
              <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
            </a-dropdown>
            <a-button type="primary" @click="reviewList" icon="search">查看识别列表</a-button>
            <!-- </a-col> -->
            <div class="" style="padding-left: 10px">
              <span>时间范围：</span>
              <j-date
                style="width: 200px"
                :show-time="true"
                date-format="YYYY-MM-DD"
                placeholder="请选择创建时间"
                class="query-group-cust"
                v-model="queryParam.createTime_begin"
                @change="onChangeDate"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                style="width: 200px"
                :show-time="true"
                date-format="YYYY-MM-DD"
                placeholder="请选择结束时间"
                class="query-group-cust"
                v-model="queryParam.createTime_end"
                @change="onChangeDate2"
              ></j-date>
            </div>

            <template>
              <a-button type="primary" @click="openMoreFilter">
                <a-icon v-if="isMore" type="loading-3-quarters" spin />
                <a-icon v-else class="" type="menu" />
                更多筛选</a-button
              >
              <span>显示上次加工时长：</span>
              <a-switch v-model="jgTimeShow" />
            </template>
          </a-row>
        </a-form>
      </div>
      <!-- 查询区域-END -->

      <!-- table区域-begin -->
      <div>
        <a-table
          v-if="!isMore"
          ref="table"
          size="middle"
          :scroll="{ x: true }"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="dataSourceType"
          :pagination="ipagination"
          :loading="loading"
          :rowSelection="rowSelection"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          :customRow="rowClick"
        >
          <template slot="htmlSlot" slot-scope="text">
            <div v-html="text"></div>
          </template>
          <template slot="state" slot-scope="text, record">
            <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
              {{ record.state_dictText }}
            </a-tag>
          </template>
          <template slot="file" slot-scope="text, record">
            <div style="display: flex">
              <div class="info" style="">
                <div class="info-item">
                  <j-ellipsis :value="record.name" :length="7"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label">编号</span>
                  <j-ellipsis :value="record.bh" :length="10"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label"> 3D文件 </span>
                  <j-ellipsis :value="record.threeDFile" :length="10"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label">采购方</span>
                  <j-ellipsis :value="record.cgf" :length="10"></j-ellipsis>
                </div>
              </div>
            </div>
          </template>
          <template slot="imgSlot" slot-scope="text, record">
            <!-- 数据处理 更改字段 符合之前的列表显示 -->
            <div style="display: flex; justify-content: space-between; width: 26vw">
              <div style="display: flex; align-items: center">
                <div class="file_img">
                  <span v-if="!record && !record" style="font-size: 12px; font-style: italic">无图片</span>
                  <img
                    @click="preview(record, true, true)"
                    class="img"
                    v-else
                    :src="getImgView(record.mc)"
                    height="100%"
                    alt=""
                    style=""
                  />
                </div>

                <div style="margin-left: 12px" class="file_img">
                  <span v-if="!record && !record.threeDFileLst" style="font-size: 12px; font-style: italic"
                    >无图片</span
                  >
                  <img
                    class="img"
                    v-else
                    @click="preview(record, true, false)"
                    :src="getImgView(record.threeDFileLst)"
                    alt=""
                  />
                </div>
              </div>
              <div class="info info_file" style="width: 140px">
                <div class="info-item">
                  <span class="info-label">表面积(dm²)</span>
                  <j-ellipsis :value="record.bmj" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">毛坯尺寸(mm) </span>
                  <j-ellipsis :value="record.mpcc" :length="14"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">毛重(kg)</span>
                  <j-ellipsis :value="record.mz" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">净重(kg)</span>
                  <j-ellipsis :value="record.jz" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">加工时长（分钟）</span>
                  <template v-if="!jgTimeShow">
                    <j-ellipsis :value="(record.jgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
                  </template>
                  <template v-else>
                    <template v-if="record.lastJgTime !== null">
                      <j-ellipsis :value="(record.lastJgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
                      <a-icon style="margin: 0 4px; color: #1890ff" type="arrow-right" />
                    </template>
                    <j-ellipsis :value="(record.jgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
                  </template>
                </div>
              </div>
            </div>
          </template>
          <template slot="jgyq" slot-scope="text, record">
            <div class="info" style="width: 9vw">
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 表面处理</span>
                <j-ellipsis style="color: #52c41a" :value="record.bmcl_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 材料</span>
                <j-ellipsis style="color: #52c41a" :value="record.cl_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 热处理</span>
                <j-ellipsis style="color: #52c41a" :value="record.rcl_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 机床</span>
                <j-ellipsis :value="record.jc_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 精度</span>
                <j-ellipsis :value="record.jd_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 表面粗糙度</span>
                <j-ellipsis :value="record.bmccd_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 备注要求</span>
                <j-ellipsis :value="record.bz" :length="10"></j-ellipsis>
              </div>
            </div>
          </template>

          <template slot="bjxx" slot-scope="text, record">
            <div class="info" style="width: 11vw">
              <div class="info-item" style="display: flex; justify-content: center; margin-bottom: 10px">
                <div style="width: 100px; margin-left: 43px">
                  <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
                    {{ record.state_dictText }}
                  </a-tag>
                  <a-icon type="sync" spin v-if="record.cxsbState === 1" style="" />
                  <a-icon type="pause-circle" v-if="record.cxsbState === 2" style="" />
                  <a-icon type="check-circle" v-if="record.cxsbState === 5" style="" />
                </div>
              </div>

              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label">单号</span>
                <j-ellipsis :value="record.mainId" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 零件名称</span>
                <j-ellipsis :value="record.title" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 试制号</span>
                <j-ellipsis :value="record.szh" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 文件名</span>
                <j-ellipsis :value="record.name" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 数量(件)</span>
                <j-ellipsis :value="record.num" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 单价(元)</span>
                <j-ellipsis
                  class="price_font"
                  :value="NumberToFixed(record.zfy / record.num)"
                  :length="20"
                ></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 总价(元)</span>
                <j-ellipsis class="price_font" :value="record.zfy" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 最终成交单价(元)</span>
                <j-ellipsis class="price_font" :value="record.zzJg" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 创建时间 </span>
                <j-ellipsis :value="record.createTime" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 更新时间 </span>
                <j-ellipsis :value="record.updateTime" :length="20"></j-ellipsis>
              </div>

              <div class="info-item"></div>
              <div class="info-item"></div>
            </div>
          </template>
          <template slot="fy" slot-scope="text, record">
            <div class="info" style="width: 8vw">
              <div class="info-item" v-for="item in record.fymxList" :key="item.id">
                <div class="info-icon"></div>
                <span class="info-label">{{ item.name }}(元)</span>
                <!-- <j-ellipsis :value="String(item.fy)" :length="10"></j-ellipsis> -->
                <j-ellipsis
                  style="margin-left: 3px; color: #1890ff; font-weight: 500"
                  :value="'(' + NumberToFixed(item.fy / record.num) + ')'"
                  :length="10"
                ></j-ellipsis>
              </div>
            </div>
          </template>
          <!-- 占比 -->
          <template slot="zb" slot-scope="text, record">
            <div>
              <div class="info-item" v-for="item in record.fymxList" :key="item.id">
                <div class="info-icon"></div>
                <span style="height: 22px"> {{ calculatePercentage(record.zfy, item.fy) || 0 }}% </span>
              </div>
            </div>
          </template>

          <span slot="action" slot-scope="text, record" style="display: flex; flex-direction: column; gap: 12px">
            <a-button type="primary" size="small" @click="handleDetail(record)"> 详情 </a-button>
            <a type="primary" size="small" @click="handleEdit(record)"> 报价信息 </a>
            <a-popover
              title="AI识别数据"
              placement="left"
              v-if="record.sbJson && username === whiteName"
              @mouseenter="showTooltip($event, record)"
            >
              <template slot="content">
                <div class="ai-descriptions">
                  <div class="ai-item">
                    <span class="ai-label">零件名称:</span>
                    <j-ellipsis class="ai-value" :value="currentAiData.title" :length="20"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">试制号:</span>
                    <j-ellipsis class="ai-value" :value="currentAiData.idCode" :length="20"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">表面粗糙度:</span>
                    <!-- <span class="ai-value">{{ currentAiData.bmccd || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.bmccd" :length="10"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">精度:</span>
                    <!-- <span class="ai-value">{{ currentAiData.jd || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.jd" :length="10"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">表面处理:</span>
                    <!-- <span class="ai-value">{{ currentAiData.finish || '-' }}</span> -->
                    <div>
                      <div v-for="(item, index) in currentAiData.finish" :key="index" style="text-align: right">
                        <j-ellipsis class="ai-value" :value="item" :length="10"></j-ellipsis>
                      </div>
                    </div>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">材料:</span>
                    <!-- <span class="ai-value">{{ currentAiData.mat || '-' }}</span> -->
                    <!-- <j-ellipsis class="ai-value" :value="currentAiData.mat" :length="10"></j-ellipsis> -->
                    <div style="cursor: pointer" @click="copyText(currentAiData.mat)">
                      <div v-for="(item, index) in currentAiData.mat" :key="index" style="text-align: right">
                        <j-ellipsis class="ai-value" :value="item" :length="10"></j-ellipsis>
                      </div>
                    </div>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">数量:</span>
                    <!-- <span class="ai-value">{{ currentAiData.pcs || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.pcs" :length="10"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">热处理:</span>
                    <!-- <span class="ai-value">{{ currentAiData.rcl || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.rcl" :length="10"></j-ellipsis>
                  </div>
                </div>
              </template>
              <a> Ai识别 </a>
            </a-popover>
            <a-dropdown v-if="username === whiteName">
              <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
              <a-menu slot="overlay">
                <!-- <a-menu-item @click="handleEdit(record)"> 报价信息 </a-menu-item> -->
                <template v-if="username === whiteName">
                  <a-menu-item :disabled="!!record.cxsbState" @click="ReIdentification(record)"> 重新识别 </a-menu-item>
                  <a-menu-item :disabled="!!record.cxsbState" @click="ReIdentification(record, 1)">
                    重新识别stp
                  </a-menu-item>
                  <a-menu-item :disabled="!!record.cxsbState" @click="ReMatch(record)"> 重新匹配 </a-menu-item>
                </template>
                <a-menu-item v-if="username === whiteName">
                  <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                    <a>删除</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </a-dropdown>
          </span>
        </a-table>
        <!-- 更多筛选 使用另外的接口  废弃-->
        <a-table
          v-if="isMore && false"
          ref="table"
          size="middle"
          :scroll="{ x: true }"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="moreDataSource"
          :pagination="ipaginationMore"
          :loading="loading"
          :rowSelection="rowSelection"
          class="j-table-force-nowrap"
          @change="handleTableChangeMore"
          :customRow="rowClick"
        >
          <template slot="htmlSlot" slot-scope="text">
            <div v-html="text"></div>
          </template>
          <template slot="state" slot-scope="text, record">
            <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
              {{ record.state_dictText }}
            </a-tag>
          </template>
          <template slot="file" slot-scope="text, record">
            <div style="display: flex">
              <div class="info" style="">
                <div class="info-item">
                  <j-ellipsis :value="record.name" :length="7"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label">编号</span>
                  <j-ellipsis :value="record.bh" :length="10"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label"> 3D文件 </span>
                  <j-ellipsis :value="record.threeDFile" :length="10"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label">采购方</span>
                  <j-ellipsis :value="record.cgf" :length="10"></j-ellipsis>
                </div>
              </div>
            </div>
          </template>
          <template slot="imgSlot" slot-scope="text, record">
            <!-- 数据处理 更改字段 符合之前的列表显示 -->
            <div style="display: flex; justify-content: space-between; width: 26vw">
              <div style="display: flex; align-items: center">
                <div class="file_img">
                  <span v-if="!record && !record" style="font-size: 12px; font-style: italic">无图片</span>
                  <img
                    @click="preview(record, true, true)"
                    class="img"
                    v-else
                    :src="getImgView(record.mc)"
                    height="100%"
                    alt=""
                    style=""
                  />
                </div>

                <div style="margin-left: 12px" class="file_img">
                  <span v-if="!record && !record.threeDFileLst" style="font-size: 12px; font-style: italic"
                    >无图片</span
                  >
                  <img
                    class="img"
                    v-else
                    @click="preview(record, true, false)"
                    :src="getImgView(record.threeDFileLst)"
                    alt=""
                  />
                </div>
              </div>
              <div class="info info_file" style="width: 140px">
                <div class="info-item">
                  <span class="info-label">表面积(dm²)</span>
                  <j-ellipsis :value="record.bmj" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">毛坯尺寸(mm) </span>
                  <j-ellipsis :value="record.mpcc" :length="14"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">毛重(kg)</span>
                  <j-ellipsis :value="record.mz" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">净重(kg)</span>
                  <j-ellipsis :value="record.jz" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">加工时长（分钟）</span>
                  <template v-if="!jgTimeShow">
                    <j-ellipsis :value="(record.jgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
                  </template>
                  <template v-else>
                    <template v-if="record.lastJgTime !== null">
                      <j-ellipsis :value="(record.lastJgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
                      <a-icon style="margin: 0 4px; color: #1890ff" type="arrow-right" />
                    </template>
                    <j-ellipsis :value="(record.jgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
                  </template>
                </div>
              </div>
            </div>
          </template>
          <template slot="jgyq" slot-scope="text, record">
            <div class="info" style="width: 9vw">
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 表面处理</span>
                <j-ellipsis style="color: #52c41a" :value="record.bmcl_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 材料</span>
                <j-ellipsis style="color: #52c41a" :value="record.cl_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 热处理</span>
                <j-ellipsis style="color: #52c41a" :value="record.rcl_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon">
                  <a-icon type="trophy" theme="twoTone" />
                </div>
                <span class="info-label"> 机床</span>
                <j-ellipsis :value="record.jc_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 精度</span>
                <j-ellipsis :value="record.jd_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 表面粗糙度</span>
                <j-ellipsis :value="record.bmccd_dictText" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 备注要求</span>
                <j-ellipsis :value="record.bz" :length="10"></j-ellipsis>
              </div>
            </div>
          </template>

          <template slot="bjxx" slot-scope="text, record">
            <div class="info" style="width: 11vw">
              <div
                v-if="record.state_dictText"
                class="info-item"
                style="display: flex; justify-content: center; margin-bottom: 10px"
              >
                <div style="width: 100px; margin-left: 43px">
                  <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
                    {{ record.state_dictText }}
                  </a-tag>
                  <a-icon type="sync" spin v-if="record.cxsbState === 1" style="" />
                  <a-icon type="pause-circle" v-if="record.cxsbState === 2" style="" />
                  <a-icon type="check-circle" v-if="record.cxsbState === 5" style="" />
                </div>
              </div>

              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label">单号</span>
                <j-ellipsis :value="record.mainId" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 零件名称</span>
                <j-ellipsis :value="record.title" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 试制号</span>
                <j-ellipsis :value="record.szh" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 文件名</span>
                <j-ellipsis :value="record.name" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 数量(件)</span>
                <j-ellipsis :value="record.num" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 单价(元)</span>
                <j-ellipsis
                  class="price_font"
                  :value="NumberToFixed(record.zfy / record.num)"
                  :length="20"
                ></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 总价(元)</span>
                <j-ellipsis class="price_font" :value="record.zfy" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 最终成交单价(元)</span>
                <j-ellipsis class="price_font" :value="record.zzJg" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 创建时间 </span>
                <j-ellipsis :value="record.createTime" :length="20"></j-ellipsis>
              </div>
              <div class="info-item">
                <div class="info-icon"></div>
                <span class="info-label"> 更新时间 </span>
                <j-ellipsis :value="record.updateTime" :length="20"></j-ellipsis>
              </div>

              <div class="info-item"></div>
              <div class="info-item"></div>
            </div>
          </template>
          <template slot="fy" slot-scope="text, record">
            <div class="info" style="width: 8vw">
              <div class="info-item" v-for="item in record.fymxList" :key="item.id">
                <div class="info-icon"></div>
                <span class="info-label">{{ item.name }}(元)</span>
                <j-ellipsis :value="String(item.fy)" :length="10"></j-ellipsis>
                <j-ellipsis
                  style="margin-left: 3px"
                  :value="'(' + NumberToFixed(item.fy / record.num) + ')'"
                  :length="10"
                ></j-ellipsis>
              </div>
            </div>
          </template>
          <!-- 占比 -->
          <template slot="zb" slot-scope="text, record">
            <div>
              <div class="info-item" v-for="item in record.fymxList" :key="item.id">
                <div class="info-icon"></div>
                <span style="height: 22px"> {{ calculatePercentage(record.zfy, item.fy) || 0 }}% </span>
              </div>
            </div>
          </template>

          <span slot="action" slot-scope="text, record" style="display: flex; flex-direction: column; gap: 12px">
            <a-button type="primary" size="small" @click="handleDetail(record)"> 详情 </a-button>
            <a type="primary" size="small" @click="handleEdit(record)"> 报价信息 </a>
            <a-popover
              title="AI识别数据"
              placement="left"
              v-if="record.sbJson && username === whiteName"
              @mouseenter="showTooltip($event, record)"
            >
              <template slot="content">
                <div class="ai-descriptions">
                  <div class="ai-item">
                    <span class="ai-label">零件名称:</span>
                    <j-ellipsis class="ai-value" :value="currentAiData.title" :length="20"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">试制号:</span>
                    <j-ellipsis class="ai-value" :value="currentAiData.idCode" :length="20"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">表面粗糙度:</span>
                    <!-- <span class="ai-value">{{ currentAiData.bmccd || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.bmccd" :length="10"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">精度:</span>
                    <!-- <span class="ai-value">{{ currentAiData.jd || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.jd" :length="10"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">表面处理:</span>
                    <!-- <span class="ai-value">{{ currentAiData.finish || '-' }}</span> -->
                    <div>
                      <div v-for="(item, index) in currentAiData.finish" :key="index" style="text-align: right">
                        <j-ellipsis class="ai-value" :value="item" :length="10"></j-ellipsis>
                      </div>
                    </div>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">材料:</span>
                    <!-- <span class="ai-value">{{ currentAiData.mat || '-' }}</span> -->
                    <!-- <j-ellipsis class="ai-value" :value="currentAiData.mat" :length="10"></j-ellipsis> -->
                    <div style="cursor: pointer" @click="copyText(currentAiData.mat)">
                      <div v-for="(item, index) in currentAiData.mat" :key="index" style="text-align: right">
                        <j-ellipsis class="ai-value" :value="item" :length="10"></j-ellipsis>
                      </div>
                    </div>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">数量:</span>
                    <!-- <span class="ai-value">{{ currentAiData.pcs || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.pcs" :length="10"></j-ellipsis>
                  </div>
                  <div class="ai-item">
                    <span class="ai-label">热处理:</span>
                    <!-- <span class="ai-value">{{ currentAiData.rcl || '-' }}</span> -->
                    <j-ellipsis class="ai-value" :value="currentAiData.rcl" :length="10"></j-ellipsis>
                  </div>
                </div>
              </template>
              <a> Ai识别 </a>
            </a-popover>
            <a-dropdown>
              <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
              <a-menu slot="overlay">
                <!-- <a-menu-item @click="handleEdit(record)"> 报价信息 </a-menu-item> -->
                <template v-if="username === whiteName">
                  <a-menu-item :disabled="!!record.cxsbState" @click="ReIdentification(record)"> 重新识别 </a-menu-item>
                  <a-menu-item :disabled="!!record.cxsbState" @click="ReIdentification(record, 1)">
                    重新识别stp
                  </a-menu-item>
                  <a-menu-item :disabled="!!record.cxsbState" @click="ReMatch(record)"> 重新匹配 </a-menu-item>
                </template>
                <a-menu-item v-if="username === whiteName">
                  <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                    <a>删除</a>
                  </a-popconfirm>
                </a-menu-item>
              </a-menu>
            </a-dropdown>
          </span>
        </a-table>
      </div>
      <!-- 详情 -->
      <ZtLjbjDetails ref="ZtLjbjDetailsRef" @preview="preview"> </ZtLjbjDetails>

      <!-- 3D文件编辑 / 文件预览 -->
      <PreviewFileAndEdit
        ref="previewFileAndEditRef"
        :visible="visible"
        :preview="previewType"
        @close="closePreviewFile"
        @confirmClose="confirmClose"
      >
        <OperatingArea
          :ljDisable="true"
          :disableStatus="true"
          ref="operatingAreaRef"
          @close="closePreviewFile"
          @changeTu="changeTu"
          @successClose="successClose"
        >
        </OperatingArea>
      </PreviewFileAndEdit>
      <!-- 自定义识别列表弹窗 -->
      <DiyModal :visible="reviewVisible" @cancel="reviewClose">
        <template>
          <div style="display: flex; gap: 10px; margin-top: 10px" v-if="username === whiteName && false">
            <div style="flex: 1">
              <p>未识别</p>
              <a-textarea readonly placeholder="" maxRows="10" v-model="reviewListDataStrNot" />
            </div>
            <div style="flex: 1">
              <p>正在识别</p>
              <a-textarea readonly placeholder="" maxRows="10" v-model="reviewListDataStr" />
            </div>
          </div>
          <div style="margin: 10px; display: flex; justify-content: space-between; align-items: center">
            <div>总数: {{ reviewListData.length }} 个</div>
            <div>识别中: {{ reviewListData.filter((item) => item.cxsbState === 1).length }} 个</div>
            <div>等待识别: {{ reviewListData.filter((item) => item.cxsbState === 2).length }} 个</div>
            <div>完成数: {{ reviewListData.filter((item) => item.cxsbState === 5).length }} 个</div>
            <!-- <div>
            <a-button type="primary" @click="getList"> 获取数据 </a-button>
          </div> -->
          </div>
          <div style="text-align: right; margin: 10px">
            <a-button @click="reviewList" type="primary">刷新</a-button>
          </div>
          <a-table
            v-if="true"
            ref="reviewTable"
            size="middle"
            :scroll="{ x: true }"
            rowKey="id"
            :columns="reviewColumns"
            :dataSource="reviewListData"
            :customRow="rowClick2"
          >
            <template slot="img" slot-scope="text, record">
              <div style="display: flex; gap: 8px; align-items: center; justify-content: center">
                <a-icon type="sync" spin v-if="record.cxsbState === 1" style="" />
                <a-icon type="pause-circle" v-if="record.cxsbState === 2" style="" />
                <a-icon type="check-circle" v-if="record.cxsbState === 5" style="" />
              </div>
            </template>
          </a-table>
        </template>
      </DiyModal>
      <!-- 识别列表弹窗（参考 uploadModal 展示） -->
      <j-modal
        v-if="false"
        title="文件识别列表"
        width="50vw"
        :dialog-style="{ top: '5vh' }"
        :zIndex="999"
        :visible="reviewVisible"
        @cancel="reviewClose"
        :mask="false"
        :footer="null"
      >
        <a-card>
          <div style="display: flex; gap: 10px" v-if="username === whiteName && false">
            <div style="flex: 1">
              <p>未识别</p>
              <a-textarea readonly placeholder="" maxRows="10" v-model="reviewListDataStrNot" />
            </div>
            <div style="flex: 1">
              <p>正在识别</p>
              <a-textarea readonly placeholder="" maxRows="10" v-model="reviewListDataStr" />
            </div>
          </div>
          <div style="margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center">
            <div>总数: {{ reviewListData.length }} 个</div>
            <div>识别中: {{ reviewListData.filter((item) => item.cxsbState === 1).length }} 个</div>
            <div>等待识别: {{ reviewListData.filter((item) => item.cxsbState === 2).length }} 个</div>
            <div>完成数: {{ reviewListData.filter((item) => item.cxsbState === 5).length }} 个</div>
            <!-- <div>
            <a-button type="primary" @click="getList"> 获取数据 </a-button>
          </div> -->
          </div>
          <a-table
            ref="reviewTable"
            size="middle"
            :scroll="{ x: true }"
            rowKey="id"
            :columns="reviewColumns"
            :dataSource="reviewListData"
            :customRow="rowClick2"
          >
            <template slot="img" slot-scope="text, record">
              <div style="display: flex; gap: 8px; align-items: center; justify-content: center">
                <a-icon type="sync" spin v-if="record.cxsbState === 1" style="" />
                <a-icon type="pause-circle" v-if="record.cxsbState === 2" style="" />
                <a-icon type="check-circle" v-if="record.cxsbState === 5" style="" />
              </div>
            </template>
          </a-table>
        </a-card>
      </j-modal>

      <j-modal
        title="更多筛选"
        width="50vw"
        :dialog-style="{ top: '5vh' }"
        :zIndex="999"
        :visible="moreVisible"
        @cancel="closeMoreFilter"
      >
        <a-card>
          <a-form-model :model="queryParam" :label-col="{ span: 4 }" :wrapper-col="{ span: 14 }">
            <!-- <a-form-model-item label="材料费范围（元）：">
            <a-input-number :min="0" style="width: 130px" placeholder="材料费最小" v-model="queryParam.clfyMin" />
            <span style="line-height: 32px">~</span>
            <a-input-number
              :min="0"
              style="width: 130px; margin-right: 10px"
              placeholder="材料费最大"
              v-model="queryParam.clfyMax"
            />
          </a-form-model-item> -->
            <a-form-model-item label="材料是否为空">
              <a-switch v-model="queryParam.clBlank" />
            </a-form-model-item>
            <a-form-model-item label="加工时长范围（分）:">
              <a-input-number :min="0" style="width: 130px" placeholder="加工时长最小" v-model="form.jgTimeMin" />
              <span style="line-height: 32px">~</span>
              <a-input-number
                :min="0"
                style="width: 130px; margin-right: 10px"
                placeholder="加工时长最大"
                v-model="form.jgTimeMax"
              />
            </a-form-model-item>
            <a-form-model-item label="零件id">
              <a-input v-model="queryParam.ids" type="textarea" />
            </a-form-model-item>
          </a-form-model>
        </a-card>
        <template slot="footer">
          <a-button @click="closeMoreFilter">取消</a-button>
          <a-button style="margin-left: 8px" @click="searchResetMore">重置</a-button>
          <a-button type="primary" style="margin-left: 8px" @click="applyMoreFilter">确定</a-button>
        </template>
      </j-modal>
    </a-spin>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
// import ZtCcdModal from './modules/ZtCcdModal'
import PreviewFileAndEdit from '@views/QuotationDetails/PreviewFileAndEdit.vue'
import OperatingArea from '@views/QuotationDetails/OperatingArea.vue'
import ZtLjbjDetails from './modules/ZtLjbjDetails.vue'
import { SuperQuery } from '@/utils/superQueryUtil'
import { httpAction, getAction, postAction, downFile, deleteAction } from '@/api/manage'
import { ajaxGetDictItems } from '@api/api'
import { whiteName } from '@/utils/util'
import { cloneDeep } from 'lodash'
import { downAllFiles } from '@/utils/zipUtils'
import DiyModal from './DiyModal.vue'

export default {
  name: 'searchQuotationList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    PreviewFileAndEdit,
    OperatingArea,
    ZtLjbjDetails,
    DiyModal,
  },
  props: {
    // 暂时没用到
    Reuse: {
      type: Boolean,
      default: () => false,
    },
  },
  data() {
    return {
      whiteName,
      disableMixinCreated: true,
      jgTimeShow: false,
      spinning: false,
      currentAiData: {},
      visible: false,
      previewType: false,
      // 识别列表数据
      reviewVisible: false,
      reviewListData: [],
      moreVisible: false,
      queryParam: {
        szh: '',
        title: '',
        name: '',
        clBlank: false, //是否材料为空的
        // jgTimeMin: 0,
        // jgTimeMax: 0,
        ids: '',
      },
      reviewColumns: [
        {
          title: '序号',
          dataIndex: 'index',
          key: 'index',
          width: 50,
          customRender: (text, record, index) => `${index + 1}`,
        },
        { title: '零件名称', align: 'center', dataIndex: 'title' },
        { title: '试制号', align: 'center', dataIndex: 'szh' },
        { title: '文件名', align: 'center', dataIndex: 'name' },
        { title: '状态', align: 'center', dataIndex: 'img', scopedSlots: { customRender: 'img' }, width: 140 },
      ],
      jgTime1: '',
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t', '.stl'],
      description: '粗糙度成本管理页面',
      bjztColor: {
        0: '', //未开始报价
        // '1': '#f50', //未解析
        1: '#87d068b0',
        // '2': '#87d068b0', //自动报价完成
        2: '#87d068', //人工审核完成
        // '2': '#87d068b0', //自动报价完成
      },
      // 表头
      columnsDefault: [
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
          title: '粗糙度类型',
          align: 'center',
          dataIndex: 'type',
        },
        {
          title: '粗糙度系数',
          align: 'center',
          dataIndex: 'xs',
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' },
        },
      ],
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 50,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          },
        },
        // {
        //   title: '状态',
        //   width: 100,
        //   align: 'center',
        //   dataIndex: 'state_dictText',
        //   scopedSlots: { customRender: 'state' },
        // },
        {
          // width: 210,
          width: this.vwToPx(11), // vw
          title: '报价信息',
          align: 'center',
          dataIndex: 'bjxx',

          scopedSlots: { customRender: 'bjxx' },
        },
        // {
        //   title: '文件名',
        //   align: 'center',
        //   dataIndex: 'file',
        //   width: 80,
        //   scopedSlots: { customRender: 'file' }
        // },
        // {
        //   title: '文件列表',
        //   align: 'center',
        //   dataIndex: 'files',
        //   scopedSlots: { customRender: 'fileSlot' }
        // },
        {
          // width: 532,
          width: this.vwToPx(24), // vw
          title: '模型/图纸',
          align: 'center',
          dataIndex: 'bmclmc',
          scopedSlots: { customRender: 'imgSlot' },
        },
        {
          width: 200,
          width: this.vwToPx(8), // vw
          title: '加工要求',
          align: 'center',
          dataIndex: 'jgyq',
          scopedSlots: { customRender: 'jgyq' },
        },
        {
          // width: 172,
          width: this.vwToPx(5), // vw
          // title: '费用（元）',
          // title: '总费用（单价）',
          title: '费用（单价）',
          align: 'center',
          dataIndex: 'fy',
          scopedSlots: { customRender: 'fy' },
        },
        {
          width: 76,
          title: '占比（%）',
          dataIndex: 'zb',
          align: 'center',
          scopedSlots: { customRender: 'zb' },
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          // fixed: 'right',
          width: 100,
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/ZtKhBj/ztLjbj/list',
        // delete: '/ZtCcd/ztCcd/delete',
        delete: '/ZtKhBj/ztLjbj/delete',
        // deleteBatch: '/ZtCcd/ztCcd/deleteBatch',
        deleteBatch: '/ZtKhBj/ztLjbj/delete',
        exportXlsUrl: '/ZtCcd/ztCcd/exportXls',
        importExcelUrl: 'ZtCcd/ztCcd/importExcel',
      },
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '20', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      dictOptions: {},
      statusList: [],
      currantType: '',
      superFieldList: [],
      // 更多筛选变量配置
      isMore: false,
      moreDataSource: [],
      form: {
        clBlank: false, //是否材料为空的
        jgTimeMin: 0, // 加工时长范围查询
        jgTimeMax: 0,
        // pageNo: 1,
        // pageSize: 10,
      },
      // formDefault: {
      //   clBlank: false, //是否材料为空的
      //   jgTimeFw: {
      //     end: 0, // 加工时长范围查询
      //     start: 0,
      //   },
      //   pageNo: 1,
      //   pageSize: 10,
      // },
      ipaginationMore: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '20', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
    }
  },
  created() {
    this.getSuperFieldList()
    this.getDictList()
    console.log('created----------------')
  },
  activated() {
    // console.log('activated-------------------')
    this.$bus.$on('cfhandle', (params) => {
      // console.log('cfhandle', params)
      // console.log('on--------', this.$router, this.$route)
      this.queryParam.szh = params.szh
      this.queryParam.title = params.title
      this.searchQuery(1)
    })
    console.log('params--------', this.$route.params)
    console.log('params--------')
    if (Object.keys(this.$route.params).length === 0) {
      this.searchQuery(1)
    }
  },
  mounted() {},
  destroyed() {
    console.log('destroyed-cfhandle')
    this.$bus.$off('cfhandle')
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    username() {
      return this.$store.state.user.info.username
    },
    dataSourceType() {
      // return this.moreDataSource.length ? this.moreDataSource : this.dataSource
      return this.dataSource
    },
    rowSelection() {
      if (this.Reuse) {
        return {
          type: 'radio',
          selectedRowKeys: this.selectedRowKeys,
        }
      }
      return {
        selectedRowKeys: this.selectedRowKeys,
        onChange: this.onSelectChange,
      }
    },
    username() {
      return this.$store.state.user.info.username
    },
    reviewListDataStrNot() {
      const list = this.reviewListData.filter((item) => item.cxsbState === 2) // 未识别
      const ids = list.map((item) => item.id)
      if (ids.length > 0) {
        return ids.join(',')
      } else {
        return ''
      }
    },
    reviewListDataStr() {
      const list = this.reviewListData.filter((item) => item.cxsbState === 1) //正在识别
      const ids = list.map((item) => item.id)
      if (ids.length > 0) {
        return ids.join(',')
      } else {
        return ''
      }
    },
    // columns() {
    //   if (this.Reuse) {
    //     return this.columnsDefault.filter((item) => item.dataIndex !== 'action')
    //   }
    //   return this.columnsDefault
    // },
  },
  methods: {
    handleDeleteMore(id) {
      if (!this.url.delete) {
        this.$message.error('请设置url.delete属性!')
        return
      }
      var that = this
      deleteAction(that.url.delete, { id: id }).then((res) => {
        if (res.success) {
          //重新计算分页问题
          that.reCalculatePageMore(1)
          that.$message.success(res.message)
          that.loadDataMore()
        } else {
          that.$message.warning(res.message)
        }
      })
    },
    reCalculatePageMore(count) {
      //总数量-count
      let total = this.ipaginationMore.total - count
      //获取删除后的分页数
      let currentIndex = Math.ceil(total / this.ipaginationMore.pageSize)
      //删除后的分页数<所在当前页
      if (currentIndex < this.ipaginationMore.current) {
        this.ipaginationMore.current = currentIndex
      }
      console.log('currentIndex', currentIndex)
    },
    handleTableChangeMore(pagination, filters, sorter) {
      //分页、排序、筛选变化时触发
      //TODO 筛选
      console.log(pagination)
      // if (Object.keys(sorter).length > 0) {
      //   this.isorter.column = sorter.field
      //   this.isorter.order = 'ascend' == sorter.order ? 'asc' : 'desc'
      // }
      this.ipaginationMore = {
        ...this.ipaginationMore,
        current: pagination.current,
        pageNo: pagination.current,
        pageSize: pagination.pageSize,
      }
      this.form.pageNo = pagination.current
      this.form.pageSize = pagination.pageSize
      this.loadDataMore()
    },
    jsonEqual(obj1, obj2) {
      return JSON.stringify(obj1) === JSON.stringify(obj2)
    },
    openMoreFilter() {
      this.moreVisible = true
    },
    closeMoreFilter() {
      this.moreVisible = false
      // this.isMore = !this.jsonEqual(this.formDefault, this.form)
      // console.log('isMore', this.isMore)
    },
    applyMoreFilter() {
      // console.log('isMore', this.isMore)
      this.moreVisible = false
      this.loadData(1)
      // console.log('this.form',this.form)
      // if (!this.isMore) return //
      // this.loadDataMore()
    },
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
    searchResetMore() {
      this.moreDataSource = []
      this.queryParam.clBlank = false
      this.form.jgTimeMin = 0
      this.form.jgTimeMax = 0
      this.queryParam.ids = ''
      this.jgTimeChange()
      // this.form = cloneDeep(this.formDefault)
      // this.isMore = !this.jsonEqual(this.formDefault, this.form)
      this.moreVisible = false
      // loadDataMore()
      this.loadData(1)
    },
    loadDataMore(params, num) {
      //加载数据 若传入参数1则加载第一页的内容
      if (num === 1) {
        this.ipaginationMore.current = 1
      }
      this.loading = true
      const data = cloneDeep(params || this.form)

      if (data.jgTimeFw.start) {
        data.jgTimeFw.start = Number(data.jgTimeFw.start) * 60
      }
      if (data.jgTimeFw.end) {
        data.jgTimeFw.end = Number(data.jgTimeFw.end) * 60
      }
      if (data.jgTimeFw.start === 0 && data.jgTimeFw.end === 0) {
        delete data.jgTimeFw
      }
      // data.ids = ids
      // postAction(`/ZtKhBj/ztLjbj/moreQuery?ids=${ids}`, data).then((res) => {
      postAction(`/ZtKhBj/ztLjbj/moreQuery`, data).then((res) => {
        if (res.success) {
          this.moreDataSource = res.result.records || res.result
          this.moreDataSource = this.moreDataSource.map((item) => {
            this.filterData(item)
            return item
          })
          if (res.result.total) {
            this.ipaginationMore.total = res.result.total
          } else {
            this.ipaginationMore.total = 0
          }
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    searchReset() {
      this.queryParam = {
        szh: '',
        title: '',
        name: '',
        clBlank: false,
      }
      this.queryParam.clBlank = false
      this.form.jgTimeMin = 0
      this.form.jgTimeMax = 0
      this.queryParam.ids = ''
      this.jgTimeChange()
      this.moreVisible = false
      this.queryParam = {
        clBlank: false,
      }
      this.isMore = false
      this.moreVisible = false
      this.currantType = ''
      this.loadData(1)
    },
    reviewClose() {
      this.reviewVisible = false
      // this.searchQuery()
    },
    rowClick2(record, index) {
      let that = this
      return {
        on: {
          click: () => {
            console.log('record', record)
            console.log('record', record.title)
            console.log('record', record.szh)
            const { title, szh } = record
            this.queryParam.title = title
            this.queryParam.szh = szh
            this.searchQuery(1)
            // this.$bus.$emit('getNewData', { title, szh })
          },
        },
      }
    },
    getList() {
      console.log('reviewListData', this.reviewListData)
      const list = this.reviewListData.filter((item) => item.cxsbState === 1 || item.cxsbState === 2)
      const ids = list.map((item) => item.id)
      console.log('ids', JSON.stringify(ids))
    },
    onChangeDate(date) {
      // console.log('date', date)
      // if (!this.queryParam.createTime_end) {
      //   this.queryParam.createTime_end = JSON.parse(JSON.stringify(date))
      // }
      this.queryParam.createTime_end = JSON.parse(JSON.stringify(date))

      console.log(' this.queryParam.createTime_end', this.queryParam.createTime_end)
      // this.queryDate = dateString
    },
    onChangeDate2(date) {
      console.log('date', date)
      this.queryParam.createTime_end = date
      this.$forceUpdate()
    },
    ReIdentification(item, sbType = 0) {
      // postAction('/ZtKhBj/ztLjbj/recognize?id=' + item.id).then((res) => {
      postAction(`/ZtKhBj/ztLjbj/recognize?id=${item.id}&sbType=${sbType}`).then((res) => {
        if (res.success) {
          console.log('res', res)
          // this.loadData()
          this.init()
        }
      })
    },
    async batchDownAllFiles(rows, type) {
      try {
        this.spinning = true
        const list = rows
        // const list = rows.filter((item) => item.jgTime === 0)
        // console.log('list', list.length)
        await downAllFiles(list, type)
        this.spinning = false
      } catch (error) {
        console.log('error', error)
        this.$message.error('下载失败')
        this.spinning = false
      }
      // downAllFiles('', 'zip', rows)
      // downFile('', 'zip')
      // downFile('', 'zip')
    },
    batchMatch(rows) {
      console.log('rows', rows)
      const keys = rows
        .filter((item) => {
          // return true
          return !item.cxsbState
        })
        .map((item) => item.id)
      console.log('keys', keys)
      // return
      if (keys.length == 0) {
        return
      }
      console.log('keys', keys.join(','))
      postAction('/ZtKhBj/ztLjbj/batchRematchBj?ids=' + keys.join(',')).then((res) => {
        if (res.success) {
          this.selectedRowKeys = []
          this.selectionRows = []
          console.log('res', res)
          this.$message.success(res.message)
          // this.loadData()
          this.init()
        }
      })
    },
    ReMatch(item) {
      getAction('/ZtKhBj/ztLjbj/rematchBj?id=' + item.id).then((res) => {
        if (res.success) {
          console.log('res', res)
          this.$message.success(res.message)
          // this.loadData()
          this.init()
        }
      })
    },
    batchRecognize(rows, sbType = 0) {
      console.log('rows', rows)
      const keys = rows
        .filter((item) => {
          return !item.cxsbState
        })
        .map((item) => item.id)
      console.log('keys', keys)
      // return
      if (keys.length == 0) {
        return
      }
      // console.log('keys', keys.join(','))
      // postAction('/ZtKhBj/ztLjbj/batchRecognize?ids=' + keys.join(',')).then((res) => {
      postAction(`/ZtKhBj/ztLjbj/batchRecognize?ids=${keys.join(',')}&sbType=${sbType}`).then((res) => {
        if (res.success) {
          console.log('res', res)
          // this.loadData()
          this.selectedRowKeys = []
          this.selectionRows = []
          this.init()
        }
      })
    },

    handleChange() {
      this.queryParam.state = this.currantType
      this.selectedRowKeys = []
      this.selectionRows = []
      this.ipagination.current = 1
      // this.loadData()
      this.init()
    },
    init(num) {
      this.extraQueryParam.QueryParam = []
      if (!['0', '1', '2'].includes(this.currantType)) {
        console.log(1111)
        this.extraQueryParam.QueryParam.push(
          SuperQuery.queryItem('state', '0,1,2', SuperQuery.FieldType.String, SuperQuery.FieldRule.在xx中)
        )
        // this.extraQueryParam.QueryParam.push(
        //   SuperQuery.queryItem('id', ids, SuperQuery.FieldType.String, SuperQuery.FieldRule.在xx中)
        // )
        this.extraQueryParam.QueryParam.MatchType = SuperQuery.QueryType.and
        this.extraQueryParam.QueryParam.MatchType = 'and'
        console.log('this.extraQueryParam.QueryParam', this.extraQueryParam.QueryParam)
      } else {
        this.extraQueryParam.QueryParam = []
        this.extraQueryParam.MatchType = ''
      }
      // 刷新的时候 默认为1页面开始
      this.handleSuperQuery(null, null, num)
    },
    getDictList() {
      ajaxGetDictItems('bjzt').then((res) => {
        if (res.success) {
          this.statusList = res.result
          this.statusList.unshift({ label: '全部状态', value: '', title: '全部状态' })
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    reviewList() {
      getAction(`/ZtKhBj/ztLjbj/sbList`).then((res) => {
        if (res.success) {
          console.log('res', res.result)

          // 处理并展示示例数据 result
          try {
            let list = res.result || []
            list = list.map((item) => {
              const copy = { ...item }
              if (copy.tuzFile) {
                const files = String(copy.tuzFile).split(',')
                copy.mc = files.find((p) => p.includes('.png') || p.includes('.jpg'))
              }
              if (copy.files) {
                const files = String(copy.files).split(',')
                copy.threeDFileLst = files.find((p) => p.includes('.png') || p.includes('.jpg'))
              }
              return copy
            })
            this.reviewListData = list.sort((a, b) => a.cxsbState - b.cxsbState)
            this.reviewVisible = true
            console.log('reviewVisible', this.reviewVisible)
          } catch (e) {
            console.error(e)
          }
        }
      })
    },
    searchQuery(num = null) {
      // this.loadData(1);
      this.extraQueryParam.QueryParam = []
      if (this.jgTime1) {
        this.queryParam.jgTime = Number(this.jgTime1) * 60
      } else {
        this.queryParam.jgTime = ''
      }
      if (this.jgTime1) {
        this.queryParam.jgTime = Number(this.jgTime1) * 60
      } else {
        this.queryParam.jgTime = ''
      }

      this.handleSuperQuery(null, null, num)
      // 点击查询清空列表选中行
      // https://gitee.com/jeecg/jeecg-boot/issues/I4KTU1
      this.selectedRowKeys = []
      this.selectionRows = []
    },
    handleSuperQuery(params, matchType, num) {
      //高级查询方法
      if (!params) {
        // console.log('高级111111')
        this.superQueryFlag = false
        if (this.extraQueryParam.QueryParam.length > 0) {
          let arr = [
            SuperQuery.getSuperQueryObj(
              this.extraQueryParam.MatchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
              // this.extraQueryParam.QueryParam.MatchType,//  查询类型 下发所有都满足and  下发任何一条满足 OR
              ...this.extraQueryParam.QueryParam
            ),
          ]
          this.superQueryParams = JSON.stringify(arr)
        }
      } else {
        // console.log('高级2222222222222')
        this.superQueryFlag = true
        let arr = [
          SuperQuery.getSuperQueryObj(
            this.extraQueryParam.MatchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
            // this.extraQueryParam.QueryParam.MatchType,
            ...this.extraQueryParam.QueryParam
          ),
          SuperQuery.getSuperQueryObj(
            matchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
            ...params
          ),
        ]
        this.superQueryParams = JSON.stringify(arr)
      }
      this.loadData(num)
    },
    handleDetail(item) {
      this.$refs.ZtLjbjDetailsRef.title = '报价详情'
      this.$refs.ZtLjbjDetailsRef.edit(item)
    },
    closePreviewFile(load) {
      this.$refs.previewFileAndEditRef.close2()
      this.visible = false
      if (load) {
        // this.initList(false)
      }
    },
    changeTu() {
      this.$refs.previewFileAndEditRef.handleChange()
    },
    confirmClose(flag) {
      if (flag) {
        this.$refs.previewFileAndEditRef.successClose()
      } else {
        this.$refs.operatingAreaRef.confirm()
      }
      // this.$refs.previewFileAndEditRef.successClose()
    },
    successClose() {
      this.$refs.previewFileAndEditRef.successClose()
    },
    preview(item, previewShow, twoFile) {
      console.log('preview', item, previewShow, twoFile)
      this.handleEdit(item, previewShow, twoFile)
    },
    isThreeDModelFile(filename) {
      if (typeof filename !== 'string') return false
      const lowerName = filename.toLowerCase()
      return this.threeFileType.some((ext) => lowerName.endsWith(ext))
    },
    handleEdit(item, preview, twoFile) {
      // console.log('handleEdit----------', item, preview)
      if (!item.files) {
        this.$message.warning('暂无数据')
        return
      }
      item.threeDFile = item.files.split(',').filter((item) => item.includes('.stl'))[0]
      // console.log('handleEdit----------', item, preview)
      if (!item.threeDFile || !item.files) {
        this.$message.warning('文件不存在')
        // return
      }
      this.previewType = preview // 是否预览模式
      // console.log('preview', preview)
      // console.log('twoFile,', twoFile)
      if (twoFile) {
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.handleChange() // 切换图纸
          this.$refs.previewFileAndEditRef.init(item)
        })
        return
      }

      const result = this.isThreeDModelFile(item.threeDFile)
      if (result) {
        // 没有3d图片正常显示
        // 查看模型
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.init(item)
        })
      } else {
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.init(item)
        })
      }
    },
    NumberToFixed(value) {
      if (isFinite(value)) {
        return value.toFixed(2)
      } else {
        return 0
      }
    },
    showTooltip(event, record) {
      try {
        const obj = JSON.parse(record.sbJson)
        this.currentAiData = obj.tuZhi || {
          bmccd: '',
          finish: '',
          jd: 0.0,
          mat: '',
          pcs: 0,
          rcl: '',
        }
        if (this.currentAiData.finish) {
          this.currentAiData.finish = this.currentAiData.finish.split(',')
          // console.log('currentAiData.finish', this.currentAiData.finish)
        }
        if (this.currentAiData.mat) {
          this.currentAiData.mat = this.currentAiData.mat.split(',')
          // console.log('currentAiData.finish', this.currentAiData.mat)
        }
        return obj.tuZhi
      } catch (error) {
        console.error('解析AI数据失败:', error)
      }
    },
    jgTimeChange() {
      // 加工时长处理
      if (this.form.jgTimeMin) {
        this.queryParam.jgTimeMin = Number(this.form.jgTimeMin) * 60
      } else {
        this.queryParam.jgTimeMin = 0
      }
      if (this.form.jgTimeMax) {
        this.queryParam.jgTimeMax = Number(this.form.jgTimeMax) * 60
      } else {
        this.queryParam.jgTimeMax = 0
      }
      if (this.queryParam.jgTimeMin === 0 && this.queryParam.jgTimeMax === 0) {
        delete this.queryParam.jgTimeMin
        delete this.queryParam.jgTimeMax
      }
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      this.jgTimeChange()
      var params = this.getQueryParams() //查询条件
      // console.log('params-----------', params)
      // delete params.field
      // params.superQueryMatchType = 'and'
      // params.superQueryParams =
      // '%5B%7B%22rule%22%3A%22ge%22%2C%22type%22%3A%22number%22%2C%22dbType%22%3A%22number%22%2C%22extendOption%22%3A%5B%22Y%22%2C%22N%22%5D%2C%22val%22%3A30%2C%22field%22%3A%22jg_time%22%7D%5D'
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          this.dataSource = this.dataSource.map((item) => {
            this.filterData(item)
            return item
          })
          // .map(item => this.filterData(item))
          if (res.result.total) {
            this.ipagination.total = res.result.total
          } else {
            this.ipagination.total = 0
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    filterData(item) {
      if (item.tuzFile) {
        item.mc = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
        item.twoDFile = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
      }
      if (item.files) {
        item.threeDFileLst = item.files.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
      }
      // console.log('item.sbJson', item.sbJson)
      if (item.sbJson) {
        const tuzhi = this.showTooltip(null, item)
        if (tuzhi && tuzhi.idCode) {
          item.idCode = tuzhi.idCode
        } else {
          item.idCode = ''
        }
      }
    },

    calculatePercentage(totalPrice, itemPrice) {
      if (typeof totalPrice !== 'number' || typeof itemPrice !== 'number' || totalPrice === 0) {
        return 0
      }
      const percentage = (itemPrice / totalPrice) * 100
      if (!isFinite(percentage)) {
        return 0
      }
      return Math.round(percentage * 100) / 100
    },
    rowClick(record, index) {
      let that = this
      return {
        on: {
          click: () => {
            if (this.Reuse) {
              this.selectedRowKeys = [record.id]
              this.selectionRows = [record]
              that.$emit('selectMaterial', record)
            }
          },
        },
      }
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'type', text: '粗糙度类型', dictCode: '' })
      fieldList.push({ type: 'double', value: 'xs', text: '粗糙度系数', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.table-page-search-wrapper {
  position: sticky;
  top: 0;
  left: 0;
  z-index: 1;
  background: #fff;
  padding: 10px 0;
}
/deep/ .ant-table-placeholder {
  z-index: 0;
}
.orderDetails {
  height: 100%;
}
.flex {
  display: flex;
  align-items: center;
}
.title {
  padding-left: 10px;
  margin-bottom: 10px;
  margin-right: 10px;
  font-weight: 700;
  font-size: 16px;
  border-left: 4px solid #1890ff;
}
.select {
  margin-right: 10px;
  margin-bottom: 10px;
  display: flex;
  gap: 10px;
}
.status-text {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: red;
  margin: 0 5px;
}

.info {
  /* flex: 1; */
  padding-left: 5px;
}
.info-item {
  display: flex;
  align-items: center;
  height: 21px;
}
.info-icon {
  width: 14px;
  margin-right: 5px;
}

/* .info-item > span:nth-child(1) {
  color: rgb(124, 124, 124);
  border-bottom: 1px solid transparent;
  padding-right: 6px;
  font-weight: 400;
} */
.info-item > span {
  flex: 1;
  display: inline-block;
  color: #000;
  font-size: 13px;
  font-weight: 200;
  /* overflow: hidden; */
  /* text-overflow: ellipsis; */
  /* white-space: nowrap; */
  /* max-width: 150px; */
  text-align: left;
}
.info-item > .info-label {
  color: rgb(124, 124, 124) !important;
  border-bottom: 1px solid transparent;
  padding-right: 6px;
  font-weight: 400;
  font-size: 12px;
}
.file_img {
  width: 8vw;
  height: 8vw;
}
.file_img > img {
  width: 100%;
  height: 100%;
  border-radius: 10px;
}
.info_file {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.price_font {
  font-weight: 700 !important;
  font-size: 18px !important;
  color: #1890ff !important;
}

/* Vue 2 兼容语法 */
::v-deep .my-tooltip .ant-tooltip-inner {
  background-color: #fff !important;
  color: #fff !important;
}

::v-deep .ant-tooltip-inner {
  background-color: #fff !important;
  color: #000 !important;
}

.ai-descriptions {
  display: flex;
  width: 226px;
  flex-direction: column;
  gap: 8px;
}

.ai-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px solid #f5f5f5;
}

.ai-item:last-child {
  border-bottom: none;
}

.ai-label {
  font-weight: 500;
  color: #595959;
  font-size: 13px;
  min-width: 80px;
}

.ai-value {
  color: #262626;
  font-size: 13px;
  text-align: right;
  flex: 1;
  margin-left: 12px;
}
::v-deep .ant-modal-mask {
  // background: transparent !important;
}
</style>
