<template>
  <div class="home">
    <div class="container">
      <div class="right_box_operation">
        <!-- 操作区域 -->
        <div class="form">
          <div class="form_content">
            <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
              <a-row>
                <a-col :span="12" v-if="false">
                  <a-form-model-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="state">
                    <j-dict-select-tag
                      disabled
                      type="list"
                      v-model="model.state"
                      dictCode="bjzt"
                      placeholder="请选择状态"
                    />
                  </a-form-model-item>
                </a-col>
                <!-- <a-col :span="12">
                  <a-form-model-item label="文件列表" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="files">
                    <j-upload v-model="model.files"></j-upload>
                  </a-form-model-item>
                </a-col> -->
                <a-col :span="12">
                  <a-form-model-item label="零件名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cl">
                    <a-input :disabled="ljDisable" v-model="model.title" placeholder="请输入材质名称"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="试制号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
                    <a-input v-model="model.szh" :disabled="ljDisable" placeholder="请输入材质名称"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="材料" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cl">
                    <div style="display: flex; align-items: center; gap: 10px">
                      <j-dict-select-tag
                        disabled
                        @change="getDictCode"
                        type="list"
                        v-model="model.cl"
                        dictCode="zt_clcb,czmc,id"
                        placeholder="请选择材料"
                      />
                      <a-button size="small" @click="openModal('cl')" :disabled="ljDisable">选择</a-button>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="表面处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
                    <div style="display: flex; align-items: center; gap: 10px">
                      <j-dict-select-tag
                        disabled
                        type="list"
                        v-model="model.bmcl"
                        dictCode="zt_bmcl,name,id"
                        placeholder="请选择表面处理"
                      />
                      <a-button size="small" @click="openModal('bmcl')" :disabled="ljDisable">选择</a-button>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="热处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rcl">
                    <div style="display: flex; align-items: center; gap: 10px">
                      <j-dict-select-tag
                        disabled
                        type="list"
                        v-model="model.rcl"
                        dictCode="zt_rcl,type,id"
                        placeholder="请选择热处理"
                      />
                      <a-button size="small" @click="openModal('rcl')" :disabled="ljDisable">选择</a-button>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="机床" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jc">
                    <div style="display: flex; align-items: center; gap: 10px">
                      <a-select disabled v-model="model.jc" placeholder="请选择机床">
                        <a-select-option :value="item.id" v-for="item in selectList" :key="item.id">
                          {{ item.xh }}
                        </a-select-option>
                      </a-select>
                      <!-- {{ model.jc }} -->
                      <a-button size="small" @click="openModal('jc')" :disabled="ljDisable">选择</a-button>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="精度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jd">
                    <div style="display: flex; align-items: center; gap: 10px">
                      <j-dict-select-tag
                        disabled
                        type="list"
                        v-model="model.jd"
                        dictCode="zt_jdcb,type,id"
                        placeholder="请选择精度"
                      />
                      <a-button size="small" @click="openModal('jd')" :disabled="ljDisable">选择</a-button>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="表面粗糙度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmccd">
                    <div style="display: flex; align-items: center; gap: 10px">
                      <j-dict-select-tag
                        disabled
                        type="list"
                        v-model="model.bmccd"
                        dictCode="zt_ccd,type,id"
                        placeholder="请选择表面粗糙度"
                      />
                      <a-button size="small" @click="openModal('bmccd')" :disabled="ljDisable">选择</a-button>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="num">
                    <a-input-number
                      :disabled="ljDisable"
                      :min="1"
                      v-model="model.num"
                      placeholder="请输入数量"
                      style="width: 100%"
                    />
                  </a-form-model-item>
                </a-col>
                <!-- <a-col :span="12">
                  <a-form-model-item label="实际体积（cm3）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sjtj">
                    <a-input-number
                      disabled
                      v-model="model.sjtj"
                      placeholder="请输入实际体积（cm3）"
                      style="width: 100%"
                    />
                  </a-form-model-item>
                </a-col> -->
                <a-col :span="12">
                  <a-form-model-item label="表面积(dm²)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmj">
                    <a-input-number
                      :disabled="ljDisable"
                      v-model="model.bmj"
                      placeholder="请输入表面积(dm²)"
                      style="width: 100%"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item
                    label="毛坯尺寸(mm)"
                    :labelCol="{
                      xs: { span: 24 },
                      sm: { span: 8 },
                    }"
                    :wrapperCol="{
                      xs: { span: 24 },
                      sm: { span: 16 },
                    }"
                    prop="mpcc"
                  >
                    <a-input-group compact>
                      <a-input
                        :disabled="ljDisable"
                        v-model="model.mpccLength"
                        placeholder="长"
                        style="width: 20%"
                        @input="updateMpcc"
                      />
                      <a-input
                        style="
                          width: 10%;
                          text-align: center;
                          background-color: #fafafa;
                          border-left: 0;
                          border-right: 0;
                          pointer-events: none;
                        "
                        placeholder="x"
                        disabled
                      />
                      <a-input
                        :disabled="ljDisable"
                        v-model="model.mpccWidth"
                        placeholder="宽"
                        style="width: 20%; border-left: 0; border-right: 0"
                        @input="updateMpcc"
                      />
                      <a-input
                        style="
                          width: 10%;
                          text-align: center;
                          background-color: #fafafa;
                          border-left: 0;
                          border-right: 0;
                          pointer-events: none;
                        "
                        placeholder="x"
                        disabled
                      />
                      <a-input
                        :disabled="ljDisable"
                        v-model="model.mpccHeight"
                        placeholder="高"
                        style="width: 20%; border-left: 0"
                        @input="updateMpcc"
                      />
                    </a-input-group>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="加工时长(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgTime">
                    <a-popover
                      title="加工时长(分钟)"
                      placement="left"
                      v-if="model.ljJgccList && model.ljJgccList.length"
                    >
                      <template slot="content">
                        <div class="ai-descriptions">
                          <div class="ai-item" v-for="item in model.ljJgccList" :key="item.id">
                            <span class="ai-label">{{ item.name }}:</span>
                            <j-ellipsis
                              class="ai-value"
                              :value="jgTimeInMinutesShow(item.jgTime) + ' 分钟'"
                              :length="20"
                            ></j-ellipsis>
                          </div>
                          <!-- <div class="ai-item">
                            <span class="ai-label">试制号:</span>
                            <j-ellipsis class="ai-value" :value="22222" :length="20"></j-ellipsis>
                          </div> -->
                        </div>
                      </template>
                      <a-input-number
                        :disabled="ljDisable"
                        :value="jgTimeInMinutes"
                        @change="onJgTimeChange"
                        placeholder="请输入加工时长(分钟)"
                        :precision="2"
                        :min="0"
                        style="width: 100%"
                      />
                    </a-popover>
                    <template v-else>
                      <a-input-number
                        :value="jgTimeInMinutes"
                        @change="onJgTimeChange"
                        :disabled="ljDisable"
                        placeholder="请输入加工时长(分钟)"
                        :precision="2"
                        :min="0"
                        style="width: 100%"
                      />
                    </template>
                  </a-form-model-item>
                  <!-- <a-form-model-item label="加工时长(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgTime">
                    <a-input-number
                      :value="jgTimeInMinutes"
                      @change="onJgTimeChange"
                      placeholder="请输入加工时长(分钟)"
                      :precision="2"
                      :min="0"
                      style="width: 100%"
                    />
                  </a-form-model-item> -->
                </a-col>
              </a-row>
            </a-form-model>
            <div class="flex-center">
              <a-button type="primary" :disabled="disableStatus" @click="computeBj()" style="margin-bottom: 6px">
                计算价格</a-button
              >
              <!-- <a-button type="primary" @click="submitForm(true)" style="margin-bottom: 6px;"> 计算价格并保存</a-button> -->
            </div>
          </div>

          <div class="price">
            <div class="cost-table">
              <!-- <div class="price2">
                <a-button type="primary" @click="changeTu" style="margin-bottom: 6px;margin-left: 1vw;">
                  切换图纸</a-button
                >
                <a-button type="primary" @click="submitForm(true)" style="margin-bottom: 6px;"> 计算价格</a-button>
              </div> -->
              <!-- 总价 -->
              <!-- <div class="cost-row total-row">
                <div class="cost-item" style="width: 100%">
                  <span class="cost-label">单价(元)</span>
                  <span class="cost-value highlight">{{ this.model.dj }}</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item" style="width: 100%">
                  <span class="cost-label">总价(元)</span>
                  <span class="cost-value highlight">{{ this.model.zfy.toFixed(2) }}</span>
                </div>
              </div> -->
              <div>
                <a-table :columns="columns" :data-source="model.fymxList" :pagination="false" rowKey="number">
                  <span slot="name" slot-scope="text">{{ text }}</span>
                  <template slot="fy" slot-scope="text"> {{ text }} ({{ NumberToFixed(text / model.num) }})</template>
                </a-table>
              </div>
              <!-- <div class="cost-row">
                <div class="cost-item">
                  <span class="cost-label">材料费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item zero-value">
                  <span class="cost-label">表处费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item zero-value">
                  <span class="cost-label">热处费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item">
                  <span class="cost-label">机加费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item">
                  <span class="cost-label">人工费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item">
                  <span class="cost-label">其他费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div>

              <div class="cost-row total-row">
                <div class="cost-item">
                  <span class="cost-label">管理费&利润(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item zero-value">
                  <span class="cost-label">数量折扣(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div> -->
            </div>

            <div class="order" style="padding-top: 5px">
              <div>
                <div>
                  <span class="cost-label">单价(元)</span>
                  <span class="cost-value highlight">{{ this.model.dj }}</span>
                </div>
                <div style="display: flex; justify-content: space-between; align-items: center; gap: 10px">
                  <span class="cost-label">最终成交单价(元)</span>
                  <template v-if="disableStatus">
                    <span class="cost-value highlight editable-price">
                      {{ model.zzJg ? NumberToFixed(this.model.zzJg) : NumberToFixed(this.model.dj) }}
                    </span>
                  </template>
                  <template v-else>
                    <span v-if="!isEditingPrice" class="cost-value highlight editable-price" @click="startEditPrice">
                      {{ model.zzJg ? NumberToFixed(this.model.zzJg) : NumberToFixed(this.model.dj) }}
                    </span>
                    <div v-else style="display: flex; align-items: center; gap: 8px">
                      <a-input-number
                        v-model="model.zzJg"
                        @blur="editDone"
                        ref="priceInput"
                        placeholder="最终成交价"
                        :min="0"
                        :step="0.1"
                        :precision="2"
                        style="width: 120px"
                      />
                    </div>
                  </template>
                </div>
              </div>
              <div>
                <div>
                  <span class="cost-label">总价(元)</span>
                  <span class="cost-value highlight">{{ NumberToFixed(this.model.zfy) }}</span>
                </div>
                <div>
                  <span class="cost-label">最终成交总价(元)</span>
                  <span class="cost-value highlight">
                    {{ model.zzJg ? NumberToFixed(this.model.zzJg * model.num) : NumberToFixed(this.model.zfy) }}
                    <!-- {{ NumberToFixed(model.zzJg * model.num) }} -->
                  </span>
                </div>
              </div>
              <!-- state 为1 得时候禁用（派单状态） -->
              <div style="display: flex; justify-content: flex-end; flex-direction: row" v-if="!disableStatus">
                <template v-if="visibleConfirm">
                  <a-popconfirm
                    title="是否要保存价格？"
                    :visible="visibleConfirm"
                    ok-text="是"
                    cancel-text="否"
                    @confirm="confirmSubmit"
                    @cancel="cancelSubmit"
                  >
                    <a-button
                      :disabled="Number(model.dj) ? false : true"
                      style="width: 88px; height: 32px"
                      type="primary"
                      >保存</a-button
                    >
                  </a-popconfirm>
                </template>
                <a-button
                  v-else
                  :disabled="Number(model.dj) ? false : true"
                  style="width: 88px; height: 32px"
                  type="primary"
                  @click="finishEditPrice"
                  >保存</a-button
                >
                <a-button
                  v-if="username === whiteName"
                  style="width: 88px; height: 32px; margin-left: 10px"
                  type="primary"
                  @click="roleUpdateBj()"
                  >仅修改</a-button
                >
              </div>
              <!-- 人工审核状态下 kfadmin可以仅修改-->
              <div style="display: flex; justify-content: flex-end; flex-direction: row" v-else>
                <template v-if="username === whiteName">
                  <template v-if="visibleConfirm">
                    <a-popconfirm
                      title="是否要保存价格？"
                      :visible="visibleConfirm"
                      ok-text="是"
                      cancel-text="否"
                      @confirm="confirmSubmit"
                      @cancel="cancelSubmit"
                    >
                      <a-button
                        :disabled="Number(model.dj) ? false : true"
                        style="width: 88px; height: 32px"
                        type="primary"
                        >保存</a-button
                      >
                    </a-popconfirm>
                  </template>
                  <a-button
                    v-else
                    :disabled="Number(model.dj) ? false : true"
                    style="width: 88px; height: 32px"
                    type="primary"
                    @click="finishEditPrice"
                    >保存</a-button
                  >
                  <a-button
                    v-if="username === whiteName"
                    style="width: 88px; height: 32px; margin-left: 10px"
                    type="primary"
                    @click="roleUpdateBj()"
                    >仅修改</a-button
                  >
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 选择弹框 -->
    <a-modal
      title="选择"
      :width="currentRef === 'cl' ? '1400px' : '1200px'"
      :zIndex="1002"
      :visible="dialogVisible"
      @cancel="handleCancel"
      :dialogStyle="{
        top: '2.5vh',
      }"
      @ok="handleOk"
    >
      <!-- 材料成本 -->
      <MaterialCost v-if="currentRef === 'cl'" ref="clRef" :Reuse="true" />
      <!-- 表面处理 -->
      <SurfaceTreatmentCost v-if="currentRef === 'bmcl'" ref="bmclRef" :Reuse="true" />
      <!-- 热处理 -->
      <HeatTreatmentCost v-if="currentRef === 'rcl'" ref="rclRef" :Reuse="true" />
      <!-- 精度成本 -->
      <PrecisionCost v-if="currentRef === 'jd'" ref="jdRef" :Reuse="true" />
      <!-- 粗糙度 -->
      <RoughnessCost v-if="currentRef === 'bmccd'" ref="bmccdRef" :Reuse="true" />
      <!-- 机床 -->
      <MachineCost :selectList="selectList" v-if="currentRef === 'jc'" ref="jcRef" :Reuse="true" />
    </a-modal>
  </div>
</template>
<script>
import { ModelStl } from 'vue-3d-model'

import AllPreview from '../../components/common/AllPreview.vue'
import MaterialCost from '@views/cncQuotation/MaterialCost/MaterialCost.vue' //材料成本
import SurfaceTreatmentCost from '@views/cncQuotation/SurfaceTreatmentCost/SurfaceTreatmentCost.vue' //表面处理
import HeatTreatmentCost from '@views/cncQuotation/HeatTreatmentCost/HeatTreatmentCost.vue' //热处理
import PrecisionCost from '@views/cncQuotation/PrecisionCost/PrecisionCost.vue' //精度成本
import RoughnessCost from '@views/cncQuotation/RoughnessCost/RoughnessCost.vue' //粗糙度
import MachineCost from '@/views/cncQuotation/MachineCost/MachineCostSelect.vue'
import { httpAction, getAction } from '@/api/manage'
import { toFixed, whiteName } from '@/utils/util'
export default {
  name: 'PreviewFile',
  components: {
    ModelStl,
    AllPreview,
    MaterialCost,
    MachineCost,
    SurfaceTreatmentCost,
    HeatTreatmentCost,
    PrecisionCost,
    RoughnessCost,
  },
  props: {
    visible: {
      type: Boolean,
      default: false,
    },
    urlArr: {
      type: Array,
      default() {
        return []
      },
      required: false,
    },
    disableStatus: {
      type: Boolean,
      default: false,
    },
    ljDisable: {
      // 零件的报价信息禁用
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      whiteName,
      currentRef: '',
      refsMap: {
        // 材料
        cl: {
          fieId: 'cl',
          ref: 'clRef',
        },
        // 表面处理
        bmcl: {
          fieId: 'bmcl',
          ref: 'bmclRef',
        },
        // 热处理
        rcl: {
          fieId: 'rcl',
          ref: 'rclRef',
        },
        // 精度
        jd: {
          fieId: 'jd',
          ref: 'jdRef',
        },
        // 粗糙度
        bmccd: {
          fieId: 'bmccd',
          ref: 'bmccdRef',
        },
        jc: {
          fieId: 'jc',
          ref: 'jcRef',
        },
      },
      dialogVisible: false,
      visible2: false,
      visibleConfirm: false,
      computeBjFlag: false,
      searchText: '',
      url: '',
      model: {
        bmList: [{}],
        rclList: [{}],
        fymxList: [],
        zzJg: '',
        mpccLength: '', // 毛坯尺寸-长
        mpccWidth: '', // 毛坯尺寸-宽
        mpccHeight: '', // 毛坯尺寸-高
      },
      value: '',
      swapShow: true,
      isEditingPrice: false,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 9 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 },
      },
      columns: [
        {
          dataIndex: 'name',
          title: '名称',
          align: 'center',
          slots: { title: 'customTitle' },
          scopedSlots: { customRender: 'name' },
          width: 120,
        },
        {
          title: '总费用（单价）',
          align: 'center',
          dataIndex: 'fy',
          scopedSlots: { customRender: 'fy' },
        },
        {
          title: '计算公式',
          align: 'center',
          dataIndex: 'jsgsInfo',
        },
        {
          title: '计算过程',
          align: 'center',
          dataIndex: 'jsgs',
        },
        {
          title: '备注',
          align: 'center',
          dataIndex: 'bz',
        },
      ],
      validatorRules: {
        czlx: [{ type: 'date', required: true, message: '请输入数量', trigger: 'change' }],
        cl: [{ required: true, message: '请选择材料', trigger: 'change' }],
        bmcl: [{ required: true, message: '请选择表面处理', trigger: 'change' }],
        jc: [{ required: true, message: '请选择机床', trigger: 'change' }],
        jd: [{ required: true, message: '请选择精度', trigger: 'change' }],
        bmccd: [{ required: true, message: '请选择表面粗糙度', trigger: 'change' }],
        num: [{ required: true, message: '请输入数量', trigger: 'blur' }],
      },
      url: {
        add: '/ZtKhBj/ztLjbj/add',
        count: '/ZtKhBj/ztLjbj/updateBj',
        compute: '/ZtKhBj/ztLjbj/computeBj',
        edit: '/ZtKhBj/ztLjbj/edit',
        queryById: '/ZtKhBj/ztLjbj/queryById',
        updateFinalPrice: '/ZtKhBj/ztLjbj/updateFinalPrice',
      },
      selectList: [],
      // formItemLayout,
      // formTailLayout,
      // form: this.$form.createForm(this, { name: 'dynamic_rule' })
    }
  },
  computed: {
    // 将秒转换为分钟显示
    jgTimeInMinutes() {
      return this.model.jgTime ? (Number(this.model.jgTime) / 60).toFixed(2) : 0
    },
    username() {
      return this.$store.state.user.info.username
    },
  },
  watch: {
    // 监听mpcc值变化，自动分解到三个输入框
    'model.mpcc': {
      handler(newVal) {
        if (newVal && typeof newVal === 'string' && newVal.includes('x')) {
          const parts = newVal.split('x')
          if (parts.length === 3) {
            this.model.mpccLength = parts[0] || ''
            this.model.mpccWidth = parts[1] || ''
            this.model.mpccHeight = parts[2] || ''
          }
        }
      },
      immediate: true,
    },
  },
  methods: {
    roleUpdateBj() {
      this.isEditingPrice = false
      if (this.model.szh.includes('错误')) {
        this.$message.warning('请检查试制号')
        return
      }
      // 调用接口保存数据
      this.submitForm(true, true)
    },
    // 更新毛坯尺寸组合值
    updateMpcc() {
      const { mpccLength, mpccWidth, mpccHeight } = this.model
      if (mpccLength && mpccWidth && mpccHeight) {
        this.model.mpcc = `${mpccLength}x${mpccWidth}x${mpccHeight}`
      } else {
        this.model.mpcc = ''
      }
    },
    openModal(tpye) {
      this.dialogVisible = true
      this.currentRef = tpye
      this.$nextTick(() => {
        const dom = this.refsMap[this.currentRef]
        this.$refs[dom.ref].selectedRowKeys = []
        this.$refs[dom.ref].selectionRows = []
        if (tpye === 'jc') {
          this.$refs[dom.ref].dataSource = []
        }
      })
    },
    handleOk() {
      console.log('this.currentRef', this.currentRef)
      const dom = this.refsMap[this.currentRef]
      const keys = this.$refs[dom.ref].selectedRowKeys
      const Rows = this.$refs[dom.ref].selectionRows

      if (keys.length) {
        this.model[dom.fieId] = keys[0]
        // this.model[dom.fieId + '_dictText'] = Rows[0].czmc
        console.log('this.model', this.model[dom.fieId])
        if (this.currentRef === 'cl') {
          this.getDictCode()
        }
      } else {
        this.model[dom.fieId] = ''
      }
      console.log('keys', keys)
      this.dialogVisible = false
    },
    handleCancel(e) {
      console.log('dialogVisible cancel button')
      this.dialogVisible = false
    },
    // 处理加工时长分钟输入变化，转换为秒存储
    onJgTimeChange(minutes) {
      if (minutes !== null && minutes !== undefined) {
        this.model.jgTime = Math.round(minutes * 60) // 转换为秒并四舍五入
        return Math.round(minutes * 60)
      } else {
        this.model.jgTime = 0
      }
    },
    onJgTimeChangeShow(minutes) {
      if (minutes !== null && minutes !== undefined) {
        return Math.round(minutes * 60) // 转换为秒并四舍五入
      } else {
        return 0
      }
    },
    jgTimeInMinutesShow(value) {
      return value ? (Number(value) / 60).toFixed(2) : 0
    },
    changeEditPrice(val) {
      if (val !== null && val !== undefined) {
        this.model.zzJg = val
      } else {
        this.model.zzJg = this.model.zfy
      }
    },
    NumberToFixed(value) {
      if (isFinite(value)) {
        return Number(value).toFixed(2)
      } else {
        return 0
      }
    },
    init(item) {
      console.log('init---------', item)
      getAction(`/ZtKhBj/ztLjbj/queryById?id=${item.id}`).then((res) => {
        console.log('res-----------', res.result)
        if (res.result) {
          this.model = res.result
          this.model.dj = this.NumberToFixed(this.model.zfy / this.model.num)
          console.log('this.ljJgccList', this.model.ljJgccList)
          this.getDictCode() //获取机床code
        }
      })

      console.log('this.mode---------------------', this.model)
      this.visibleConfirm = false
      this.computeBjFlag = false
      console.log('this.model', this.model)
    },
    getDictCode() {
      if (this.model.mpcc && this.model.cl) {
        const params = { mpcc: this.model.mpcc, clId: this.model.cl }
        getAction('/ZtJccb/ztJccb/matchJcList', params)
          .then((res) => {
            console.log('selectList', res)
            if (res.code === 200) {
              this.selectList = res.result
              if (this.selectList.length > 0) {
                this.model.jc = this.selectList[0].id
              } else {
                this.model.jc = ''
              }
            } else {
              this.model.jc = ''
              this.selectList = []
            }
            this.$nextTick(() => {
              this.$refs.form.validateField('jc')
            })
          })
          .catch((err) => {
            console.log('err', err)
            this.model.jc = ''
            this.selectList = []
          })
      }
    },
    changeTu() {
      this.$emit('changeTu')
    },
    computeBj() {
      const that = this

      if (this.model.szh.includes('错误')) {
        that.$message.warning('请检查试制号')
        return
      }
      // 触发表单验证
      // httpAction(this.url.edit, this.model, 'put')
      //   .then((res) => {
      //     if (res.success) {
      //       console.log('res', res)
      //       // that.$message.success(res.message)
      //       // that.$emit('ok')
      //     } else {
      //       // that.$message.warning(res.message)
      //     }
      //   })
      //   .finally(() => {
      //     that.confirmLoading = false
      //   })
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.computeBjFlag = true
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          httpurl += this.url.compute
          method = 'post'
          httpAction(httpurl, this.model, method)
            .then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                console.log('res', res)
                this.model = {
                  ...this.model,
                  ...res.result,
                }
                this.model.fymxList = this.model.fymxList.map((item) => {
                  return {
                    ...item,
                    fy: toFixed(item.fy),
                  }
                })
                this.model.dj = this.NumberToFixed(this.model.zfy / this.model.num)
                this.model.zzJg = this.model.dj
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    },
    submitForm(flag, role) {
      console.log('flag', flag)
      const that = this
      // 触发表单验证
      this.$refs.form.validate((valid) => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (flag) {
            httpurl += this.url.count
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          if (!this.model.zzJg) {
            this.model.zzJg = this.NumberToFixed(this.model.dj)
          }
          //
          if (role) {
            httpurl = '/ZtKhBj/ztLjbj/roleUpdateBj'
          }
          httpAction(httpurl, this.model, method)
            .then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                console.log('res', res)
                if (!flag) {
                  this.model = {}
                } else {
                  this.model = res.result
                  this.model.fymxList = this.model.fymxList.map((item) => {
                    return {
                      ...item,
                      fy: toFixed(item.fy),
                    }
                  })
                  this.model.dj = this.NumberToFixed(this.model.zfy / this.model.num)
                }
                this.$emit('close', true)
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    },
    close() {
      this.model = {}
      this.$emit('close', true)
    },
    handleChange() {
      this.swapShow = !this.swapShow
    },
    shouldShowPlus(index, fildName) {
      // 仅当同时满足以下条件时显示：
      // 1. 当前是最后一个元素
      // 2. 总条目数小于3
      return index === this.model[fildName].length - 1 && this.model[fildName].length < 3
    },
    // 开始编辑价格
    startEditPrice() {
      this.isEditingPrice = true
      this.$nextTick(() => {
        if (this.$refs.priceInput) {
          this.$refs.priceInput.focus()
        }
      })
    },
    editDone() {
      this.isEditingPrice = false
    },
    // 完成编辑价格
    finishEditPrice() {
      this.isEditingPrice = false
      if (this.model.szh.includes('错误')) {
        this.$message.warning('请检查试制号')
        return
      }
      // 调用接口保存数据
      this.submitForm(true)
    },
    // 取消编辑价格
    cancelEditPrice() {
      this.isEditingPrice = false
    },
    confirm() {
      if (!this.computeBjFlag) {
        this.$emit('successClose')
      } else {
        this.visibleConfirm = true
      }
    },
    confirmSubmit() {
      this.visibleConfirm = false
      console.log('confirmSubmit')
      this.finishEditPrice()
    },
    cancelSubmit() {
      this.visibleConfirm = false
      this.$emit('successClose')
      console.log('cancelSubmit')
    },
    // 保存最终成交价格
    // saveFinalPrice() {
    //   const that = this
    //   that.confirmLoading = true

    //   // 构建提交数据
    //   const submitData = {
    //     id: this.model.id,
    //     zzJg: this.model.zzJg,
    //   }

    //   httpAction(this.url.updateFinalPrice, submitData, 'put')
    //     .then((res) => {
    //       if (res.success) {
    //         that.$message.success('最终成交价格保存成功')
    //         console.log('价格保存成功:', res)
    //       } else {
    //         that.$message.warning(res.message || '保存失败')
    //       }
    //     })
    //     .catch((error) => {
    //       console.error('保存价格失败:', error)
    //       that.$message.error('保存失败，请重试')
    //     })
    //     .finally(() => {
    //       that.confirmLoading = false
    //     })
    // },
    check() {
      this.form.validateFields((err) => {
        if (!err) {
          console.info('success')
        }
      })
    },
  },
}
</script>
<style scoped>
.home {
  /* cursor: not-allowed !important; */
}
.container {
  display: flex;
  height: 87vh;
}
/deep/ .ant-drawer-body {
  padding: 0 24px;
}
/deep/ .ant-form-item {
  margin-bottom: 10px;
}

.right_box_operation {
  width: 450px;
  /* width: 30vw; */
  width: 45vw;
  /* flex: 2; */
}
/deep/ .ant-col-12 {
  margin-top: 1vh;
  height: 45px;
}
.order {
  display: flex;
  /* justify-content: flex-end; */
  justify-content: space-around;
  align-items: center;
  gap: 10px;
  /* height: 38px; */
  /* height: 60px; */
  /* height: 8vh; */
  height: 6vh;
  /* background: #f8f9fa; */
}
.order:nth-child(2) {
  padding-bottom: 5px;
}
.order > div > div {
  min-width: 256px;
  display: flex;
  justify-content: space-between;
  /* flex-direction: column; */
}
.form {
  height: 84vh;
  /* height: 50vh; */
  overflow: auto;
}
.select_box {
  width: 96%;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}
.select_icon {
  width: 80px !important;
  display: flex;
  justify-content: space-between;
  gap: 10px;
}
.select_icon /deep/ .ant-select {
  flex: 1;
}
.flex {
  display: flex;
}
.align_center {
  align-items: center;
}
.ant-col-24 {
  /* height: 37px; */
}
/deep/ .ant-form-item {
  margin-bottom: 0 !important;
}
.form_content {
  padding-bottom: 10px;
  /* height: 336px; */
  /* height: 365px; */
  /* border-bottom: 1px solid #e8e8e8; */
}

/* s */
.cost-table {
  /* margin: 20px auto; */
  position: relative;
  font-family: Arial, sans-serif;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  /* height: 53.5vh; */
  /* height: 56.5vh; */
  /* height: 54.5vh; */
  /* height: 51.5vh; */
  /* height: 48.5vh; */
  height: 45.5vh;
  overflow: auto;
}

.cost-row {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
}

.cost-item {
  width: 48%;
  display: flex;
  justify-content: space-between;
  padding: 6px 12px;
  background: #f8f9fa;
  border-radius: 4px;
}

.cost-label {
  color: #666;
  margin-right: 10px;
}

.cost-value {
  color: #2c3e50;
  font-weight: 500;
}

.zero-value .cost-value {
  color: #95a5a6;
}

.total-row {
  border-top: 2px solid #3498db;
  padding-top: 12px;
  margin-top: 12px;
}

.highlight {
  color: #e74c3c;
  font-weight: bold;
}

.editable-price {
  cursor: pointer;
  /* padding: 4px 8px; */
  border-radius: 4px;
  transition: background-color 0.3s;
}

.editable-price:hover {
  background-color: #f5f5f5;
}
/* e */

/* 弹窗 */
.search {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.price {
  position: absolute;
  left: 0;
  right: 0;
}
.price2 {
  position: absolute;
  /* top: -45px; */
  top: -60px;
  left: 0;
  right: 0;
  padding: 0 1vw;
  /* height: 100px; */
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.flex-center {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}
.a-button:focus {
  outline: none !important;
  box-shadow: none !important;
}
</style>
