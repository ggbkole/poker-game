<template>
  <!-- <a-card :bordered="false" class="zt-ljbj-list"> -->
  <div class="ztljbj-list" ref="myBox">
    <a-spin :spinning="spinning">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline" @keyup.enter.native="searchQuery">
          <a-row :gutter="24"> </a-row>
        </a-form>
      </div>
      <!-- 查询区域-END -->

      <!-- 操作按钮区域 -->

      <!-- table区域-begin -->
      <div>
        <!-- <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div> -->

        <div
          v-if="disableUpdateUser"
          class="ant-alert ant-alert-info"
          style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
        >
          <!-- {{ disableStatus }} :disableStatus <br />
        {{ disableUpdateUser }} :disableUpdateUser -->
          <div class="info-left" style="display: flex; flex: 1; align-items: center">
            <div class="flex">
              <div class="title">零件列表</div>
              <div class="select">
                <a-radio-group button-style="solid" v-model="currantType" @change="handleChange">
                  <a-radio-button :value="item.value" v-for="item in statusList" :key="item.value">
                    {{ item.title }}
                  </a-radio-button>
                </a-radio-group>
              </div>
            </div>
            <a-input style="width: 150px" allowClear v-model.trim="queryParam.szh" placeholder="试制号" />
            <a-input
              style="width: 150px; margin: 0 10px"
              allowClear
              v-model.trim="queryParam.title"
              placeholder="零件名称"
            />
            <!-- <a-input style="width: 200px; margin: 0 10px" allow-clear v-model="queryParam.name" placeholder="文件名" /> -->
            <j-input
              allowClear
              style="width: 150px; margin-right: 10px"
              placeholder="文件名"
              v-model.trim="queryParam.name"
            ></j-input>
            <a-input
              allowClear
              allow-clear
              style="width: 150px; margin-right: 10px"
              placeholder="加工时长"
              v-model="jgTime1"
            ></a-input>
            <!-- <a-input-number
                        :value="jgTimeInMinutes"
                        @change="onJgTimeChange"
                        placeholder="请输入加工时长(分钟)"
                        :precision="2"
                        :min="0"
                        style="width: 150px; margin-right: 10px"
                      /> -->
            <a-button @click="search" type="primary" icon="">查询</a-button>
            <span style="margin-left: 4px">显示上次加工时长：</span>
            <a-switch v-model="jgTimeShow" />
            <template v-if="!disableStatus">
              <a-dropdown v-if="selectedRowKeys.length > 0">
                <template>
                  <a-menu slot="overlay">
                    <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />批量删除</a-menu-item>
                    <a-menu-item key="2" v-if="username === whiteName" @click="batchRecognize(selectionRows)"
                      ><a-icon type="redo" />批量识别</a-menu-item
                    >
                    <a-menu-item key="2-1" v-if="username === whiteName" @click="batchRecognize(selectionRows, 1)"
                      ><a-icon type="redo" />批量识别stp</a-menu-item
                    >
                    <a-menu-item key="3" v-if="username === whiteName" @click="batchMatch(selectionRows)"
                      ><a-icon type="retweet" />批量匹配</a-menu-item
                    >
                    <a-menu-item key="4" @click="batchDownAllFiles(selectionRows)"
                      ><a-icon type="cloud-download" />批量下载压缩包</a-menu-item
                    >
                  </a-menu>
                </template>
                <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
              </a-dropdown>
            </template>
            <div class="table-operator" style="display: flex"></div>
          </div>
          <div class="info-right" style="width: 68px">
            <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
            <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
            >项
            <a style="margin-left: 24px" @click="onClearSelected">清空</a>
          </div>
        </div>

        <!-- PM账号批量删除 -->
        <div
          v-else
          class="ant-alert ant-alert-info"
          style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
        >
          <!-- {{ disableStatus }} :disableStatus <br />
        {{ disableUpdateUser }} :disableUpdateUser -->
          <div class="info-left" style="display: flex; flex: 1">
            <div class="flex">
              <div class="title">零件列表</div>
              <div class="select">
                <a-radio-group button-style="solid" v-model="currantType" @change="handleChange">
                  <a-radio-button :value="item.value" v-for="item in statusList" :key="item.value">
                    {{ item.title }}
                  </a-radio-button>
                </a-radio-group>
              </div>
            </div>
            <a-input style="width: 150px" allowClear v-model.trim="queryParam.szh" placeholder="试制号" />
            <a-input
              style="width: 150px; margin: 0 10px"
              allowClear
              v-model.trim="queryParam.title"
              placeholder="零件名称"
            />
            <!-- <a-input style="width: 200px; margin: 0 10px" allow-clear v-model="queryParam.name" placeholder="文件名" /> -->
            <j-input
              allowClear
              style="width: 150px; margin-right: 10px"
              placeholder="文件名"
              v-model.trim="queryParam.name"
            ></j-input>
            <a-input
              allowClear
              allow-clear
              style="width: 200px; margin-right: 10px"
              placeholder="加工时长"
              v-model="jgTime1"
            ></a-input>
            <!-- <a-input-number
                        :value="jgTimeInMinutes"
                        @change="onJgTimeChange"
                        placeholder="请输入加工时长(分钟)"
                        :precision="2"
                        :min="0"
                        style="width: 150px; margin-right: 10px"
                      /> -->

            <a-button @click="search" type="primary" icon="">查询</a-button>
            PM账号
            <template v-if="!disableStatus">
              <a-dropdown v-if="selectedRowKeys.length > 0">
                <template>
                  <a-menu slot="overlay">
                    <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />批量删除</a-menu-item>
                    <a-menu-item key="2" v-if="username === whiteName" @click="batchRecognize(selectionRows)"
                      ><a-icon type="redo" />批量识别</a-menu-item
                    >
                    <a-menu-item key="3" v-if="username === whiteName" @click="batchMatch(selectionRows)"
                      ><a-icon type="retweet" />批量匹配</a-menu-item
                    >
                    <a-menu-item key="4" @click="batchDownAllFiles(selectionRows)"
                      ><a-icon type="cloud-download" />批量下载压缩包</a-menu-item
                    >
                  </a-menu>
                </template>
                <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
              </a-dropdown>
            </template>
            <div class="table-operator" style="display: flex"></div>
          </div>
          <div class="info-right">
            <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
            <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
            >项
            <a style="margin-left: 24px" @click="onClearSelected">清空</a>
          </div>
        </div>
        <!-- PM账号end -->
        <!-- dataSource -->
        <a-table
          ref="table"
          size="middle"
          :scroll="{ x: true, y: tableHeight }"
          rowKey="id"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
          class="j-table-force-nowrap"
          @change="handleTableChange"
        >
          <!-- 边框bordered -->
          <!-- <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text, record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img
            v-else
            :src="getImgView(text)"
            :preview="record.id"
            height="25px"
            alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            下载
          </a-button>
        </template> -->

          <template slot="htmlSlot" slot-scope="text">
            <div v-html="text"></div>
          </template>
          <template slot="state" slot-scope="text, record">
            <div>
              <a-icon type="sync" spin v-if="record.cxsbState === 1" style="margin-bottom: 30px" />
              <a-icon type="pause-circle" v-if="record.cxsbState === 2" style="margin-bottom: 30px" />
              <a-icon type="check-circle" v-if="record.cxsbState === 5" style="margin-bottom: 30px" />
              <div>
                <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
                  {{ record.state_dictText }}
                </a-tag>
              </div>
            </div>
          </template>
          <template slot="file" slot-scope="text, record">
            <div style="display: flex">
              <div class="info" style="">
                <!-- {{ text }} -->
                <div class="info-item">
                  <!-- <span class="info-label">名称</span> -->
                  <j-ellipsis :value="record.name" :length="7"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label">编号</span>
                  <j-ellipsis :value="record.bh" :length="10"></j-ellipsis>
                </div>
                <div class="info-item" v-if="false">
                  <span class="info-label">
                    <!-- {{ checkFileExtension(record.threeDFile, ['.pdf', '.jpg', '.png']) ? '2D文件' : '3D文件' }} -->
                    3D文件
                  </span>
                  <!-- <span>{{ record.threeDFile }}</span> -->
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
            <div
              style="display: flex; justify-content: space-between; width: 26vw"
              :class="{ moxin: !disableUpdateUser }"
            >
              <div style="display: flex; align-items: center">
                <div class="file_img">
                  <span v-if="!record && !record" style="font-size: 12px; font-style: italic">无图片</span>
                  <!-- @click="lookPdf(getImgView(record.twoDFile))" -->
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
              <div class="info info_file" style="width: 140px" v-if="disableUpdateUser">
                <div class="info-item">
                  <span class="info-label">表面积(dm²)</span>
                  <j-ellipsis :value="record.bmj" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <span class="info-label">毛坯尺寸(mm) </span>
                  <j-ellipsis :value="record.mpcc" :length="10"></j-ellipsis>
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
                    <template v-if="record.lastJgTime">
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
            <div class="info" style="width: 8vw">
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
                <!-- <tooltip-ellipsis :value="arrayifiedData(record.jd)" :length="10"></tooltip-ellipsis> -->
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
                <!-- <tooltip-ellipsis :value="beizhuFilter(record.bzyq)" :length="10"></tooltip-ellipsis> -->
              </div>
            </div>
          </template>

          <template slot="bjxx" slot-scope="text, record">
            <div class="info" style="width: 11vw">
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
              <template v-if="disableUpdateUser">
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
              </template>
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
              <!-- <div class="info-item"></div> -->
            </div>
          </template>
          <template slot="fy" slot-scope="text, record">
            <div class="info" style="width: 5vw">
              <div class="info-item" v-for="item in record.fymxList" :key="item.id">
                <div class="info-icon"></div>
                <!-- <span class="info-label">(元)</span> -->
                <span class="info-label">{{ item.name }}(元)</span>
                <!-- <j-ellipsis :value="String(item.fy)" :length="10"></j-ellipsis> -->
                <!-- <j-ellipsis :value="String(NumberToFixed(item.fy / record.num))" :length="10"></j-ellipsis> -->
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
            <!-- PM账号 -->
            <template v-if="!disableUpdateUser">
              <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                <a>删除</a>
              </a-popconfirm>
            </template>
            <!-- 其他账号 -->
            <template v-else>
              <!-- <a @click="handleEdit(record)">编辑</a> -->
              <a @click="handleModelEdit(record)">完善报价</a>
              <!--  trigger="click" -->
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
                      <div>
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

              <!-- <a-divider type="vertical" /> -->
              <a-dropdown>
                <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
                <a-menu slot="overlay">
                  <!-- <a-menu-item>
                <a @click="handleEdit(record)">编辑</a>
              </a-menu-item> -->
                  <a-menu-item key="1">
                    <a @click="handleDetail(record)">详情</a>
                  </a-menu-item>

                  <template v-if="username === whiteName">
                    <a-menu-item key="2" :disabled="!!record.cxsbState" @click="ReIdentification(record)">
                      重新识别
                      <!-- <a>重新识别</a> -->
                    </a-menu-item>
                    <a-menu-item key="2-1" :disabled="!!record.cxsbState" @click="ReIdentification(record, 1)">
                      重新识别stp
                    </a-menu-item>
                    <a-menu-item key="3" @click="ReMatch(record)"> 重新匹配 </a-menu-item>
                  </template>
                  <a-menu-item v-if="!disableStatus" key="4">
                    <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                      <a>删除</a>
                    </a-popconfirm>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
            </template>
          </span>
        </a-table>
      </div>

      <zt-ljbj-modal ref="modalForm" @ok="modalFormOk"></zt-ljbj-modal>
      <ZtLjbjDetails ref="ZtLjbjDetailsRef" @preview="preview"> </ZtLjbjDetails>
    </a-spin>
  </div>
  <!-- </a-card> -->
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtLjbjModal from './module/ZtLjbjModal.vue'
import ZtLjbjDetails from './module/ZtLjbjDetails.vue'
import { filterMultiDictText, filterDictTextByCache } from '@/components/dict/JDictSelectUtil'
import { ajaxGetDictItems } from '@api/api'
import { httpAction, getAction, downFile } from '@/api/manage'
import { whiteName } from '@/utils/util'
import { floor, divide } from 'lodash'
import { SuperQuery } from '@/utils/superQueryUtil'
import { postAction } from '../../api/manage'
import { downAllFiles } from '@/utils/zipUtils'
console.log('SuperQuery', SuperQuery)
export default {
  name: 'ZtLjbjList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtLjbjModal,
    ZtLjbjDetails,
  },
  props: {
    disableStatus: {
      type: Boolean,
      default: false,
    },
    disableUpdateUser: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      whiteName,
      description: '零件报价附表管理页面',
      disableMixinCreated: true,
      jgTime1: '',
      jgTimeShow: false,
      spinning: false,
      queryParam: {
        szh: '',
        title: '',
        name: '',
      },
      // 表头
      columnsDefalut: [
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
          title: '状态',
          align: 'center',
          dataIndex: 'state_dictText',
          scopedSlots: { customRender: 'state' },
        },
        {
          // width: 250,
          width: 252,
          title: '报价信息',
          align: 'center',
          dataIndex: 'bjxx',
          width: '11vw',
          width: this.vwToPx(11),
          scopedSlots: { customRender: 'bjxx' },
        },
        {
          title: '模型/图纸',
          align: 'center',
          dataIndex: 'bmclmc',
          // width: 483,
          width: this.vwToPx(26),
          // width: '27vw',
          scopedSlots: { customRender: 'imgSlot' },
        },
        {
          title: '加工要求',
          align: 'center',
          dataIndex: 'jgyq',
          width: '11vw',
          width: this.vwToPx(10),
          scopedSlots: { customRender: 'jgyq' },
        },
        {
          // title: '费用（元）',
          // title: '总费用（单价）',
          title: '费用（单价）',
          align: 'center',
          dataIndex: 'fy',
          width: 197,
          // width: '8vw',
          width: this.vwToPx(8),
          scopedSlots: { customRender: 'fy' },
        },
        {
          title: '占比（%）',
          dataIndex: 'zb',
          // width: 80,
          // width: '8vw',
          width: this.vwToPx(8),
          scopedSlots: { customRender: 'zb' },
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 100,
          scopedSlots: { customRender: 'action' },
        },
      ],
      ipagination: {
        current: 1,
        pageSize: 50,
        pageSizeOptions: ['10', '20', '30', '50'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      bjztColor: {
        0: '', //未开始报价
        // '1': '#f50', //未解析
        1: '#87d068b0',
        // '2': '#87d068b0', //自动报价完成
        2: '#87d068', //人工审核完成
        // '2': '#87d068b0', //自动报价完成
      },
      url: {
        list: '/ZtKhBj/ztLjbj/list',
        delete: '/ZtKhBj/ztLjbj/delete',
        deleteBatch: '/ZtKhBj/ztLjbj/deleteBatch',
        exportXlsUrl: '/ZtKhBj/ztLjbj/exportXls',
        importExcelUrl: 'ZtKhBj/ztLjbj/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      statusList: [],
      currantType: '',
      currentAiData: {},
      tableHeight: 400, //
    }
  },
  created() {
    this.getSuperFieldList()
    this.getDictList()
  },
  computed: {
    // 将秒转换为分钟显示
    jgTimeInMinutes() {
      return this.queryParam.jgTime ? (Number(this.queryParam.jgTime) / 60).toFixed(2) : 0
    },
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    username() {
      return this.$store.state.user.info.username
    },
    columns() {
      return this.disableUpdateUser
        ? this.columnsDefalut
        : [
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
              title: '状态',
              align: 'center',
              width: 100,
              dataIndex: 'state_dictText',
              scopedSlots: { customRender: 'state' },
            },
            {
              // width: 250,
              title: '报价信息',
              align: 'center',
              width: 250,
              dataIndex: 'bjxx',
              scopedSlots: { customRender: 'bjxx' },
            },
            {
              title: '模型/图纸',
              align: 'center',
              dataIndex: 'bmclmc',
              scopedSlots: { customRender: 'imgSlot' },
            },
            {
              title: '操作',
              dataIndex: 'action',
              align: 'center',
              fixed: 'right',
              width: 100,
              scopedSlots: { customRender: 'action' },
            },
          ]
    },
  },
  watch: {
    dataSource: {
      handler(val) {
        this.$emit('dataSource', val)
      },
      deep: true,
    },
  },
  mounted() {
    this.getTableHeight()
    window.addEventListener('resize', this.getTableHeight)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.getTableHeight)
  },
  methods: {
    async batchDownAllFiles(rows) {
      try {
        this.spinning = true
        const list = rows
        // const list = rows.filter((item) => item.jgTime === 0)
        // console.log('list', list.length)
        await downAllFiles(list)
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
    search() {
      if (this.jgTime1) {
        this.queryParam.jgTime = Number(this.jgTime1) * 60
      } else {
        this.queryParam.jgTime = ''
      }
      this.init(1)
    },
    getTableHeight() {
      this.$nextTick(() => {
        this.tableHeight = this.$refs.myBox.offsetHeight - 106.5 - 65
        console.log('disableStatus')
        if (!this.disableUpdateUser) {
          this.tableHeight = this.$refs.myBox.offsetHeight - 106.5
        }
      })
    },
    init(num, szh, title) {
      const ztbjId = window.localStorage.getItem('zttlBjdId')
      if (ztbjId) {
        this.zttlBjdId = ztbjId
      }
      this.queryParam.mainId = this.zttlBjdId
      this.extraQueryParam.QueryParam = []
      console.log('111111111111111', !['0', '1', '2'].includes(this.currantType))
      if (!['0', '1', '2'].includes(this.currantType)) {
        console.log(1111)
        this.extraQueryParam.QueryParam.push(
          SuperQuery.queryItem('state', '0,1,2', SuperQuery.FieldType.String, SuperQuery.FieldRule.在xx中)
        )
        // this.extraQueryParam.QueryParam.push(
        //   SuperQuery.queryItem('jgTime', '300', SuperQuery.FieldType.String, SuperQuery.FieldRule.大于)
        // )

        this.extraQueryParam.QueryParam.MatchType = SuperQuery.QueryType.and
      } else {
        console.log(22222)
        this.extraQueryParam.QueryParam = []
        this.extraQueryParam.MatchType = ''
      }
      // 刷新的时候 默认为1页面开始
      this.handleSuperQuery(null, null, num)
      // this.loadData(0)
      // this.getSuperFieldList()
    },
    handleSuperQuery(params, matchType, num) {
      //高级查询方法  2025-09-02 增加高级查询
      if (!params) {
        this.superQueryFlag = false
        if (this.extraQueryParam.QueryParam.length > 0) {
          let arr = [
            SuperQuery.getSuperQueryObj(
              this.extraQueryParam.MatchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
              ...this.extraQueryParam.QueryParam
            ),
          ]
          this.superQueryParams = JSON.stringify(arr)
        }
      } else {
        this.superQueryFlag = true
        let arr = [
          SuperQuery.getSuperQueryObj(
            this.extraQueryParam.MatchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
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
    NumberToFixed(value) {
      if (isFinite(value)) {
        return value.toFixed(2)
      } else {
        return 0
      }
    },
    handleExportXls(fileName) {
      if (!fileName || typeof fileName != 'string') {
        fileName = '导出文件'
      }
      let param = this.getQueryParams()
      if (this.selectedRowKeys && this.selectedRowKeys.length > 0) {
        param['selections'] = this.selectedRowKeys.join(',')
      }
      downFile(this.url.exportXlsUrl, param, 'get').then((data) => {
        if (!data) {
          this.$message.warning('文件下载失败')
          return
        }
        if (typeof window.navigator.msSaveBlob !== 'undefined') {
          window.navigator.msSaveBlob(
            new Blob([data], {
              type: 'application/vnd.ms-excel',
            }),
            fileName + '.xls'
          )
        } else {
          let url = window.URL.createObjectURL(
            new Blob([data], {
              type: 'application/vnd.ms-excel',
            })
          )
          let link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', fileName + '.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) //下载完成移除元素
          window.URL.revokeObjectURL(url) //释放掉blob对象
          delete this.queryParam['sszrq']
        }
      })
    },
    handleDetail(item) {
      this.$refs.ZtLjbjDetailsRef.title = '报价详情'
      this.$refs.ZtLjbjDetailsRef.edit(item)
    },
    batchMatch(rows) {
      console.log('rows', rows)
      const keys = rows
        .filter((item) => {
          return !item.cxsbState
          // return true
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
          this.$message.success(res.message)
          this.selectedRowKeys = []
          this.selectionRows = []
          console.log('res', res)
          // this.loadData()
          this.init()
        }
      })
    },
    ReMatch(item) {
      getAction('/ZtKhBj/ztLjbj/rematchBj?id=' + item.id).then((res) => {
        if (res.success) {
          this.$message.success(res.message)
          console.log('res', res)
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
      console.log('keys', keys.join(','))
      // postAction('/ZtKhBj/ztLjbj/batchRecognize?ids=' + keys.join(',')).then((res) => {
      postAction(`/ZtKhBj/ztLjbj/batchRecognize?ids=${keys.join(',')}&sbType=${sbType}`).then((res) => {
        if (res.success) {
          console.log('res', res)
          this.selectedRowKeys = []
          this.selectionRows = []
          this.loadData()
        }
      })
    },
    ReIdentification(item, sbType = 0) {
      // postAction('/ZtKhBj/ztLjbj/recognize?id=' + item.id).then((res) => {
      postAction(`/ZtKhBj/ztLjbj/recognize?id=${item.id}&sbType=${sbType}`).then((res) => {
        if (res.success) {
          console.log('res', res)
          this.loadData()
        }
      })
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
      var params = this.getQueryParams() //查询条件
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
    // 点击图片预览
    preview(item, previewShow, twoFile) {
      this.$emit('preview', item, previewShow, twoFile) // 预览
    },
    // 数据处理
    filterData(item) {
      if (item.tuzFile) {
        item.mc = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
        item.twoDFile = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
      }
      if (item.files) {
        item.threeDFileLst = item.files.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
      }
      if (item.sbJson) {
        const tuzhi = this.showTooltip(null, item)
        if (tuzhi && tuzhi.idCode) {
          item.idCode = tuzhi.idCode
        } else {
          item.idCode = ''
        }
      }
    },
    // calculatePercentage(fy, dj) {
    //   // 单价
    //   // return floor(floor(divide(fy, dj), 3) * 100, 2)
    //   // return (floor(divide(fy, dj), 3) * 100).toFixed(2)
    //   // const value = (divide(fy, dj).toFixed(2) * 100).toFixed(2)

    //   if (typeof fy !== 'number' || typeof dj !== 'number' || dj === 0) {
    //     return 0
    //   }
    //   const value = divide(fy, dj)
    //   if (value === 'NaN' || value === 'Infinity') {
    //     return 0
    //   } else {
    //     return value
    //   }
    // },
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
    arrayifiedData(value) {
      if (!value) return ['']
      const data = JSON.parse(value)
      return Object.entries(data).map(([key, value]) => {
        return key + ':' + value
      })
    },
    beizhuFilter(value) {
      if (!value) return ['']
      return JSON.parse(value)
    },
    handleChange() {
      this.queryParam.state = this.currantType
      this.selectedRowKeys = []
      this.selectionRows = []
      this.ipagination.current = 1
      // this.loadData()
      this.init()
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
    getAiData(sbJson, field) {
      try {
        const obj = JSON.parse(sbJson)
        const tuZhi = obj.tuZhi || {}
        return tuZhi[field] || ''
      } catch (error) {
        console.error('解析AI数据失败:', error)
        return ''
      }
    },
    showTooltip(event, record) {
      try {
        const obj = JSON.parse(record.sbJson)
        this.currentAiData = {}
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
        }
        if (this.currentAiData.mat) {
          this.currentAiData.mat = this.currentAiData.mat.split(',')
        }
        return obj.tuZhi
      } catch (error) {
        console.error('解析AI数据失败:', error)
      }
    },
    handleModelEdit(item) {
      this.$emit('handleModelEdit', item)
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'state', text: '状态', dictCode: 'bjzt' })
      fieldList.push({ type: 'Text', value: 'files', text: '文件列表', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cl', text: '材料', dictCode: 'zt_clcb,czmc,czmc' })
      fieldList.push({ type: 'string', value: 'bmcl', text: '表面处理', dictCode: 'zt_bmcl,name,name' })
      fieldList.push({ type: 'string', value: 'rcl', text: '热处理', dictCode: 'zt_rcl,type,type' })
      fieldList.push({ type: 'string', value: 'jc', text: '机床', dictCode: 'zt_jccb,xh,xh' })
      fieldList.push({ type: 'string', value: 'jd', text: '精度', dictCode: 'zt_jdcb,type,type' })
      fieldList.push({ type: 'string', value: 'bmccd', text: '表面粗糙度', dictCode: 'zt_ccd,type,type' })
      fieldList.push({ type: 'int', value: 'num', text: '数量', dictCode: '' })
      fieldList.push({ type: 'double', value: 'sjtj', text: '实际体积（cm3）', dictCode: '' })
      fieldList.push({ type: 'double', value: 'bmj', text: '表面积(dm²)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'mpcc', text: '毛坯尺寸(mm)', dictCode: '' })
      fieldList.push({ type: 'int', value: 'jgTime', text: '毛坯尺寸(mm)', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped lange="less">
@import '~@assets/less/common.less';
.zt-ljbj-list {
  /* height: calc(100vh - 52px - 59px - 93px - 12px); */
  /* height: calc(100vh - 52px - 59px - 93px - 12px - 24px - 112px - 24px); */
  /* height: calc(100vh - 52px - 59px - 93px - 12px - 24px - 112px - 24px); */
  /* overflow: auto; */
}
.flex {
  display: flex;
  align-items: center;
}
.title {
  padding-left: 10px;
  /* margin-bottom: 10px; */
  margin-right: 10px;
  font-weight: 700;
  font-size: 16px;
  border-left: 4px solid #1890ff;
}
.select {
  margin-right: 10px;
  /* margin-bottom: 10px; */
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
.img {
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
  /* max-width: 200px; */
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
.moxin {
  justify-content: center !important;
  width: 56vw !important;
  width: 50vw !important;
}
</style>

