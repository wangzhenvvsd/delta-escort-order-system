<template>
  <div class="pay-settings">
    <el-card shadow="never" class="settings-card">
      <template #header>
        <div class="card-header">
          <span>微信支付设置</span>
          <el-tag :type="form.enabled === 1 ? 'success' : 'info'" size="small">
            {{ form.enabled === 1 ? '已启用' : '未启用' }}
          </el-tag>
        </div>
      </template>

      <el-alert
        type="warning"
        :closable="false"
        show-icon
        class="tip-alert"
        title="填写微信商户平台的收款账户信息后，小程序充值时将调起真实微信支付。未配置时充值为模拟支付（演示模式）。"
      />

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="160px"
        label-position="left"
        class="pay-form"
      >
        <el-form-item label="小程序AppID" prop="appid">
          <el-input v-model="form.appid" placeholder="wx 开头的小程序 AppID" clearable />
        </el-form-item>

        <el-form-item label="微信支付商户号" prop="mchid">
          <el-input v-model="form.mchid" placeholder="商户平台 mchid，如 1900000109" clearable />
        </el-form-item>

        <el-form-item label="API v3 密钥" prop="apiV3Key">
          <el-input v-model="form.apiV3Key" placeholder="商户平台-API安全-APIv3密钥" clearable show-password />
          <div class="field-tip">32 位字符，如 ****abcd，留空保持原值</div>
        </el-form-item>

        <el-form-item label="商户证书序列号" prop="merchantSerialNo">
          <el-input v-model="form.merchantSerialNo" placeholder="API证书序列号" clearable />
        </el-form-item>

        <el-form-item label="商户 API 私钥" prop="merchantPrivateKey">
          <el-input
            v-model="form.merchantPrivateKey"
            type="textarea"
            :rows="6"
            placeholder="apiclient_key.pem 文件内容（-----BEGIN PRIVATE KEY----- 开头）"
          />
          <div class="field-tip">以 **** 开头表示已设置，留空保持原值</div>
        </el-form-item>

        <el-form-item label="支付回调地址" prop="notifyUrl">
          <el-input v-model="form.notifyUrl" placeholder="https://你的域名/api/pay/notify（需公网HTTPS可访问）" clearable />
          <div class="field-tip">示例：https://api.u2186998.nyat.app:45234/api/pay/notify</div>
        </el-form-item>

        <el-form-item label="启用微信支付">
          <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" />
          <span class="field-tip inline">开启后充值走真实微信支付，关闭则使用模拟支付</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPayConfig, savePayConfig } from '../api/index'

const formRef = ref(null)
const saving = ref(false)

const form = ref({
  appid: '',
  mchid: '',
  apiV3Key: '',
  merchantSerialNo: '',
  merchantPrivateKey: '',
  notifyUrl: '',
  enabled: 0
})

const rules = {
  appid: [{ required: true, message: '请输入小程序AppID', trigger: 'blur' }],
  mchid: [{ required: true, message: '请输入微信支付商户号', trigger: 'blur' }],
  merchantSerialNo: [{ required: true, message: '请输入商户证书序列号', trigger: 'blur' }]
}

const loadConfig = async () => {
  try {
    const res = await getPayConfig()
    if (res?.data) {
      form.value = {
        appid: res.data.appid || '',
        mchid: res.data.mchid || '',
        apiV3Key: res.data.apiV3Key || '',
        merchantSerialNo: res.data.merchantSerialNo || '',
        merchantPrivateKey: res.data.merchantPrivateKey || '',
        notifyUrl: res.data.notifyUrl || '',
        enabled: res.data.enabled ?? 0
      }
    }
  } catch (e) {
    /* 已由拦截器提示 */
  }
}

const handleSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await savePayConfig(form.value)
    ElMessage.success('保存成功')
  } catch (e) {
    /* 已由拦截器提示 */
  } finally {
    saving.value = false
  }
}

const handleReset = () => {
  form.value = {
    appid: '',
    mchid: '',
    apiV3Key: '',
    merchantSerialNo: '',
    merchantPrivateKey: '',
    notifyUrl: '',
    enabled: 0
  }
  loadConfig()
}

onMounted(loadConfig)
</script>

<style scoped>
.pay-settings {
  max-width: 760px;
}

.settings-card {
  border-radius: 10px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.tip-alert {
  margin-bottom: 20px;
}

.pay-form {
  margin-top: 8px;
}

.field-tip {
  font-size: 12px;
  color: #999;
  line-height: 1.6;
  margin-top: 4px;
}

.field-tip.inline {
  margin-left: 12px;
  margin-top: 0;
}
</style>
