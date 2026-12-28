<template>
  <div class="wds-verify-page">
    <!-- 独立前台顶部导航：与预约前台同一套品牌头，不出现 JeecgBoot 后台菜单 -->
    <header class="wds-topbar">
      <div class="wds-topbar-inner">
        <router-link to="/wds/booking" class="wds-brand">
          <span class="wds-brand-mark"><EnvironmentOutlined /></span>
          <span class="wds-brand-text">
            <strong>武当山景区票务</strong>
            <small>实名制分时预约 · 官方购票平台</small>
          </span>
        </router-link>
        <!-- 核销工作台顶部入口：返回预约前台 / 进入后台管理（独立前台布局，不出现后台侧边栏） -->
        <div class="wds-topnav">
          <router-link to="/wds/booking" class="wds-topbtn is-ghost">
            <ArrowLeftOutlined />
            <span>返回预约前台</span>
          </router-link>
          <button type="button" class="wds-topbtn is-gold" @click="handleAdmin">
            <SettingOutlined />
            <span>进入后台管理</span>
          </button>
        </div>
      </div>
    </header>

    <div class="wds-verify-shell">
      <!-- 顶部 -->
      <section class="wds-verify-hero">
        <div class="wds-hero-left">
          <div class="wds-hero-badge"><SafetyCertificateOutlined /> 入园检票 · 核销工作台</div>
          <h1>门票核销</h1>
          <p>输入游客电子票核销码，系统校验票状态后完成核销并写入核销记录；每张票仅可核销一次。</p>
        </div>
        <div class="wds-hero-stats">
          <div class="wds-hero-stat">
            <span>本次会话已核销</span>
            <strong>{{ recent.length }}</strong>
            <small>张</small>
          </div>
        </div>
      </section>

      <div class="wds-verify-grid">
        <!-- 左侧操作区 -->
        <section class="wds-verify-card">
          <!-- 输入态 -->
          <template v-if="!result && !errorMsg">
            <div class="wds-verify-card-head">
              <div class="wds-verify-step-icon"><QrcodeOutlined /></div>
              <div>
                <h2>扫描或输入核销码</h2>
                <p>核销码为 19 位，以 WDS 开头，例如 WDS2026122700012345</p>
              </div>
            </div>

            <div class="wds-verify-form">
              <label class="wds-verify-label">核销码</label>
              <a-input
                ref="inputRef"
                v-model:value="verifyCode"
                size="large"
                class="wds-code-input"
                placeholder="请输入或扫描游客的入园核销码"
                :maxlength="64"
                allow-clear
                @press-enter="handleVerify"
              >
                <template #prefix><QrcodeOutlined /></template>
              </a-input>

              <label class="wds-verify-label">核销渠道</label>
              <a-radio-group v-model:value="channel" option-type="button" button-style="solid" size="large" class="wds-channel-group">
                <a-radio-button v-for="item in VERIFY_CHANNEL_OPTIONS" :key="item.value" :value="item.value">
                  {{ item.label }}
                </a-radio-button>
              </a-radio-group>

              <a-button
                type="primary"
                size="large"
                block
                class="wds-verify-btn"
                :loading="loading"
                @click="handleVerify"
              >
                <SafetyCertificateOutlined />
                确认核销
              </a-button>
            </div>
          </template>

          <!-- 成功态 -->
          <template v-else-if="result">
            <div class="wds-result wds-result-success">
              <div class="wds-result-icon"><CheckCircleFilled /></div>
              <h2>核销成功</h2>
              <p class="wds-result-sub">门票状态已更新为「已核销」，核销记录已写入</p>

              <div class="wds-result-ticket">
                <div class="wds-result-ticket-head">
                  <div>
                    <div class="wds-result-type">{{ result.typeName || '门票' }}</div>
                    <div class="wds-result-scenic"><EnvironmentOutlined /> {{ result.scenicName || '武当山景区' }} · {{ formatSlotTime(result) }}</div>
                  </div>
                  <a-tag :color="CHANNEL_MAP[result.verifyChannel || '']?.color || 'green'" class="wds-result-channel">
                    {{ CHANNEL_MAP[result.verifyChannel || '']?.text || result.verifyChannel || '-' }}
                  </a-tag>
                </div>

                <div class="wds-result-visitor">
                  <div class="wds-result-avatar"><UserOutlined /></div>
                  <div>
                    <div class="wds-result-name">{{ result.visitorName || '游客' }}</div>
                    <div class="wds-result-id">证件号 {{ maskIdCard(result.visitorIdCard) }}</div>
                  </div>
                  <div class="wds-result-time">
                    <ClockCircleOutlined />
                    {{ result.verifyTime }}
                  </div>
                </div>

                <div class="wds-result-rows">
                  <div><span>核销码</span><strong class="wds-mono">{{ result.verifyCode }}</strong></div>
                  <div><span>所属订单</span><strong class="wds-mono">{{ result.orderNo }}</strong></div>
                  <div><span>游玩日期</span><strong>{{ result.bizDate || '-' }}</strong></div>
                  <div><span>核销操作人</span><strong>{{ result.verifyBy || '-' }}</strong></div>
                </div>
              </div>

              <a-button type="primary" size="large" class="wds-next-btn" @click="resetScan">
                <ReloadOutlined />
                继续核销下一张
              </a-button>
            </div>
          </template>

          <!-- 失败态：区分「已核销」与「无效码」 -->
          <template v-else>
            <div class="wds-result wds-result-error" :class="`wds-fail-${failState.kind}`">
              <div class="wds-result-icon">
                <ExclamationCircleFilled v-if="failState.kind === 'used'" />
                <CloseCircleFilled v-else />
              </div>
              <span class="wds-fail-badge">{{ failState.badge }}</span>
              <h2>{{ failState.title }}</h2>
              <p class="wds-result-sub">{{ failState.desc }}</p>
              <div class="wds-error-box">
                <div class="wds-error-code">核销码：<span class="wds-mono">{{ lastTriedCode || '-' }}</span></div>
                <div class="wds-error-msg">{{ errorMsg }}</div>
              </div>
              <a-button type="primary" size="large" class="wds-next-btn" @click="resetScan">
                <ReloadOutlined />
                重新输入核销码
              </a-button>
            </div>
          </template>
        </section>

        <!-- 右侧须知 / 最近记录 -->
        <aside class="wds-verify-side">
          <div class="wds-side-card">
            <div class="wds-side-title"><SafetyCertificateOutlined /> 核销须知</div>
            <ul class="wds-tips">
              <li v-for="(tip, idx) in VERIFY_TIPS" :key="idx">{{ tip }}</li>
            </ul>
            <div class="wds-side-flow">
              <div class="wds-flow-step"><span>1</span> 输入核销码</div>
              <div class="wds-flow-arrow">→</div>
              <div class="wds-flow-step"><span>2</span> 校验票状态</div>
              <div class="wds-flow-arrow">→</div>
              <div class="wds-flow-step"><span>3</span> 写入核销记录</div>
            </div>
          </div>

          <div class="wds-side-card">
            <div class="wds-side-head">
              <div class="wds-side-title"><HistoryOutlined /> 最近核销（本次会话）</div>
              <a-button v-if="recent.length" type="link" size="small" @click="recent = []">清空</a-button>
            </div>
            <div v-if="recent.length" class="wds-recent-list">
              <div v-for="item in recent" :key="item.id" class="wds-recent-item">
                <div class="wds-recent-check"><CheckCircleFilled /></div>
                <div class="wds-recent-info">
                  <div class="wds-recent-name">{{ item.visitorName || '游客' }} · {{ item.typeName || '门票' }}</div>
                  <div class="wds-recent-code">{{ item.verifyCode }}</div>
                  <div class="wds-recent-meta">
                    <a-tag :color="CHANNEL_MAP[item.verifyChannel || '']?.color || 'default'">
                      {{ CHANNEL_MAP[item.verifyChannel || '']?.text || item.verifyChannel || '未知渠道' }}
                    </a-tag>
                    <span class="wds-recent-time">{{ item.verifyTime || '-' }}</span>
                  </div>
                </div>
              </div>
            </div>
            <a-empty v-else :image="false" description="还没有核销记录，核销成功后会显示在这里" />
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { computed, nextTick, onMounted, ref } from 'vue';
  import { useRouter } from 'vue-router';
  import { message } from 'ant-design-vue';
  import {
    ArrowLeftOutlined,
    CheckCircleFilled,
    ClockCircleOutlined,
    CloseCircleFilled,
    EnvironmentOutlined,
    ExclamationCircleFilled,
    HistoryOutlined,
    QrcodeOutlined,
    ReloadOutlined,
    SafetyCertificateOutlined,
    SettingOutlined,
    UserOutlined,
  } from '@ant-design/icons-vue';
  import { verifyTicket, type VerifyRecord } from './api';
  import { VERIFY_CHANNEL_OPTIONS, VERIFY_TIPS } from './data';
  import { CHANNEL_MAP, formatSlotTime, maskIdCard } from '../shared/format';
  import { goAdmin } from '../shared/frontNav';
  import { getErrorMessage } from '../shared/request';

  defineOptions({ name: 'WdsVerify' });

  const router = useRouter();

  /** 顶部「进入后台管理」：已登录进后台票务首页，未登录进登录页 */
  function handleAdmin() {
    goAdmin(router);
  }

  const inputRef = ref<any>();
  const verifyCode = ref('');
  const lastTriedCode = ref('');
  const channel = ref('BACKEND');
  const loading = ref(false);
  const result = ref<VerifyRecord | null>(null);
  const errorMsg = ref('');
  const recent = ref<VerifyRecord[]>([]);

  /**
   * 核销失败分类：核销员只需一眼区分「已核销（重复核销）」与「无效码（查无此票）」。
   * 后端原始文案：该票已核销，请勿重复核销 / 核销码无效，未找到对应门票 / 票明细不存在或已删除。
   */
  const failState = computed(() => {
    const msg = errorMsg.value || '';
    if (/已核销|重复核销/.test(msg)) {
      return {
        kind: 'used',
        badge: '已核销',
        title: '该门票已核销',
        desc: '每张门票仅可核销一次，重复扫码不会再次放行。',
      };
    }
    if (/已退票|退票/.test(msg)) {
      return {
        kind: 'refunded',
        badge: '已退票',
        title: '该门票已退票',
        desc: '整单退票后库存已自动回补，该票不可再入园核销。',
      };
    }
    if (/尚未支付/.test(msg)) {
      return {
        kind: 'unpaid',
        badge: '待支付',
        title: '订单尚未支付',
        desc: '仅已支付订单的电子票可以核销，请引导游客先完成支付。',
      };
    }
    if (/已取消/.test(msg)) {
      return {
        kind: 'cancelled',
        badge: '已取消',
        title: '订单已取消',
        desc: '订单取消后锁定的库存已释放，该票不可核销。',
      };
    }
    if (/无效|未找到|不存在|不能为空/.test(msg)) {
      return {
        kind: 'invalid',
        badge: '无效码',
        title: '未找到对应门票',
        desc: '请核对核销码是否输入完整、正确，或让游客出示电子票二维码重新扫描。',
      };
    }
    return {
      kind: 'other',
      badge: '核销失败',
      title: '核销未通过',
      desc: '本次操作未修改任何票状态，请核对后重试。',
    };
  });

  function focusInput() {
    nextTick(() => inputRef.value?.focus?.());
  }

  async function handleVerify() {
    const code = verifyCode.value.trim().toUpperCase();
    if (!code) {
      message.warning('请输入核销码');
      focusInput();
      return;
    }
    lastTriedCode.value = code;
    loading.value = true;
    errorMsg.value = '';
    result.value = null;
    try {
      const record = await verifyTicket({ verifyCode: code, channel: channel.value });
      result.value = record;
      recent.value = [record, ...recent.value.filter((item) => item.id !== record.id)].slice(0, 8);
      message.success('核销成功');
    } catch (e) {
      errorMsg.value = getErrorMessage(e, '核销失败，请检查核销码是否正确');
    } finally {
      loading.value = false;
    }
  }

  function resetScan() {
    result.value = null;
    errorMsg.value = '';
    verifyCode.value = '';
    lastTriedCode.value = '';
    focusInput();
  }

  onMounted(focusInput);
</script>

<style scoped>
  .wds-verify-page {
    --ink: #14231d;
    --green: #0f5132;
    --green-light: #18794e;
    --border: #e3ece6;
    min-height: 100vh;
    padding: 0 0 48px;
    color: var(--ink);
    background:
      radial-gradient(circle at 10% 0%, rgba(24, 121, 78, 0.09), transparent 32%),
      radial-gradient(circle at 90% 10%, rgba(200, 148, 44, 0.08), transparent 28%),
      #f2f6f3;
  }

  /* 独立前台顶部导航（与游客预约前台同一套品牌头，不出现 JeecgBoot 后台菜单） */
  .wds-topbar {
    background: #0b3d2c;
    box-shadow: 0 2px 12px rgba(11, 61, 44, 0.18);
  }

  .wds-topbar-inner {
    box-sizing: border-box;
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 8px 16px;
    max-width: 1100px;
    min-height: 64px;
    padding: 10px 20px;
    margin: 0 auto;
  }

  .wds-brand {
    display: flex;
    align-items: center;
    gap: 10px;
    color: #fff;
    text-decoration: none;
  }

  .wds-brand:hover {
    color: #fff;
  }

  .wds-brand-mark {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 36px;
    height: 36px;
    font-size: 18px;
    color: #0b3d2c;
    background: linear-gradient(135deg, #ffe7b0, #d9a441);
    border-radius: 10px;
  }

  .wds-brand-text {
    display: flex;
    flex-direction: column;
    line-height: 1.25;
  }

  .wds-brand-text strong {
    font-size: 16px;
    font-weight: 700;
    letter-spacing: 1px;
  }

  .wds-brand-text small {
    margin-top: 2px;
    font-size: 11px;
    color: rgba(255, 255, 255, 0.62);
  }

  .wds-topnav {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px;
  }

  /* 顶部入口按钮：返回预约前台（描边）/ 进入后台管理（金色主按钮） */
  .wds-topbtn {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    padding: 8px 15px;
    font-size: 13px;
    font-weight: 600;
    line-height: 1.2;
    white-space: nowrap;
    cursor: pointer;
    border-radius: 9px;
    transition: all 0.2s;
    text-decoration: none;
    border: 1px solid rgba(255, 231, 176, 0.55);
  }

  .wds-topbtn.is-ghost {
    color: rgba(255, 255, 255, 0.92);
    background: rgba(255, 255, 255, 0.08);
  }

  .wds-topbtn.is-ghost:hover {
    color: #fff;
    background: rgba(255, 255, 255, 0.18);
  }

  .wds-topbtn.is-gold {
    color: #0b3d2c;
    background: linear-gradient(135deg, #ffe7b0, #e5b95a);
    border-color: rgba(255, 231, 176, 0.9);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.18);
  }

  .wds-topbtn.is-gold:hover {
    color: #06261b;
    background: linear-gradient(135deg, #fff2cc, #f0c96a);
    transform: translateY(-1px);
  }

  .wds-topbtn:active {
    transform: translateY(0);
  }

  .wds-verify-shell {
    box-sizing: border-box;
    max-width: 1100px;
    padding: 20px 20px 0;
    margin: 0 auto;
  }

  .wds-verify-hero {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 20px;
    padding: 26px 28px;
    margin-bottom: 18px;
    color: #fff;
    background: linear-gradient(125deg, #0b3d2c 0%, #0f5132 45%, #1a6b48 78%, #2f7d57 100%);
    border-radius: 20px;
    box-shadow: 0 18px 44px rgba(15, 61, 44, 0.18);
  }

  .wds-hero-badge {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    padding: 5px 12px;
    margin-bottom: 10px;
    font-size: 12px;
    color: #ffe7b0;
    background: rgba(255, 255, 255, 0.12);
    border: 1px solid rgba(255, 255, 255, 0.18);
    border-radius: 999px;
  }

  .wds-verify-hero h1 {
    margin: 0 0 6px;
    font-size: 30px;
    font-weight: 700;
    letter-spacing: 1px;
  }

  .wds-verify-hero p {
    max-width: 600px;
    margin: 0;
    font-size: 13px;
    line-height: 1.7;
    color: rgba(255, 255, 255, 0.8);
  }

  .wds-hero-stats {
    flex: none;
    padding: 14px 22px;
    text-align: center;
    background: rgba(255, 255, 255, 0.12);
    border: 1px solid rgba(255, 255, 255, 0.16);
    border-radius: 16px;
    backdrop-filter: blur(6px);
  }

  .wds-hero-stat span {
    display: block;
    margin-bottom: 2px;
    font-size: 12px;
    color: rgba(255, 255, 255, 0.72);
  }

  .wds-hero-stat strong {
    font-size: 34px;
    font-weight: 700;
    line-height: 1.1;
  }

  .wds-hero-stat small {
    margin-left: 3px;
    font-size: 12px;
    color: rgba(255, 255, 255, 0.72);
  }

  .wds-verify-grid {
    display: grid;
    grid-template-columns: minmax(0, 1.15fr) minmax(0, 0.85fr);
    gap: 18px;
    align-items: start;
  }

  .wds-verify-card {
    min-height: 430px;
    padding: 28px;
    background: #fff;
    border: 1px solid rgba(15, 81, 50, 0.08);
    border-radius: 20px;
    box-shadow: 0 18px 44px rgba(15, 61, 44, 0.08);
  }

  .wds-verify-card-head {
    display: flex;
    gap: 14px;
    align-items: center;
    margin-bottom: 24px;
  }

  .wds-verify-step-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 48px;
    height: 48px;
    font-size: 23px;
    color: var(--green-light);
    background: #e9f6ee;
    border-radius: 14px;
  }

  .wds-verify-card-head h2 {
    margin: 0;
    font-size: 19px;
    font-weight: 650;
  }

  .wds-verify-card-head p {
    margin: 3px 0 0;
    font-size: 12px;
    color: rgba(20, 35, 29, 0.52);
  }

  .wds-verify-form {
    display: flex;
    flex-direction: column;
  }

  .wds-verify-label {
    margin: 0 0 8px;
    font-size: 13px;
    font-weight: 600;
    color: rgba(20, 35, 29, 0.75);
  }

  .wds-code-input {
    height: 56px;
    margin-bottom: 20px;
    font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
    font-size: 19px;
    letter-spacing: 1.2px;
    border-radius: 12px;
  }

  .wds-code-input :deep(.ant-input-prefix) {
    margin-right: 10px;
    font-size: 19px;
    color: var(--green-light);
  }

  .wds-channel-group {
    display: flex;
    margin-bottom: 26px;
  }

  .wds-channel-group :deep(.ant-radio-button-wrapper) {
    flex: 1;
    height: 42px;
    line-height: 40px;
    text-align: center;
  }

  .wds-verify-btn {
    height: 52px;
    font-size: 16px;
    font-weight: 600;
    letter-spacing: 1px;
    background: linear-gradient(135deg, #1a7a50, #0f5132);
    border: none;
    border-radius: 12px;
    box-shadow: 0 10px 22px rgba(15, 81, 50, 0.22);
  }

  .wds-verify-btn:hover {
    background: linear-gradient(135deg, #228b5c, #14603c) !important;
  }

  .wds-result {
    text-align: center;
    animation: wds-rise 0.28s ease-out;
  }

  @keyframes wds-rise {
    from {
      opacity: 0;
      transform: translateY(8px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .wds-result-icon {
    font-size: 56px;
    line-height: 1;
    margin-bottom: 10px;
  }

  .wds-result-success .wds-result-icon {
    color: #52c41a;
  }

  .wds-result-error .wds-result-icon {
    color: #ff4d4f;
  }

  .wds-fail-badge {
    display: inline-block;
    padding: 3px 12px;
    margin-bottom: 8px;
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 1px;
    color: #cf1322;
    background: #fff2f0;
    border: 1px solid #ffccc7;
    border-radius: 999px;
  }

  /* 已核销：琥珀色提示，和无效码的红色错误区分 */
  .wds-result.wds-fail-used .wds-result-icon {
    color: #d48806;
  }

  .wds-result.wds-fail-used .wds-fail-badge {
    color: #ad6800;
    background: #fff7e6;
    border-color: #ffd591;
  }

  .wds-result.wds-fail-used .wds-error-box {
    background: #fffbe6;
    border-color: #ffe58f;
  }

  .wds-result.wds-fail-used .wds-error-msg {
    color: #ad6800;
  }

  .wds-result h2 {
    margin: 0 0 4px;
    font-size: 24px;
    font-weight: 700;
  }

  .wds-result-sub {
    margin: 0 0 18px;
    font-size: 13px;
    color: rgba(20, 35, 29, 0.52);
  }

  .wds-result-ticket {
    padding: 18px 20px;
    margin-bottom: 20px;
    text-align: left;
    background: linear-gradient(160deg, #f4fbf7 0%, #fff 78%);
    border: 1px solid #c5e8d5;
    border-radius: 16px;
  }

  .wds-result-ticket-head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
    padding-bottom: 12px;
    border-bottom: 1px dashed #cfe6d9;
  }

  .wds-result-type {
    font-size: 19px;
    font-weight: 700;
  }

  .wds-result-scenic {
    margin-top: 3px;
    font-size: 12px;
    color: rgba(20, 35, 29, 0.55);
  }

  .wds-result-channel {
    margin-right: 0;
  }

  .wds-result-visitor {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 14px 0;
    border-bottom: 1px dashed #cfe6d9;
  }

  .wds-result-avatar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 38px;
    height: 38px;
    font-size: 18px;
    color: var(--green);
    background: #e0f2e8;
    border-radius: 50%;
  }

  .wds-result-name {
    font-size: 15px;
    font-weight: 650;
  }

  .wds-result-id {
    margin-top: 2px;
    font-size: 12px;
    color: rgba(20, 35, 29, 0.5);
  }

  .wds-result-time {
    display: flex;
    align-items: center;
    gap: 5px;
    margin-left: auto;
    font-size: 12px;
    color: rgba(20, 35, 29, 0.55);
  }

  .wds-result-rows {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px 18px;
    padding-top: 12px;
  }

  .wds-result-rows > div {
    display: flex;
    flex-direction: column;
    gap: 2px;
    min-width: 0;
  }

  .wds-result-rows span {
    font-size: 11px;
    color: rgba(20, 35, 29, 0.45);
  }

  .wds-result-rows strong {
    overflow: hidden;
    font-size: 13px;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .wds-mono {
    font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
    letter-spacing: 0.4px;
  }

  .wds-next-btn {
    height: 46px;
    padding: 0 26px;
    border-radius: 10px;
  }

  .wds-error-box {
    padding: 18px 20px;
    margin-bottom: 20px;
    text-align: left;
    background: #fff2f0;
    border: 1px solid #ffccc7;
    border-radius: 14px;
  }

  .wds-error-code {
    margin-bottom: 6px;
    font-size: 12px;
    color: rgba(20, 35, 29, 0.55);
  }

  .wds-error-msg {
    font-size: 16px;
    font-weight: 600;
    line-height: 1.6;
    color: #cf1322;
  }

  .wds-verify-side {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .wds-side-card {
    padding: 20px;
    background: #fff;
    border: 1px solid rgba(15, 81, 50, 0.08);
    border-radius: 18px;
    box-shadow: 0 14px 36px rgba(15, 61, 44, 0.06);
  }

  .wds-side-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
  }

  .wds-side-title {
    display: flex;
    align-items: center;
    gap: 7px;
    margin-bottom: 12px;
    font-size: 15px;
    font-weight: 650;
    color: var(--green);
  }

  .wds-side-head .wds-side-title {
    margin-bottom: 0;
  }

  .wds-tips {
    padding-left: 18px;
    margin: 0 0 16px;
  }

  .wds-tips li {
    margin-bottom: 8px;
    font-size: 13px;
    line-height: 1.7;
    color: rgba(20, 35, 29, 0.62);
  }

  .wds-tips li:last-child {
    margin-bottom: 0;
  }

  .wds-side-flow {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 4px;
    padding: 12px;
    background: #f7fbf8;
    border-radius: 12px;
  }

  .wds-flow-step {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 5px;
    font-size: 11px;
    color: rgba(20, 35, 29, 0.65);
    white-space: nowrap;
  }

  .wds-flow-step span {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 24px;
    height: 24px;
    font-size: 12px;
    font-weight: 700;
    color: var(--green);
    background: #e3f4ea;
    border-radius: 50%;
  }

  .wds-flow-arrow {
    margin-bottom: 16px;
    font-size: 12px;
    color: #a8c9b7;
  }

  .wds-recent-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-top: 14px;
  }

  .wds-recent-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 12px;
    background: #fafcfb;
    border: 1px solid var(--border);
    border-radius: 10px;
  }

  .wds-recent-check {
    flex: none;
    font-size: 16px;
    color: #52c41a;
  }

  .wds-recent-info {
    flex: 1;
    min-width: 0;
  }

  .wds-recent-name {
    overflow: hidden;
    font-size: 13px;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .wds-recent-code {
    margin-top: 1px;
    font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
    font-size: 11px;
    color: rgba(20, 35, 29, 0.5);
  }

  .wds-recent-time {
    flex: none;
    font-size: 11px;
    color: rgba(20, 35, 29, 0.45);
  }

  .wds-recent-meta {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 6px;
    margin-top: 4px;
  }

  .wds-recent-meta :deep(.ant-tag) {
    margin-right: 0;
    font-size: 11px;
    line-height: 17px;
  }

  @media (max-width: 900px) {
    .wds-verify-grid {
      grid-template-columns: minmax(0, 1fr);
    }

    .wds-verify-hero {
      align-items: flex-start;
      flex-direction: column;
    }

    .wds-hero-stats {
      align-self: stretch;
      text-align: left;
    }
  }

  @media (max-width: 560px) {
    .wds-verify-page {
      padding-bottom: 32px;
    }

    .wds-topbar-inner {
      padding: 10px 12px;
    }

    .wds-brand-text small {
      display: none;
    }

    .wds-topnav a {
      padding: 6px 10px;
      font-size: 12px;
    }

    .wds-topbtn {
      padding: 7px 12px;
      font-size: 12px;
    }

    .wds-verify-shell {
      padding: 12px 10px 0;
    }

    .wds-verify-card {
      padding: 20px 16px;
    }

    .wds-verify-hero {
      padding: 22px 18px;
    }

    .wds-result-rows {
      grid-template-columns: minmax(0, 1fr);
    }

    .wds-channel-group {
      flex-direction: column;
      gap: 8px;
    }
  }
</style>
