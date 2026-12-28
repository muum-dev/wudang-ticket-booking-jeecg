<template>
  <div class="wds-booking">
    <WdsMountainBackdrop />
    <FrontHeader active="tickets" />

    <!-- 票务预订页（/wds/booking 无 typeId）：分类导航 + 套餐卡片 + 费用说明 -->
    <WdsTicketCatalog
      v-if="catalogMode"
      :types="types"
      :loading="typesLoading"
      :initial-category="catalogCategory"
      @book="goBooking"
    />

    <!-- 预约填写页（/wds/booking?typeId=xxx）：方案 A 单列小程序流程 -->
    <template v-else>
    <main class="wds-flow">
      <div class="wds-flow-head">
        <button type="button" class="wds-flow-back" @click="goTickets">
          <ArrowLeftOutlined /> 返回门票列表
        </button>
        <h1>预约填写</h1>
      </div>

      <a-spin :spinning="typesLoading">
        <!-- 填写流程：步骤 1-5 -->
        <template v-if="step <= 5">
          <div class="wds-flow-steps">
            <div
              v-for="item in FLOW_STEPS"
              :key="item.no"
              class="wds-flow-step"
              :class="{ 'is-active': step === item.no, 'is-done': step > item.no }"
            >
              <span class="wds-flow-step-no">
                <CheckOutlined v-if="step > item.no" />
                <template v-else>{{ item.no }}</template>
              </span>
              <span class="wds-flow-step-label">{{ item.label }}</span>
            </div>
          </div>

          <!-- 步骤 1：确认套餐 -->
          <section v-if="step === 1" class="wds-panel">
            <div class="wds-panel-title">
              <h2>确认套餐</h2>
              <p>已为您带入所选套餐，核对后可继续选择游玩日期</p>
            </div>

            <div v-if="selectedType" class="wds-pkg">
              <div class="wds-pkg-top">
                <span class="wds-pkg-cat">{{ selectedType.categoryName || '套餐票' }}</span>
                <span class="wds-pkg-code">{{ selectedType.typeCode }}</span>
              </div>
              <div class="wds-pkg-name">{{ selectedType.typeName }}</div>
              <div class="wds-pkg-desc">{{ selectedType.ticketDesc || '武当山景区实名制分时预约套餐' }}</div>
              <div class="wds-pkg-tags">
                <span v-if="advanceDays > 0" class="wds-tag is-red">需提前{{ advanceDays }}天预订</span>
                <span v-if="selectedType.needRealname === '1'" class="wds-tag is-gold">需实名</span>
                <span v-if="selectedType.includeJinding === '1'" class="wds-tag is-blue">含金顶 · 分时预约</span>
                <span v-else-if="needsSlot" class="wds-tag is-blue">分时预约</span>
                <span v-else class="wds-tag is-green">当日通用 · 无需选时段</span>
              </div>
              <div v-if="selectedType.feeDesc" class="wds-pkg-fee-preview">
                <b>费用包含：</b>{{ selectedType.feeDesc }}
              </div>
              <div class="wds-pkg-price-row">
                <div>
                  <span class="wds-pkg-price"><small>¥</small>{{ formatMoney(selectedType.price) }}</span>
                  <span class="wds-pkg-price-unit">/ 张</span>
                </div>
                <div class="wds-pkg-links">
                  <button v-if="selectedType.feeDesc" type="button" class="wds-link-btn" @click="flowFeeOpen = true">
                    费用说明
                  </button>
                  <button type="button" class="wds-link-btn" @click="goTickets">更换套餐</button>
                </div>
              </div>
            </div>
            <a-empty v-else description="暂无可预订套餐">
              <a-button type="primary" ghost @click="goTickets">返回选择套餐</a-button>
            </a-empty>

            <div class="wds-flow-tip">
              <InfoCircleOutlined />
              入园提示：门票仅限所选游玩日当天检票入园，逾期无法检票；核销后3日内有效。
            </div>
          </section>

          <!-- 步骤 2：选择游玩日期 -->
          <section v-else-if="step === 2" class="wds-panel">
            <div class="wds-panel-title">
              <h2>选择游玩日期</h2>
              <p v-if="advanceDays > 0">
                本套餐需提前 {{ advanceDays }} 天预订，最早可预订 {{ earliestDate }}（未来 7 天内可选）
              </p>
              <p v-else>可预订未来 7 天（含今天），门票仅限所选游玩日当天使用</p>
            </div>

            <div class="wds-date-grid">
              <button
                v-for="item in quickDates"
                :key="item.value"
                type="button"
                class="wds-date-chip"
                :class="{ 'is-active': bizDate === item.value && !item.disabled, 'is-disabled': item.disabled }"
                :disabled="item.disabled"
                @click="selectDate(item.value)"
              >
                <span class="wds-date-week">{{ item.label }}</span>
                <span class="wds-date-day">{{ item.sub }}</span>
                <span v-if="item.disabled" class="wds-date-off">不可订</span>
              </button>
            </div>

            <div v-if="advanceDays > 0" class="wds-flow-tip is-orange">
              <ClockCircleOutlined />
              提前预订票种：今天不可预订，请选择 {{ earliestDate }} 及以后的日期。
            </div>
          </section>

          <!-- 步骤 3：选择入园时段 -->
          <section v-else-if="step === 3" class="wds-panel">
            <div class="wds-panel-title wds-panel-title-row">
              <div>
                <h2>{{ needsSlot ? '选择入园时段' : '当日通用 · 无需选时段' }}</h2>
                <p v-if="needsSlot">含金顶 / 分时套餐按上午、下午分时段限量，售罄或关闭的时段不可选</p>
                <p v-else>不含金顶套餐当日开放时间内均可入园，不区分上午 / 下午，系统按日库存池锁定</p>
              </div>
              <a-button size="small" :loading="slotsLoading" @click="loadSlots()">
                <ReloadOutlined /> 刷新库存
              </a-button>
            </div>

            <a-spin :spinning="slotsLoading">
              <template v-if="needsSlot">
                <div v-if="slots.length" class="wds-slot-list">
                  <button
                    v-for="slot in slots"
                    :key="slot.id"
                    type="button"
                    class="wds-slot-card"
                    :class="{
                      'is-active': selectedSlotId === slot.id && isSlotSelectable(slot),
                      'is-tight': isSlotTight(slot),
                      'is-soldout': isSlotSoldOut(slot) && !isSlotClosed(slot),
                      'is-closed': isSlotClosed(slot),
                    }"
                    :disabled="!isSlotSelectable(slot)"
                    @click="selectSlot(slot.id as string)"
                  >
                    <div class="wds-slot-head">
                      <span class="wds-slot-time">
                        <ClockCircleOutlined />
                        {{ slotPeriod(slot) }} {{ hhmm(slot.startTime) }} - {{ hhmm(slot.endTime) }}
                      </span>
                      <span class="wds-slot-head-right">
                        <span v-if="isSlotClosed(slot)" class="wds-state is-gray">已关闭</span>
                        <span v-else-if="isSlotSoldOut(slot)" class="wds-state is-red">已售罄</span>
                        <span v-else-if="isSlotTight(slot)" class="wds-state is-orange">余票紧张</span>
                        <span v-else class="wds-state is-green">可预约</span>
                        <CheckCircleFilled v-if="selectedSlotId === slot.id && isSlotSelectable(slot)" class="wds-slot-check" />
                      </span>
                    </div>
                    <div
                      class="wds-slot-progress"
                      :class="{ 'is-tight': isSlotTight(slot), 'is-soldout': isSlotSoldOut(slot) && !isSlotClosed(slot), 'is-closed': isSlotClosed(slot) }"
                    >
                      <i :style="{ width: `${slotPercent(slot)}%` }"></i>
                    </div>
                    <div class="wds-slot-stats">
                      <span>总容量 <b>{{ formatCount(Number(slot.capacity || 0)) }}</b></span>
                      <span>已售 <b>{{ formatCount(Number(slot.sold || 0)) }}</b></span>
                      <span>锁定 <b>{{ formatCount(Number(slot.locked || 0)) }}</b></span>
                      <span class="wds-slot-remain">剩余 <b>{{ formatCount(slotRemaining(slot)) }}</b></span>
                    </div>
                    <div v-if="isSlotClosed(slot)" class="wds-slot-tip is-closed">该时段已关闭停售，请选择其他时段或日期</div>
                    <div v-else-if="isSlotSoldOut(slot)" class="wds-slot-tip is-soldout">该时段余票已售罄，请选择其他时段或日期</div>
                    <div v-else-if="isSlotTight(slot)" class="wds-slot-tip is-tight">余票紧张，建议尽快提交预约</div>
                  </button>
                </div>
                <a-empty v-else-if="!slotsLoading" description="该日期暂无库存批次">
                  <a-button type="primary" ghost @click="selectDate(quickDates.find((d) => !d.disabled)?.value || '')">
                    更换日期
                  </a-button>
                </a-empty>
              </template>

              <template v-else>
                <div v-if="globalPoolView" class="wds-global-card" :class="{ 'is-unavailable': !globalAvailable }">
                  <div class="wds-global-top">
                    <span class="wds-global-title"><ThunderboltOutlined /> 当日通用 · {{ bizDate }}（{{ weekdayText }}）</span>
                    <span v-if="globalClosed" class="wds-state is-gray">已关闭</span>
                    <span v-else-if="globalSoldOut" class="wds-state is-red">已售罄</span>
                    <span v-else-if="isGlobalTight" class="wds-state is-orange">余票紧张</span>
                    <span v-else class="wds-state is-green">可预约</span>
                  </div>
                  <div class="wds-global-desc">不区分上午 / 下午，当日开放时间内均可入园；系统按日库存池原子锁定。</div>
                  <div
                    class="wds-slot-progress wds-global-progress"
                    :class="{ 'is-tight': isGlobalTight, 'is-soldout': globalSoldOut && !globalClosed, 'is-closed': globalClosed }"
                  >
                    <i :style="{ width: `${slotPercent(globalPoolView)}%` }"></i>
                  </div>
                  <div class="wds-slot-stats">
                    <span>总容量 <b>{{ formatCount(Number(globalPoolView.capacity || 0)) }}</b></span>
                    <span>已售 <b>{{ formatCount(Number(globalPoolView.sold || 0)) }}</b></span>
                    <span>锁定 <b>{{ formatCount(Number(globalPoolView.locked || 0)) }}</b></span>
                    <span class="wds-slot-remain">剩余 <b>{{ formatCount(slotRemaining(globalPoolView)) }}</b> 张</span>
                  </div>
                  <div v-if="!globalAvailable" class="wds-slot-tip is-soldout">
                    {{ globalClosed ? '当日库存已关闭，请更换游玩日期' : '当日余票已售罄，请更换游玩日期' }}
                  </div>
                </div>
                <a-alert
                  v-else-if="!slotsLoading"
                  type="info"
                  show-icon
                  message="当日通用，无需选择时段"
                  description="该套餐不含金顶，不占用分时批次，选择游玩日期后即可直接预约。"
                />
              </template>
            </a-spin>

            <div v-if="lastRefreshAt" class="wds-refresh-hint">
              <ReloadOutlined /> 最近刷新 {{ lastRefreshAt }} · 每 20 秒自动刷新库存
            </div>
          </section>

          <!-- 步骤 4：联系人与游客实名 -->
          <section v-else-if="step === 4" class="wds-panel">
            <div class="wds-panel-title">
              <h2>联系人与游客实名</h2>
              <p>联系人用于接收订单通知；每位游客对应一张票，实名套餐须填写真实姓名与 18 位身份证号</p>
            </div>

            <div class="wds-sub-title">联系人信息</div>
            <div class="wds-contact-grid">
              <div class="wds-field">
                <label>联系人姓名 <i>*</i></label>
                <a-input
                  v-model:value="contactName"
                  size="large"
                  placeholder="请输入联系人姓名"
                  :maxlength="NAME_MAX_LENGTH"
                  allow-clear
                  :status="contactErrors.name ? 'error' : ''"
                >
                  <template #prefix><UserOutlined /></template>
                </a-input>
                <div v-if="contactErrors.name" class="wds-field-error">{{ contactErrors.name }}</div>
              </div>
              <div class="wds-field">
                <label>手机号码 <i>*</i></label>
                <a-input
                  v-model:value="contactPhone"
                  size="large"
                  placeholder="请输入 11 位手机号"
                  :maxlength="11"
                  allow-clear
                  :status="contactErrors.phone ? 'error' : ''"
                >
                  <template #prefix><MobileOutlined /></template>
                </a-input>
                <div v-if="contactErrors.phone" class="wds-field-error">{{ contactErrors.phone }}</div>
              </div>
            </div>

            <div class="wds-sub-title wds-sub-title-row">
              <span>游客实名信息 <em>共 {{ visitors.length }} 人 · 每位游客一张票</em></span>
              <span v-if="selectedType?.needRealname === '1'" class="wds-sub-badge">本套餐需实名</span>
            </div>

            <div class="wds-visitor-list">
              <div v-for="(visitor, index) in visitors" :key="index" class="wds-visitor-card">
                <div class="wds-visitor-index">{{ index + 1 }}</div>
                <div class="wds-visitor-fields">
                  <div class="wds-visitor-field">
                    <a-input
                      v-model:value="visitor.visitorName"
                      size="large"
                      placeholder="游客姓名"
                      :maxlength="NAME_MAX_LENGTH"
                      allow-clear
                      :status="visitorErrors[index]?.name ? 'error' : ''"
                    >
                      <template #prefix><UserOutlined /></template>
                    </a-input>
                    <div v-if="visitorErrors[index]?.name" class="wds-field-error">{{ visitorErrors[index]?.name }}</div>
                  </div>
                  <div class="wds-visitor-field">
                    <a-input
                      v-model:value="visitor.visitorIdCard"
                      size="large"
                      :placeholder="needRealname ? '身份证号（18 位，末位可为 X）' : '身份证号（选填）'"
                      :maxlength="18"
                      allow-clear
                      :status="visitorErrors[index]?.idCard ? 'error' : ''"
                    >
                      <template #prefix><IdcardOutlined /></template>
                    </a-input>
                    <div v-if="visitorErrors[index]?.idCard" class="wds-field-error">{{ visitorErrors[index]?.idCard }}</div>
                  </div>
                </div>
                <button
                  type="button"
                  class="wds-visitor-remove"
                  :disabled="visitors.length <= 1"
                  title="删除该游客"
                  @click="removeVisitor(index)"
                >
                  <DeleteOutlined />
                </button>
              </div>
            </div>

            <button
              type="button"
              class="wds-add-visitor"
              :disabled="visitors.length >= MAX_VISITORS"
              @click="addVisitor"
            >
              <PlusOutlined /> 添加游客（{{ visitors.length }}/{{ MAX_VISITORS }}）
            </button>

            <div class="wds-flow-tip">
              <InfoCircleOutlined />
              同一游玩日期、同一证件号不可重复预约同一票种；同一游客同一天仅可预订一份含金顶套餐；同一订单内不可使用重复证件号。
            </div>
          </section>

          <!-- 步骤 5：预约须知 -->
          <section v-else class="wds-panel">
            <div class="wds-panel-title">
              <h2>预约须知</h2>
              <p>请仔细阅读并勾选同意后提交预约</p>
            </div>

            <div class="wds-notice-list">
              <div v-for="(text, idx) in NOTICE_ITEMS" :key="idx" class="wds-notice-item">
                <span class="wds-notice-no">{{ idx + 1 }}</span>
                <span>{{ text }}</span>
              </div>
            </div>

            <label class="wds-agree-box" :class="{ 'is-checked': agreed }">
              <a-checkbox v-model:checked="agreed" />
              <span>我已阅读并同意《预约须知》，所填联系人与游客信息真实有效</span>
            </label>
            <div v-if="!agreed" class="wds-agree-tip">请先勾选同意《预约须知》，未勾选不可提交预约</div>

            <div v-if="submitError" class="wds-inline-error">
              <a-alert type="error" show-icon :message="submitError" />
            </div>
          </section>
        </template>

        <!-- 步骤 6：下单结果 / 支付 -->
        <template v-else-if="order">
          <section class="wds-panel">
            <template v-if="order.orderStatus === '0'">
              <div class="wds-result-head is-pending">
                <div class="wds-result-icon"><PayCircleOutlined /></div>
                <div>
                  <h2>订单已提交，库存已为您锁定</h2>
                  <p>请在支付完成前不要关闭页面；支付成功后锁定库存转为已售并生成正式电子票。</p>
                </div>
                <span class="wds-state is-orange">待支付</span>
              </div>

              <div class="wds-order-card">
                <div class="wds-order-no">订单号：{{ order.orderNo }}</div>
                <div class="wds-order-amount"><small>¥</small>{{ formatMoney(order.totalAmount) }}</div>
                <div class="wds-order-amount-label">应付金额</div>
              </div>

              <div class="wds-ticket-list">
                <div v-for="(item, index) in order.orderItems" :key="item.id" class="wds-ticket-card">
                  <div class="wds-ticket-no">{{ index + 1 }}</div>
                  <div class="wds-ticket-info">
                    <div class="wds-ticket-type">{{ item.typeName }}</div>
                    <div class="wds-ticket-meta">{{ item.visitorName }} · {{ maskIdCard(item.visitorIdCard) }}</div>
                    <div class="wds-ticket-slot">{{ item.bizDate }} · {{ orderSlotText(item) }}</div>
                  </div>
                  <div class="wds-ticket-code">
                    <span class="wds-ticket-code-label">核销码（支付后生效）</span>
                    <span class="wds-ticket-code-value">{{ item.verifyCode }}</span>
                  </div>
                </div>
              </div>

              <div class="wds-result-actions">
                <a-button size="large" :loading="cancelling" @click="handleCancel">取消订单</a-button>
                <a-button type="primary" size="large" class="wds-primary-btn" :loading="paying" @click="handlePay">
                  <PayCircleOutlined /> 模拟支付 ¥{{ formatMoney(order.totalAmount) }}
                </a-button>
              </div>
            </template>

            <template v-else-if="order.orderStatus === '1' || order.orderStatus === '2'">
              <div class="wds-result-head is-success">
                <CheckCircleFilled class="wds-result-icon-fill" />
                <div>
                  <h2>支付成功，电子票已生成</h2>
                  <p>订单号 {{ order.orderNo }} · 实付 ¥{{ formatMoney(order.payAmount) }} · 共 {{ order.orderItems?.length || 0 }} 张</p>
                </div>
              </div>

              <div class="wds-ticket-list">
                <div v-for="(item, index) in order.orderItems" :key="item.id" class="wds-ticket-card is-paid">
                  <div class="wds-ticket-no">{{ index + 1 }}</div>
                  <div class="wds-ticket-info">
                    <div class="wds-ticket-type">{{ item.typeName }} <span class="wds-state is-green">已出票</span></div>
                    <div class="wds-ticket-meta">{{ item.visitorName }} · {{ maskIdCard(item.visitorIdCard) }}</div>
                    <div class="wds-ticket-slot">{{ item.bizDate }} · {{ orderSlotText(item) }}</div>
                  </div>
                  <div class="wds-ticket-code">
                    <span class="wds-ticket-code-label">入园核销码</span>
                    <span class="wds-ticket-code-value">{{ item.verifyCode }}</span>
                  </div>
                </div>
              </div>

              <div class="wds-flow-tip is-green">
                <SafetyCertificateOutlined />
                请携带本人身份证件，在预约日期对应时段前往景区，向工作人员出示或报出核销码完成核销。未核销的整单可在后台退票，库存自动回补。
              </div>

              <div class="wds-result-actions">
                <a-button type="primary" size="large" class="wds-primary-btn" @click="goTickets">
                  <ReloadOutlined /> 继续预约
                </a-button>
              </div>
            </template>

            <template v-else>
              <div class="wds-result-head">
                <div class="wds-result-icon is-gray"><InfoCircleOutlined /></div>
                <div>
                  <h2>订单状态：{{ ORDER_STATUS_MAP[order.orderStatus]?.text || '未知' }}</h2>
                  <p>订单号 {{ order.orderNo }}，锁定的库存已释放，可重新预约。</p>
                </div>
              </div>
              <div class="wds-result-actions">
                <a-button type="primary" size="large" class="wds-primary-btn" @click="goTickets">
                  <ReloadOutlined /> 重新预约
                </a-button>
              </div>
            </template>
          </section>
        </template>
      </a-spin>
    </main>

    <!-- 底部吸底结算栏（唯一主按钮） -->
    <div v-if="step <= 5" class="wds-checkout-bar">
      <div class="wds-checkout-inner">
        <div class="wds-checkout-info">
          <div class="wds-checkout-pkg">
            {{ selectedType?.typeName || '请选择套餐' }}
            <span v-if="selectedType?.categoryName" class="wds-checkout-cat">{{ selectedType.categoryName }}</span>
          </div>
          <div class="wds-checkout-meta">
            <span>{{ bizDate || '未选日期' }}</span>
            <span class="wds-dot">·</span>
            <span>{{ summarySlotText }}</span>
            <span class="wds-dot">·</span>
            <span>{{ visitors.length }} 人</span>
          </div>
          <div class="wds-checkout-total">
            合计 <b><small>¥</small>{{ formatMoney(totalAmount) }}</b>
          </div>
        </div>
        <div class="wds-checkout-action">
          <div class="wds-checkout-btns">
            <a-button v-if="step > 1" size="large" class="wds-prev-btn" @click="goPrev">上一步</a-button>
            <a-button
              type="primary"
              size="large"
              class="wds-checkout-cta"
              :disabled="ctaDisabled"
              @click="handleCta"
            >
              {{ ctaText }}
            </a-button>
          </div>
          <div v-if="ctaTip" class="wds-checkout-tip">{{ ctaTip }}</div>
        </div>
      </div>
    </div>
    </template>

    <!-- 游客预约填写页底部：进入后台管理（票务目录页的入口在目录组件 footer 内；都走独立前台布局，不出现后台侧边栏） -->
    <footer v-if="!catalogMode" class="wds-booking-foot is-flow">
      <div class="wds-booking-foot-inner">
        <span class="wds-booking-foot-text">
          <SafetyCertificateOutlined /> 游客预约前台 · 实名制分时预约，本页面不显示后台菜单
        </span>
        <button type="button" class="wds-booking-admin-btn" @click="handleAdmin">
          <SettingOutlined />
          <span>进入后台管理</span>
        </button>
      </div>
    </footer>

    <!-- 提交前确认订单弹层 -->
    <a-modal
      v-model:open="confirmOpen"
      title="确认订单"
      :footer="null"
      :mask-closable="false"
      :width="520"
      class="wds-confirm-modal"
      @cancel="confirmOpen = false"
    >
      <div class="wds-confirm-body">
        <div class="wds-confirm-pkg">
          <div class="wds-confirm-pkg-name">{{ selectedType?.typeName }}</div>
          <div class="wds-confirm-pkg-desc">{{ selectedType?.ticketDesc }}</div>
          <div class="wds-confirm-pkg-tags">
            <span v-if="advanceDays > 0" class="wds-tag is-red">提前{{ advanceDays }}天预订</span>
            <span v-if="selectedType?.needRealname === '1'" class="wds-tag is-gold">需实名</span>
            <span v-if="needsSlot" class="wds-tag is-blue">分时预约</span>
            <span v-else class="wds-tag is-green">当日通用</span>
          </div>
        </div>

        <div class="wds-confirm-rows">
          <div class="wds-confirm-row">
            <span>游玩日期</span>
            <strong>{{ bizDate }}（{{ weekdayText }}）</strong>
          </div>
          <div class="wds-confirm-row">
            <span>入园时段</span>
            <strong>{{ summarySlotText }}</strong>
          </div>
          <div class="wds-confirm-row">
            <span>联系人</span>
            <strong>{{ contactName }} {{ contactPhone }}</strong>
          </div>
          <div class="wds-confirm-row">
            <span>票面单价</span>
            <strong>¥{{ formatMoney(unitPrice) }}</strong>
          </div>
          <div class="wds-confirm-row">
            <span>数量</span>
            <strong>{{ visitors.length }} 张</strong>
          </div>
          <div class="wds-confirm-row">
            <span>预约须知</span>
            <strong>
              <span v-if="agreed" class="wds-state is-green">已勾选同意</span>
              <span v-else class="wds-state is-orange">未勾选</span>
            </strong>
          </div>
          <div class="wds-confirm-row is-total">
            <span>合计金额</span>
            <strong class="wds-confirm-total"><small>¥</small>{{ formatMoney(totalAmount) }}</strong>
          </div>
        </div>

        <div class="wds-confirm-visitors">
          <div class="wds-confirm-visitors-title">游客实名（脱敏展示）</div>
          <div v-for="(visitor, index) in visitors" :key="index" class="wds-confirm-visitor">
            <span class="wds-confirm-visitor-no">{{ index + 1 }}</span>
            <span class="wds-confirm-visitor-name">{{ visitor.visitorName }}</span>
            <span class="wds-confirm-visitor-id">{{ maskIdCard(visitor.visitorIdCard) }}</span>
          </div>
        </div>

        <a-alert
          v-if="submitError"
          type="error"
          show-icon
          :message="submitError"
          class="wds-confirm-error"
        />
      </div>

      <div class="wds-confirm-foot">
        <a-button size="large" :disabled="placing" @click="confirmOpen = false">返回修改</a-button>
        <a-button
          type="primary"
          size="large"
          class="wds-primary-btn wds-confirm-submit"
          :loading="placing"
          :disabled="placing || !agreed"
          @click="confirmSubmit"
        >
          确认提交 · 立即下单（¥{{ formatMoney(totalAmount) }}）
        </a-button>
      </div>
    </a-modal>

    <!-- 费用说明弹窗（预约填写页） -->
    <a-modal
      v-model:open="flowFeeOpen"
      title="费用说明"
      :footer="null"
      :width="520"
      centered
      class="wds-confirm-modal"
      @cancel="flowFeeOpen = false"
    >
      <div v-if="selectedType" class="wds-flow-fee">
        <div class="wds-flow-fee-title">{{ selectedType.typeName }}</div>
        <p class="wds-flow-fee-desc">{{ selectedType.feeDesc || selectedType.ticketDesc }}</p>
        <div class="wds-flow-fee-meta">
          <span>票面单价：¥{{ formatMoney(selectedType.price) }}</span>
          <span>{{ needsSlot ? '含金顶/分时套餐 · 需选择入园时段' : '不含金顶 · 当日通用无需选时段' }}</span>
        </div>
      </div>
      <div class="wds-confirm-foot">
        <a-button type="primary" class="wds-primary-btn" @click="flowFeeOpen = false">我知道了</a-button>
      </div>
    </a-modal>

    <!-- 悬浮桌宠：国风小仙鹤（避开底部吸底结算栏） -->
    <WdsCranePet :bottom="catalogMode ? 24 : 116" />
  </div>
</template>

<script setup lang="ts">
  import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';
  import { useRoute, useRouter } from 'vue-router';
  import dayjs from 'dayjs';
  import { message } from 'ant-design-vue';
  import {
    ArrowLeftOutlined,
    CheckCircleFilled,
    CheckOutlined,
    ClockCircleOutlined,
    DeleteOutlined,
    IdcardOutlined,
    InfoCircleOutlined,
    MobileOutlined,
    PayCircleOutlined,
    PlusOutlined,
    ReloadOutlined,
    SafetyCertificateOutlined,
    SettingOutlined,
    ThunderboltOutlined,
    UserOutlined,
  } from '@ant-design/icons-vue';
  import FrontHeader from '../shared/FrontHeader.vue';
  import { goAdmin } from '../shared/frontNav';
  import WdsMountainBackdrop from './WdsMountainBackdrop.vue';
  import WdsTicketCatalog from './WdsTicketCatalog.vue';
  import WdsCranePet from './WdsCranePet.vue';
  import {
    cancelOrder,
    listAvailableSlots,
    listTypeOptions,
    payOrder,
    placeOrder,
    type Order,
    type PlaceOrderPayload,
    type TicketSlot,
    type TicketType,
  } from './api';
  import {
    createVisitor,
    ID_CARD_REGEX,
    MAX_VISITORS,
    NAME_MAX_LENGTH,
    NAME_MIN_LENGTH,
    PHONE_REGEX,
    type VisitorForm,
  } from './data';
  import { formatMoney, maskIdCard, ORDER_STATUS_MAP } from '../shared/format';
  import { getErrorMessage } from '../shared/request';
  import { formatCount } from '../shared/stats';

  defineOptions({ name: 'WdsBooking' });

  const FLOW_STEPS = [
    { no: 1, label: '确认套餐' },
    { no: 2, label: '游玩日期' },
    { no: 3, label: '入园时段' },
    { no: 4, label: '游客实名' },
    { no: 5, label: '预约须知' },
  ];

  const NOTICE_ITEMS = [
    '门票仅限所选游玩日当天检票入园，逾期无法检票；核销后3日内有效。',
    '实名制一证一票：同一游玩日期、同一证件号不可重复预约同一票种；同一游客同一天仅可预订一份含金顶套餐。',
    '含金顶及索道等分时套餐须按所选入园时段检票，售罄或已关闭时段不可预订。',
    '提前预订套餐须至少提前套餐标注的天数预订，当日不可预订。',
    '未核销的整单可申请退票，库存自动回补；门票一经核销不可退票。',
  ];

  const route = useRoute();
  const router = useRouter();

  /** 无 typeId 时展示票务预订页（分类 + 套餐卡片），带 typeId 进入单列预约填写流程 */
  const catalogMode = computed(() => !route.query.typeId);
  const catalogCategory = computed(() => String(route.query.cat || ''));
  const flowFeeOpen = ref(false);

  const step = ref(1);

  const types = ref<TicketType[]>([]);
  const typesLoading = ref(false);
  const selectedTypeId = ref<string>();

  const bizDate = ref('');
  const slots = ref<TicketSlot[]>([]);
  const slotsLoading = ref(false);
  const selectedSlotId = ref<string>();
  const lastRefreshAt = ref('');

  const visitors = ref<VisitorForm[]>([createVisitor()]);
  const contactName = ref('');
  const contactPhone = ref('');
  const agreed = ref(false);

  const placing = ref(false);
  const paying = ref(false);
  const cancelling = ref(false);
  const order = ref<Order | null>(null);
  const submitError = ref('');

  const confirmOpen = ref(false);

  const selectedType = computed(() => types.value.find((item) => item.id === selectedTypeId.value));
  const advanceDays = computed(() => Number(selectedType.value?.advanceDays || 0));
  /** 含金顶或 SLOT 套餐需要选择入园时段；不含金顶的 GLOBAL 套餐当日通用 */
  const needsSlot = computed(
    () =>
      !!selectedType.value &&
      (selectedType.value.includeJinding === '1' || selectedType.value.stockMode === 'SLOT')
  );
  const isGlobal = computed(() => !!selectedType.value && !needsSlot.value);
  const needRealname = computed(() => selectedType.value?.needRealname === '1');

  const selectedSlot = computed(() => slots.value.find((item) => item.id === selectedSlotId.value));
  const globalPoolView = computed<TicketSlot | null>(() => (isGlobal.value ? slots.value[0] || null : null));
  const unitPrice = computed(() => Number(selectedType.value?.price ?? 0));
  const totalAmount = computed(() => unitPrice.value * visitors.value.length);

  const earliestDate = computed(() => dayjs().add(advanceDays.value, 'day').format('YYYY-MM-DD'));

  const quickDates = computed(() => {
    const weekNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    const base = dayjs().startOf('day');
    return Array.from({ length: 7 }).map((_, index) => {
      const d = base.add(index, 'day');
      return {
        value: d.format('YYYY-MM-DD'),
        label: index === 0 ? '今天' : index === 1 ? '明天' : weekNames[d.day()],
        sub: d.format('MM-DD'),
        disabled: index < advanceDays.value,
      };
    });
  });

  const dateValid = computed(
    () => !!bizDate.value && quickDates.value.some((d) => d.value === bizDate.value && !d.disabled)
  );

  const weekdayText = computed(() => {
    if (!bizDate.value) return '';
    const weekNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    return weekNames[dayjs(bizDate.value).day()];
  });

  function hhmm(value?: string | null) {
    return (value || '').slice(0, 5);
  }

  function slotPeriod(slot: TicketSlot) {
    return (slot.startTime || '') < '12:00:00' ? '上午场' : '下午场';
  }

  /** 订单/票明细的时段展示：GLOBAL 显示全天通用，分时显示上午场/下午场 + 起止时间 */
  function orderSlotText(item: { stockMode?: string; startTime?: string; endTime?: string }) {
    if (!item) return '-';
    if (item.stockMode === 'GLOBAL' || (item.startTime === '00:00:00' && item.endTime === '23:59:59')) {
      return '全天通用';
    }
    return `${(item.startTime || '') < '12:00:00' ? '上午场' : '下午场'} ${hhmm(item.startTime)}-${hhmm(item.endTime)}`;
  }

  function slotRemaining(slot: TicketSlot | null | undefined): number {
    if (!slot) return 0;
    if (slot.remaining !== undefined && slot.remaining !== null) return Math.max(0, Number(slot.remaining));
    return Math.max(0, Number(slot.capacity || 0) - Number(slot.sold || 0) - Number(slot.locked || 0));
  }

  function slotPercent(slot: TicketSlot | null | undefined): number {
    if (!slot) return 0;
    const capacity = Number(slot.capacity || 0);
    if (capacity <= 0) return 0;
    return Math.min(100, Math.max(0, Math.round((slotRemaining(slot) / capacity) * 100)));
  }

  function isSlotClosed(slot: TicketSlot | null | undefined): boolean {
    return !!slot && slot.status !== '1';
  }

  function isSlotSoldOut(slot: TicketSlot | null | undefined): boolean {
    return slotRemaining(slot) <= 0 && !isSlotClosed(slot);
  }

  function isSlotSelectable(slot: TicketSlot | null | undefined): boolean {
    return !!slot && !isSlotClosed(slot) && slotRemaining(slot) > 0;
  }

  function isSlotTight(slot: TicketSlot | null | undefined): boolean {
    if (!slot || isSlotClosed(slot)) return false;
    const remain = slotRemaining(slot);
    const capacity = Number(slot.capacity || 0);
    if (remain <= 0) return false;
    return remain < 500 || (capacity > 0 && remain / capacity <= 0.1);
  }

  const globalClosed = computed(() => !!globalPoolView.value && isSlotClosed(globalPoolView.value));
  const globalSoldOut = computed(() => !!globalPoolView.value && slotRemaining(globalPoolView.value) <= 0);
  const globalAvailable = computed(() => !globalPoolView.value || (!globalClosed.value && !globalSoldOut.value));
  const isGlobalTight = computed(
    () => !!globalPoolView.value && !globalClosed.value && isSlotTight(globalPoolView.value)
  );

  const stockReady = computed(() => {
    if (!selectedType.value) return false;
    if (needsSlot.value) return !!selectedSlotId.value && isSlotSelectable(selectedSlot.value);
    return globalAvailable.value;
  });

  const summarySlotText = computed(() => {
    if (isGlobal.value) return '当日通用 · 无需选时段';
    if (!selectedSlot.value) return '待选择时段';
    return `${slotPeriod(selectedSlot.value)} ${hhmm(selectedSlot.value.startTime)}-${hhmm(selectedSlot.value.endTime)}`;
  });

  function validateName(value: string, label: string): string {
    const name = value.trim();
    if (!name) return `请填写${label}姓名`;
    if (name.length < NAME_MIN_LENGTH || name.length > NAME_MAX_LENGTH) {
      return `${label}姓名需为 ${NAME_MIN_LENGTH}-${NAME_MAX_LENGTH} 个字符`;
    }
    return '';
  }

  const contactErrors = computed(() => {
    const errors: { name?: string; phone?: string } = {};
    const nameError = validateName(contactName.value, '联系人');
    if (nameError) errors.name = nameError;
    const phone = contactPhone.value.trim();
    if (!phone) errors.phone = '请填写联系人手机号';
    else if (!PHONE_REGEX.test(phone)) errors.phone = '手机号格式不正确，应为 11 位大陆手机号';
    return errors;
  });

  const visitorErrors = computed<{ name?: string; idCard?: string }[]>(() => {
    const seen = new Map<string, number>();
    const realname = needRealname.value;
    return visitors.value.map((visitor, index) => {
      const errors: { name?: string; idCard?: string } = {};
      const nameError = validateName(visitor.visitorName, '游客');
      if (nameError) errors.name = nameError;
      const idCard = visitor.visitorIdCard.trim().toUpperCase();
      if (realname) {
        if (!idCard) errors.idCard = '请填写身份证号';
        else if (!ID_CARD_REGEX.test(idCard)) errors.idCard = '身份证号格式不正确（18 位，末位可为 X）';
        else if (seen.has(idCard)) errors.idCard = `与第 ${seen.get(idCard)} 位游客证件号重复`;
        else seen.set(idCard, index + 1);
      }
      return errors;
    });
  });

  const step4Valid = computed(() => {
    if (contactErrors.value.name || contactErrors.value.phone) return false;
    if (!visitors.value.length) return false;
    return visitorErrors.value.every((item) => !item.name && !item.idCard);
  });

  const step4MissingCount = computed(() => {
    let missing = 0;
    if (contactErrors.value.name) missing++;
    if (contactErrors.value.phone) missing++;
    visitorErrors.value.forEach((item) => {
      if (item.name) missing++;
      if (item.idCard) missing++;
    });
    return missing;
  });

  const ctaText = computed(() => {
    if (step.value === 1) return '下一步：选择日期';
    if (step.value === 2) return '下一步：选择入园时段';
    if (step.value === 3) return '下一步：填写游客信息';
    if (step.value === 4) return '下一步：确认预约须知';
    return `提交预约（¥${formatMoney(totalAmount.value)}）`;
  });

  const ctaDisabled = computed(() => {
    if (step.value === 1) return !selectedType.value;
    if (step.value === 2) return !dateValid.value;
    if (step.value === 3) return !stockReady.value;
    if (step.value === 4) return !step4Valid.value;
    return !agreed.value || !stockReady.value || !step4Valid.value;
  });

  const ctaTip = computed(() => {
    if (step.value === 1) return selectedType.value ? '' : '请选择套餐';
    if (step.value === 2) return dateValid.value ? '' : '请选择可预订的游玩日期';
    if (step.value === 3) {
      if (stockReady.value) return '';
      if (slotsLoading.value) return '正在查询实时库存...';
      if (needsSlot.value) {
        if (!slots.value.length) return '该日期暂无库存批次，请返回更换日期';
        if (slots.value.every((slot) => !isSlotSelectable(slot))) {
          return slots.value.some((slot) => !isSlotClosed(slot))
            ? '该日期时段已售罄，请返回更换日期'
            : '该日期时段已关闭，请返回更换日期';
        }
        return '请选择有余量的入园时段';
      }
      return globalClosed.value ? '当日库存已关闭，请返回更换日期' : '当日余票已售罄，请返回更换日期';
    }
    if (step.value === 4) {
      if (step4Valid.value) return '';
      return step4MissingCount.value > 0
        ? `还有 ${step4MissingCount.value} 项信息未完善，请检查标红字段`
        : '请完善联系人与游客实名信息';
    }
    if (!agreed.value) return '请先阅读并勾选同意《预约须知》';
    if (!stockReady.value) return '库存已发生变化，请返回上一步重新选择';
    if (!step4Valid.value) return '请返回上一步完善游客实名信息';
    return '点击「提交预约」后核对订单并确认下单';
  });

  /** 当前可订余量（GLOBAL 无库存池时视为充足） */
  function currentRemain(): number {
    if (needsSlot.value) return slotRemaining(selectedSlot.value);
    return globalPoolView.value ? slotRemaining(globalPoolView.value) : Number.POSITIVE_INFINITY;
  }

  let slotsReqSeq = 0;

  async function loadSlots(opts: { silent?: boolean } = {}) {
    const seq = ++slotsReqSeq;
    const typeId = selectedTypeId.value;
    const date = bizDate.value;
    if (!typeId || !date) {
      slots.value = [];
      selectedSlotId.value = undefined;
      slotsLoading.value = false;
      return;
    }
    if (!opts.silent) slotsLoading.value = true;
    try {
      const list = (await listAvailableSlots(typeId, date, true)) || [];
      if (seq !== slotsReqSeq) return;
      slots.value = list;
      lastRefreshAt.value = dayjs().format('HH:mm:ss');
      if (isGlobal.value) {
        selectedSlotId.value = list[0]?.id;
      } else {
        const current = list.find((slot) => slot.id === selectedSlotId.value && isSlotSelectable(slot));
        selectedSlotId.value = current?.id || list.find((slot) => isSlotSelectable(slot))?.id;
      }
    } catch (e) {
      if (seq !== slotsReqSeq) return;
      if (opts.silent) return;
      slots.value = [];
      selectedSlotId.value = undefined;
      message.error(getErrorMessage(e, '库存查询失败，请稍后重试'));
    } finally {
      if (seq === slotsReqSeq) slotsLoading.value = false;
    }
  }

  async function applyType(typeId: string) {
    selectedTypeId.value = typeId;
    selectedSlotId.value = undefined;
    slots.value = [];
    agreed.value = false;
    submitError.value = '';
    bizDate.value = dayjs().add(advanceDays.value, 'day').format('YYYY-MM-DD');
    await loadSlots();
  }

  async function selectDate(date: string) {
    if (!date) return;
    const chip = quickDates.value.find((d) => d.value === date);
    if (!chip || chip.disabled) {
      message.warning('该日期不可预订，请选择可预订日期');
      return;
    }
    if (bizDate.value === date) return;
    bizDate.value = date;
    selectedSlotId.value = undefined;
    submitError.value = '';
    await loadSlots();
  }

  function selectSlot(slotId: string) {
    const slot = slots.value.find((item) => item.id === slotId);
    if (!slot || !isSlotSelectable(slot)) {
      message.warning(isSlotClosed(slot) ? '该时段已关闭停售，请选择其他时段' : '该时段余票已售罄，请选择其他时段');
      return;
    }
    selectedSlotId.value = slotId;
    submitError.value = '';
  }

  function goTickets() {
    router.push('/wds/booking');
  }

  /** 底部「进入后台管理」：已登录进后台票务首页，未登录进登录页 */
  function handleAdmin() {
    goAdmin(router);
  }

  /** 点击套餐卡片「立即预订」：带入套餐进入单列预约填写 */
  function goBooking(item: TicketType) {
    if (!item?.id) return;
    router.push({ path: '/wds/booking', query: { typeId: item.id as string } });
  }

  /** 重置预约填写流程状态（返回票务预订列表时清空上一单信息） */
  function resetFlow() {
    step.value = 1;
    selectedTypeId.value = undefined;
    selectedSlotId.value = undefined;
    slots.value = [];
    bizDate.value = '';
    visitors.value = [createVisitor()];
    contactName.value = '';
    contactPhone.value = '';
    agreed.value = false;
    order.value = null;
    submitError.value = '';
    confirmOpen.value = false;
    flowFeeOpen.value = false;
    placing.value = false;
    paying.value = false;
    cancelling.value = false;
  }

  async function openType(typeId: string) {
    if (!types.value.length) {
      types.value = (await listTypeOptions()) || [];
    }
    const matched = types.value.find((item) => item.id === typeId);
    if (!matched?.id) {
      message.warning('套餐不存在或已下架，请重新选择');
      router.replace('/wds/booking');
      return;
    }
    resetFlow();
    await applyType(matched.id as string);
  }

  function goPrev() {
    if (step.value > 1) {
      step.value -= 1;
      submitError.value = '';
    }
  }

  function addVisitor() {
    if (visitors.value.length >= MAX_VISITORS) {
      message.warning(`单笔订单最多添加 ${MAX_VISITORS} 位游客`);
      return;
    }
    visitors.value.push(createVisitor());
    submitError.value = '';
  }

  function removeVisitor(index: number) {
    if (visitors.value.length <= 1) return;
    visitors.value.splice(index, 1);
    submitError.value = '';
  }

  function scrollToFirstError() {
    nextTick(() => {
      const el = document.querySelector('.wds-booking .wds-field-error') as HTMLElement | null;
      if (el && typeof el.scrollIntoView === 'function') {
        el.scrollIntoView({ behavior: 'smooth', block: 'center' });
      }
    });
  }

  async function handleCta() {
    if (ctaDisabled.value) {
      if (ctaTip.value) message.warning(ctaTip.value);
      return;
    }
    if (step.value === 1) {
      step.value = 2;
      return;
    }
    if (step.value === 2) {
      if (!dateValid.value) {
        message.warning(ctaTip.value || '请选择游玩日期');
        return;
      }
      step.value = 3;
      return;
    }
    if (step.value === 3) {
      await loadSlots({ silent: true });
      if (!stockReady.value) {
        message.warning(ctaTip.value || '所选库存不可用，请重新选择');
        return;
      }
      if (currentRemain() < visitors.value.length) {
        message.warning(`当前余票不足 ${visitors.value.length} 张，请减少人数或更换日期时段`);
        return;
      }
      step.value = 4;
      return;
    }
    if (step.value === 4) {
      if (!step4Valid.value) {
        message.warning(ctaTip.value || '请完善标红字段');
        scrollToFirstError();
        return;
      }
      step.value = 5;
      return;
    }
    // step 5：打开确认订单弹层
    if (!agreed.value) {
      message.warning('请先阅读并勾选同意《预约须知》');
      return;
    }
    await openConfirm();
  }

  async function openConfirm() {
    submitError.value = '';
    await loadSlots({ silent: true });
    if (!stockReady.value) {
      message.warning(ctaTip.value || '库存已发生变化，请返回上一步重新选择');
      return;
    }
    if (currentRemain() < visitors.value.length) {
      const tip = `当前余票不足 ${visitors.value.length} 张，请减少游客人数或更换日期时段`;
      submitError.value = tip;
      message.warning(tip);
      return;
    }
    confirmOpen.value = true;
  }

  async function confirmSubmit() {
    if (placing.value) return;
    if (!agreed.value) {
      message.warning('请先勾选同意《预约须知》');
      return;
    }
    if (!selectedTypeId.value) {
      message.warning('套餐信息已失效，请返回重新选择');
      return;
    }
    if (needsSlot.value && !selectedSlotId.value) {
      message.warning('请选择入园时段');
      return;
    }
    if (!step4Valid.value) {
      confirmOpen.value = false;
      step.value = 4;
      message.warning('请完善联系人与游客实名信息');
      return;
    }
    placing.value = true;
    submitError.value = '';
    try {
      // 提交前再次刷新库存，后端仍以条件 UPDATE 原子扣减作为最终防线
      await loadSlots({ silent: true });
      if (!stockReady.value) {
        const tip = ctaTip.value || '所选库存刚刚发生变化，请重新选择日期或时段';
        submitError.value = tip;
        message.warning(tip);
        return;
      }
      if (currentRemain() < visitors.value.length) {
        const tip = `当前余票不足 ${visitors.value.length} 张，请减少游客人数或更换日期时段`;
        submitError.value = tip;
        message.warning(tip);
        return;
      }
      const payload: PlaceOrderPayload = {
        contactName: contactName.value.trim(),
        contactPhone: contactPhone.value.trim(),
        items: visitors.value.map((visitor) => ({
          ticketTypeId: selectedTypeId.value as string,
          // 含金顶 / 分时套餐传所选时段；不含金顶当日通用套餐不传时段，由后端按日期解析日库存池
          slotId: needsSlot.value ? selectedSlotId.value : null,
          bizDate: bizDate.value,
          visitorName: visitor.visitorName.trim(),
          visitorIdCard: visitor.visitorIdCard.trim().toUpperCase(),
        })),
      };
      order.value = await placeOrder(payload);
      confirmOpen.value = false;
      submitError.value = '';
      step.value = 6;
      message.success('下单成功，库存已为您锁定，请完成支付');
    } catch (e) {
      const detail = getErrorMessage(e, '提交订单失败，请检查库存或稍后重试');
      submitError.value = detail;
      message.error(detail);
      await loadSlots({ silent: true });
    } finally {
      placing.value = false;
    }
  }

  async function handlePay() {
    if (!order.value) return;
    paying.value = true;
    try {
      order.value = await payOrder(order.value.id);
      message.success('支付成功，电子票已生成');
    } catch (e) {
      message.error(getErrorMessage(e, '支付失败，请稍后重试'));
    } finally {
      paying.value = false;
    }
  }

  async function handleCancel() {
    if (!order.value) return;
    cancelling.value = true;
    try {
      order.value = await cancelOrder(order.value.id);
      message.info('订单已取消，锁定库存已释放');
    } catch (e) {
      message.error(getErrorMessage(e, '取消订单失败'));
    } finally {
      cancelling.value = false;
    }
  }

  /** 进入页面：加载套餐并按 query.typeId 自动带入（缺省取第一个可售套餐） */
  async function initPage() {
    typesLoading.value = true;
    try {
      types.value = (await listTypeOptions()) || [];
      const queryTypeId = String(route.query.typeId || '');
      if (!queryTypeId) {
        // 票务预订页：只加载套餐列表，不预选套餐、不查询库存
        return;
      }
      const matched = types.value.find((item) => item.id === queryTypeId);
      if (!matched?.id) {
        message.warning('套餐不存在或已下架，请重新选择');
        router.replace('/wds/booking');
        return;
      }
      await applyType(matched.id as string);
    } catch (e) {
      message.error(getErrorMessage(e, '套餐加载失败，请稍后重试'));
    } finally {
      typesLoading.value = false;
    }
  }

  // 监听路由 typeId：卡片「立即预订」进入流程；返回列表时复位流程
  watch(
    () => route.query.typeId,
    async (val, oldVal) => {
      if (val === oldVal) return;
      if (val) {
        typesLoading.value = true;
        try {
          await openType(String(val));
        } catch (e) {
          message.error(getErrorMessage(e, '套餐加载失败，请稍后重试'));
        } finally {
          typesLoading.value = false;
        }
      } else {
        resetFlow();
      }
    }
  );

  let refreshTimer: ReturnType<typeof setInterval> | undefined;

  function stopAutoRefresh() {
    if (refreshTimer) {
      clearInterval(refreshTimer);
      refreshTimer = undefined;
    }
  }

  function startAutoRefresh() {
    stopAutoRefresh();
    refreshTimer = setInterval(() => {
      if (order.value || !selectedTypeId.value) return;
      if (step.value >= 2 && step.value <= 5) {
        loadSlots({ silent: true });
      }
    }, 20000);
  }

  onMounted(() => {
    initPage();
    startAutoRefresh();
  });

  onBeforeUnmount(stopAutoRefresh);
</script>

<style scoped>
  .wds-booking {
    --wds-ink: #2a1d16;
    --wds-red: #b02020;
    --wds-gold: #c8942c;
    --wds-bg: #f7f2e9;
    display: flex;
    flex-direction: column;
    min-height: 100vh;
    color: var(--wds-ink);
    background:
      radial-gradient(circle at 8% 0%, rgba(200, 148, 44, 0.1), transparent 30%),
      radial-gradient(circle at 94% 10%, rgba(176, 32, 32, 0.07), transparent 30%),
      var(--wds-bg);
  }

  .wds-flow {
    flex: 1;
    width: 100%;
    max-width: 640px;
    padding: 18px 14px 0;
    margin: 0 auto;
    box-sizing: border-box;
  }

  .wds-flow-head {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 14px;
  }

  .wds-flow-back {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    padding: 6px 12px;
    font-size: 13px;
    color: #7b5a3a;
    cursor: pointer;
    background: #fff;
    border: 1px solid #ecdcc4;
    border-radius: 999px;
  }

  .wds-flow-back:hover {
    color: #b02020;
    border-color: #e7c58a;
  }

  .wds-flow-head h1 {
    margin: 0;
    font-size: 20px;
    font-weight: 800;
    color: #5a1414;
  }

  /* 步骤指示 */
  .wds-flow-steps {
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    gap: 4px;
    padding: 12px 8px;
    margin-bottom: 12px;
    background: #fff;
    border: 1px solid #f0e3cf;
    border-radius: 14px;
  }

  .wds-flow-step {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 5px;
    color: #a3927d;
  }

  .wds-flow-step-no {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 26px;
    height: 26px;
    font-size: 12px;
    font-weight: 700;
    color: #a3927d;
    background: #f5eee2;
    border-radius: 50%;
  }

  .wds-flow-step-label {
    font-size: 11.5px;
    white-space: nowrap;
  }

  .wds-flow-step.is-active {
    color: #b02020;
  }

  .wds-flow-step.is-active .wds-flow-step-no {
    color: #fff;
    background: linear-gradient(135deg, #d13a2e, #b02020);
    box-shadow: 0 4px 10px rgba(176, 32, 32, 0.28);
  }

  .wds-flow-step.is-done {
    color: #0f6b3c;
  }

  .wds-flow-step.is-done .wds-flow-step-no {
    color: #fff;
    background: #2f9e6a;
  }

  .wds-panel {
    padding: 18px 16px 20px;
    background: #fff;
    border: 1px solid #f0e3cf;
    border-radius: 16px;
    box-shadow: 0 6px 20px rgba(120, 84, 40, 0.06);
  }

  .wds-panel-title {
    margin-bottom: 14px;
  }

  .wds-panel-title h2 {
    margin: 0;
    font-size: 17px;
    font-weight: 700;
    color: #3a2418;
  }

  .wds-panel-title p {
    margin: 5px 0 0;
    font-size: 12.5px;
    line-height: 1.6;
    color: #8a775f;
  }

  .wds-panel-title-row {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 10px;
  }

  .wds-panel-title-row > div {
    flex: 1;
    min-width: 0;
  }

  .wds-sub-title {
    margin: 4px 0 10px;
    font-size: 13.5px;
    font-weight: 700;
    color: #4a2c1e;
  }

  .wds-sub-title em {
    margin-left: 6px;
    font-size: 12px;
    font-style: normal;
    font-weight: 400;
    color: #9a8872;
  }

  .wds-sub-title-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    margin-top: 18px;
  }

  .wds-sub-badge {
    flex: none;
    padding: 2px 8px;
    font-size: 11px;
    color: #9a6414;
    background: #fff7e6;
    border: 1px solid #f2dfb8;
    border-radius: 999px;
  }

  /* 套餐卡 */
  .wds-pkg {
    padding: 16px;
    background: linear-gradient(160deg, #fffaf0, #fff);
    border: 1px solid #f2dfb8;
    border-radius: 14px;
  }

  .wds-pkg-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
  }

  .wds-pkg-cat {
    padding: 2px 10px;
    font-size: 12px;
    font-weight: 600;
    color: #8c1c1c;
    background: #ffe7b0;
    border-radius: 999px;
  }

  .wds-pkg-code {
    font-size: 11px;
    color: #b3a18c;
    font-family: Consolas, Menlo, monospace;
  }

  .wds-pkg-name {
    margin-top: 10px;
    font-size: 18px;
    font-weight: 700;
    line-height: 1.4;
    color: #2a1d16;
  }

  .wds-pkg-desc {
    margin-top: 6px;
    font-size: 13px;
    line-height: 1.65;
    color: #7b6650;
  }

  .wds-pkg-tags,
  .wds-confirm-pkg-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    margin-top: 10px;
  }

  .wds-tag {
    padding: 2px 9px;
    font-size: 11.5px;
    border-radius: 5px;
  }

  .wds-tag.is-red {
    color: #c02626;
    background: #fff1f0;
    border: 1px solid #ffd6d2;
  }

  .wds-tag.is-gold {
    color: #9a6414;
    background: #fff7e6;
    border: 1px solid #f2dfb8;
  }

  .wds-tag.is-blue {
    color: #1b5299;
    background: #eef5ff;
    border: 1px solid #cfe0f7;
  }

  .wds-tag.is-green {
    color: #0f6b3c;
    background: #edf8f1;
    border: 1px solid #c4e8d2;
  }

  .wds-pkg-price-row {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 10px;
    margin-top: 14px;
  }

  .wds-pkg-price {
    font-size: 26px;
    font-weight: 800;
    line-height: 1;
    color: #c02626;
  }

  .wds-pkg-price small {
    font-size: 14px;
    font-weight: 600;
  }

  .wds-pkg-price-unit {
    margin-left: 4px;
    font-size: 12px;
    color: #9a8872;
  }

  .wds-link-btn {
    padding: 4px 10px;
    font-size: 12.5px;
    color: #b02020;
    cursor: pointer;
    background: transparent;
    border: 1px solid #f0c4be;
    border-radius: 999px;
  }

  .wds-link-btn:hover {
    background: #fff1f0;
  }

  /* 日期选择 */
  .wds-date-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 8px;
  }

  .wds-date-chip {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 3px;
    padding: 11px 4px;
    cursor: pointer;
    background: #fdfaf4;
    border: 1.5px solid #efe2ce;
    border-radius: 12px;
    transition: all 0.18s;
  }

  .wds-date-chip:hover:not(.is-disabled) {
    border-color: #e7c58a;
    background: #fff7e6;
  }

  .wds-date-chip.is-active {
    color: #fff;
    background: linear-gradient(135deg, #d13a2e, #b02020);
    border-color: transparent;
    box-shadow: 0 6px 14px rgba(176, 32, 32, 0.24);
  }

  .wds-date-chip.is-disabled {
    cursor: not-allowed;
    background: #f4f1ec;
    border-color: #ece7de;
    opacity: 0.72;
  }

  .wds-date-week {
    font-size: 13px;
    font-weight: 600;
  }

  .wds-date-day {
    font-size: 12px;
    color: #8a775f;
  }

  .wds-date-chip.is-active .wds-date-day {
    color: rgba(255, 255, 255, 0.86);
  }

  .wds-date-off {
    position: absolute;
    top: 3px;
    right: 4px;
    font-size: 9px;
    color: #b3a18c;
  }

  /* 时段卡 */
  .wds-slot-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .wds-slot-card {
    display: block;
    width: 100%;
    padding: 14px;
    text-align: left;
    cursor: pointer;
    background: #fdfaf4;
    border: 1.5px solid #efe2ce;
    border-radius: 14px;
    transition: all 0.18s;
  }

  .wds-slot-card:hover:not(:disabled) {
    border-color: #e7c58a;
  }

  .wds-slot-card.is-active {
    background: #fffaf0;
    border-color: #b02020;
    box-shadow: 0 0 0 3px rgba(176, 32, 32, 0.1);
  }

  .wds-slot-card.is-soldout,
  .wds-slot-card.is-closed {
    cursor: not-allowed;
    background: #f6f5f3;
    border-color: #e8e5e0;
    filter: grayscale(0.35);
  }

  .wds-slot-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
  }

  .wds-slot-time {
    font-size: 15px;
    font-weight: 700;
    color: #3a2418;
  }

  .wds-slot-head-right {
    display: inline-flex;
    align-items: center;
    gap: 6px;
  }

  .wds-slot-check {
    font-size: 17px;
    color: #b02020;
  }

  .wds-state {
    display: inline-block;
    padding: 1px 8px;
    font-size: 11px;
    font-weight: 600;
    line-height: 1.7;
    border-radius: 5px;
    white-space: nowrap;
  }

  .wds-state.is-green {
    color: #0f6b3c;
    background: #edf8f1;
    border: 1px solid #c4e8d2;
  }

  .wds-state.is-orange {
    color: #b35a00;
    background: #fff7e6;
    border: 1px solid #f7d9a8;
  }

  .wds-state.is-red {
    color: #c02626;
    background: #fff1f0;
    border: 1px solid #ffd6d2;
  }

  .wds-state.is-gray {
    color: #7d7d7d;
    background: #f1f1f1;
    border: 1px solid #e0e0e0;
  }

  .wds-slot-progress {
    height: 6px;
    margin-top: 12px;
    overflow: hidden;
    background: #f0e7da;
    border-radius: 999px;
  }

  .wds-slot-progress i {
    display: block;
    height: 100%;
    background: linear-gradient(90deg, #2f9e6a, #58c28e);
    border-radius: 999px;
    transition: width 0.3s;
  }

  .wds-slot-progress.is-tight i {
    background: linear-gradient(90deg, #e08a1e, #f0a83c);
  }

  .wds-slot-progress.is-soldout i {
    background: #d9534f;
  }

  .wds-slot-progress.is-closed i {
    background: #b5b5b5;
  }

  .wds-slot-stats {
    display: flex;
    flex-wrap: wrap;
    gap: 6px 14px;
    margin-top: 9px;
    font-size: 12px;
    color: #8a775f;
  }

  .wds-slot-stats b {
    font-size: 13px;
    color: #3a2418;
  }

  .wds-slot-remain b {
    color: #b02020;
  }

  .wds-slot-tip {
    margin-top: 8px;
    font-size: 11.5px;
    line-height: 1.5;
  }

  .wds-slot-tip.is-soldout {
    color: #c02626;
  }

  .wds-slot-tip.is-closed {
    color: #7d7d7d;
  }

  .wds-slot-tip.is-tight {
    color: #b35a00;
  }

  /* 当日通用卡 */
  .wds-global-card {
    padding: 15px;
    background: #fdfaf4;
    border: 1.5px solid #e8d9bf;
    border-radius: 14px;
  }

  .wds-global-card.is-unavailable {
    background: #f6f5f3;
    border-color: #e8e5e0;
    filter: grayscale(0.35);
  }

  .wds-global-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
  }

  .wds-global-title {
    font-size: 14.5px;
    font-weight: 700;
    color: #3a2418;
  }

  .wds-global-desc {
    margin-top: 6px;
    font-size: 12px;
    line-height: 1.6;
    color: #8a775f;
  }

  .wds-refresh-hint {
    margin-top: 12px;
    font-size: 11.5px;
    color: #a3927d;
    text-align: right;
  }

  /* 表单 */
  .wds-contact-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
  }

  .wds-field label {
    display: block;
    margin-bottom: 6px;
    font-size: 12.5px;
    font-weight: 600;
    color: #5b4432;
  }

  .wds-field label i {
    font-style: normal;
    color: #c02626;
  }

  .wds-field-error {
    margin-top: 5px;
    font-size: 11.5px;
    line-height: 1.5;
    color: #d93025;
  }

  .wds-visitor-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .wds-visitor-card {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 12px 10px;
    background: #fdfaf4;
    border: 1px solid #efe2ce;
    border-radius: 12px;
  }

  .wds-visitor-index {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 24px;
    height: 24px;
    margin-top: 6px;
    font-size: 12px;
    font-weight: 700;
    color: #8c1c1c;
    background: #ffe7b0;
    border-radius: 50%;
  }

  .wds-visitor-fields {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 8px;
    min-width: 0;
  }

  .wds-visitor-remove {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 32px;
    height: 32px;
    margin-top: 4px;
    color: #c02626;
    cursor: pointer;
    background: transparent;
    border: none;
    border-radius: 8px;
  }

  .wds-visitor-remove:hover:not(:disabled) {
    background: #fff1f0;
  }

  .wds-visitor-remove:disabled {
    color: #ccc;
    cursor: not-allowed;
  }

  .wds-add-visitor {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    width: 100%;
    padding: 10px;
    margin-top: 11px;
    font-size: 13.5px;
    color: #b02020;
    cursor: pointer;
    background: #fffaf0;
    border: 1.5px dashed #ecc9a0;
    border-radius: 12px;
  }

  .wds-add-visitor:hover:not(:disabled) {
    background: #fff7e6;
  }

  .wds-add-visitor:disabled {
    color: #bbb;
    cursor: not-allowed;
    border-color: #ddd;
  }

  .wds-flow-tip {
    display: flex;
    align-items: flex-start;
    gap: 7px;
    padding: 10px 12px;
    margin-top: 14px;
    font-size: 12px;
    line-height: 1.65;
    color: #7b6650;
    background: #fdf8ee;
    border: 1px solid #f2e6d2;
    border-radius: 10px;
  }

  .wds-flow-tip.is-orange {
    color: #a1480c;
    background: #fff7e6;
    border-color: #f7d9a8;
  }

  .wds-flow-tip.is-green {
    color: #0f6b3c;
    background: #edf8f1;
    border-color: #c4e8d2;
  }

  /* 须知 */
  .wds-notice-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .wds-notice-item {
    display: flex;
    align-items: flex-start;
    gap: 9px;
    font-size: 13px;
    line-height: 1.65;
    color: #5b4432;
  }

  .wds-notice-no {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 20px;
    height: 20px;
    margin-top: 1px;
    font-size: 11px;
    font-weight: 700;
    color: #8c1c1c;
    background: #ffe7b0;
    border-radius: 50%;
  }

  .wds-agree-box {
    display: flex;
    align-items: flex-start;
    gap: 9px;
    padding: 12px;
    margin-top: 16px;
    font-size: 13px;
    line-height: 1.6;
    color: #3a2418;
    cursor: pointer;
    background: #fdfaf4;
    border: 1.5px solid #efe2ce;
    border-radius: 12px;
  }

  .wds-agree-box.is-checked {
    background: #fffaf0;
    border-color: #e7c58a;
  }

  .wds-agree-tip {
    margin-top: 7px;
    font-size: 12px;
    color: #c02626;
  }

  .wds-inline-error {
    margin-top: 14px;
  }

  /* 结果 */
  .wds-result-head {
    display: flex;
    align-items: flex-start;
    gap: 12px;
  }

  .wds-result-head h2 {
    margin: 0;
    font-size: 17px;
    color: #3a2418;
  }

  .wds-result-head p {
    margin: 5px 0 0;
    font-size: 12.5px;
    line-height: 1.6;
    color: #8a775f;
  }

  .wds-result-icon,
  .wds-result-icon-fill {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 44px;
    height: 44px;
    font-size: 22px;
    color: #fff;
    background: linear-gradient(135deg, #2f9e6a, #58c28e);
    border-radius: 50%;
  }

  .wds-result-head.is-pending .wds-result-icon {
    background: linear-gradient(135deg, #e08a1e, #f0a83c);
  }

  .wds-result-icon.is-gray {
    background: linear-gradient(135deg, #9ca3af, #c0c5cc);
  }

  .wds-result-head > div:nth-child(2) {
    flex: 1;
    min-width: 0;
  }

  .wds-order-card {
    padding: 16px;
    margin-top: 14px;
    text-align: center;
    background: #fffaf0;
    border: 1px solid #f2dfb8;
    border-radius: 14px;
  }

  .wds-order-no {
    font-size: 12.5px;
    color: #8a775f;
    font-family: Consolas, Menlo, monospace;
  }

  .wds-order-amount {
    margin-top: 8px;
    font-size: 32px;
    font-weight: 800;
    line-height: 1;
    color: #c02626;
  }

  .wds-order-amount small {
    font-size: 16px;
  }

  .wds-order-amount-label {
    margin-top: 5px;
    font-size: 12px;
    color: #9a8872;
  }

  .wds-ticket-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
    margin-top: 14px;
  }

  .wds-ticket-card {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 10px;
    padding: 12px;
    background: #fdfaf4;
    border: 1px solid #efe2ce;
    border-radius: 12px;
  }

  .wds-ticket-no {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 26px;
    height: 26px;
    font-size: 12px;
    font-weight: 700;
    color: #8c1c1c;
    background: #ffe7b0;
    border-radius: 50%;
  }

  .wds-ticket-info {
    flex: 1;
    min-width: 140px;
  }

  .wds-ticket-type {
    font-size: 14px;
    font-weight: 700;
    color: #2a1d16;
  }

  .wds-ticket-meta,
  .wds-ticket-slot {
    margin-top: 3px;
    font-size: 12px;
    color: #8a775f;
  }

  .wds-ticket-code {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 3px;
    flex: none;
    margin-left: auto;
  }

  .wds-ticket-code-label {
    font-size: 10.5px;
    color: #a3927d;
  }

  .wds-ticket-code-value {
    font-size: 13px;
    font-weight: 700;
    letter-spacing: 0.5px;
    color: #2a1d16;
    font-family: Consolas, Menlo, monospace;
    word-break: break-all;
  }

  .wds-result-actions {
    display: flex;
    justify-content: center;
    gap: 10px;
    margin-top: 18px;
  }

  /* 底部吸底结算栏 */
  .wds-checkout-bar {
    position: sticky;
    bottom: 0;
    z-index: 15;
    padding: 10px 12px calc(10px + env(safe-area-inset-bottom, 0px));
    background: rgba(255, 253, 248, 0.96);
    border-top: 1px solid #ecdcc4;
    box-shadow: 0 -6px 20px rgba(120, 84, 40, 0.1);
    backdrop-filter: blur(8px);
  }

  .wds-checkout-inner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    max-width: 640px;
    padding: 0 2px;
    margin: 0 auto;
  }

  .wds-checkout-info {
    flex: 1;
    min-width: 0;
  }

  .wds-checkout-pkg {
    overflow: hidden;
    font-size: 13.5px;
    font-weight: 700;
    color: #2a1d16;
    white-space: nowrap;
    text-overflow: ellipsis;
  }

  .wds-checkout-cat {
    margin-left: 5px;
    font-size: 10.5px;
    font-weight: 400;
    color: #9a6414;
  }

  .wds-checkout-meta {
    margin-top: 3px;
    overflow: hidden;
    font-size: 11.5px;
    color: #8a775f;
    white-space: nowrap;
    text-overflow: ellipsis;
  }

  .wds-dot {
    margin: 0 3px;
    color: #c9b79f;
  }

  .wds-checkout-total {
    margin-top: 3px;
    font-size: 12px;
    color: #7b6650;
  }

  .wds-checkout-total b {
    font-size: 18px;
    font-weight: 800;
    color: #c02626;
  }

  .wds-checkout-total small {
    font-size: 12px;
  }

  .wds-checkout-action {
    display: flex;
    flex: none;
    flex-direction: column;
    align-items: flex-end;
    gap: 4px;
  }

  .wds-checkout-btns {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .wds-checkout-tip {
    max-width: 260px;
    font-size: 11px;
    line-height: 1.4;
    color: #b35a00;
    text-align: right;
  }

  .wds-prev-btn {
    padding: 0 12px;
  }

  .wds-checkout-cta {
    min-width: 140px;
  }

  .wds-primary-btn:not(.ant-btn-disabled),
  .wds-checkout-cta:not(.ant-btn-disabled) {
    color: #fff;
    background: linear-gradient(135deg, #d13a2e, #b02020);
    border-color: transparent;
    box-shadow: 0 6px 14px rgba(176, 32, 32, 0.24);
  }

  /* 确认弹层 */
  .wds-confirm-body {
    max-height: 62vh;
    overflow-y: auto;
    padding-right: 2px;
  }

  .wds-confirm-pkg {
    padding: 12px;
    background: #fffaf0;
    border: 1px solid #f2dfb8;
    border-radius: 12px;
  }

  .wds-confirm-pkg-name {
    font-size: 15px;
    font-weight: 700;
    color: #2a1d16;
  }

  .wds-confirm-pkg-desc {
    margin-top: 4px;
    font-size: 12px;
    line-height: 1.6;
    color: #7b6650;
  }

  .wds-confirm-rows {
    margin-top: 12px;
    padding: 4px 12px;
    background: #fdfaf4;
    border: 1px solid #efe2ce;
    border-radius: 12px;
  }

  .wds-confirm-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 8px 0;
    font-size: 12.5px;
    color: #8a775f;
    border-bottom: 1px dashed #f0e7da;
  }

  .wds-confirm-row:last-child {
    border-bottom: none;
  }

  .wds-confirm-row strong {
    font-weight: 600;
    color: #3a2418;
    text-align: right;
  }

  .wds-confirm-row.is-total {
    padding: 10px 0;
  }

  .wds-confirm-total {
    font-size: 20px;
    font-weight: 800 !important;
    color: #c02626 !important;
  }

  .wds-confirm-total small {
    font-size: 13px;
  }

  .wds-confirm-visitors {
    margin-top: 12px;
    padding: 12px;
    background: #fdfaf4;
    border: 1px solid #efe2ce;
    border-radius: 12px;
  }

  .wds-confirm-visitors-title {
    margin-bottom: 8px;
    font-size: 12.5px;
    font-weight: 700;
    color: #4a2c1e;
  }

  .wds-confirm-visitor {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 4px 0;
    font-size: 12.5px;
    color: #3a2418;
  }

  .wds-confirm-visitor-no {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 20px;
    height: 20px;
    font-size: 11px;
    font-weight: 700;
    color: #8c1c1c;
    background: #ffe7b0;
    border-radius: 50%;
  }

  .wds-confirm-visitor-name {
    font-weight: 600;
  }

  .wds-confirm-visitor-id {
    margin-left: auto;
    font-size: 12px;
    color: #8a775f;
    font-family: Consolas, Menlo, monospace;
  }

  .wds-confirm-error {
    margin-top: 12px;
  }

  .wds-confirm-foot {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 16px;
    padding-top: 14px;
    border-top: 1px solid #f0e7da;
  }

  .wds-confirm-submit {
    flex: 1;
    max-width: 300px;
  }


  /* ================= v4：云雾山背景之下的磨砂玻璃与费用说明 ================= */
  .wds-booking {
    position: relative;
    isolation: isolate;
    background: #e9f1ec;
  }

  .wds-booking > .wds-flow {
    position: relative;
    z-index: 1;
  }

  .wds-booking .wds-flow {
    padding-bottom: 16px;
  }

  .wds-booking .wds-panel,
  .wds-booking .wds-flow-steps {
    background: rgba(255, 252, 245, 0.8);
    border-color: rgba(255, 255, 255, 0.7);
    box-shadow: 0 12px 32px rgba(43, 74, 70, 0.14);
    -webkit-backdrop-filter: blur(10px);
    backdrop-filter: blur(10px);
  }

  .wds-booking .wds-flow-back {
    background: rgba(255, 252, 245, 0.86);
    border-color: rgba(236, 220, 196, 0.9);
    -webkit-backdrop-filter: blur(8px);
    backdrop-filter: blur(8px);
  }

  .wds-booking .wds-flow-back:hover {
    background: rgba(255, 249, 238, 0.96);
  }

  .wds-booking .wds-checkout-bar {
    z-index: 18;
    background: rgba(255, 252, 245, 0.9);
    border-top-color: rgba(236, 220, 196, 0.95);
    -webkit-backdrop-filter: blur(12px);
    backdrop-filter: blur(12px);
  }

  .wds-booking .wds-flow-tip {
    background: rgba(255, 247, 230, 0.82);
    -webkit-backdrop-filter: blur(6px);
    backdrop-filter: blur(6px);
  }

  .wds-pkg-links {
    display: flex;
    flex: none;
    align-items: center;
    gap: 6px;
  }

  .wds-pkg-fee-preview {
    padding: 9px 11px;
    margin: 10px 0 4px;
    font-size: 12px;
    line-height: 1.7;
    color: #5d4632;
    background: rgba(255, 247, 230, 0.8);
    border: 1px dashed #ecd5a6;
    border-radius: 10px;
  }

  .wds-pkg-fee-preview b {
    color: #8a5a1a;
  }

  .wds-flow-fee {
    font-size: 13px;
    color: #3a2418;
  }

  .wds-flow-fee-title {
    margin-bottom: 8px;
    font-size: 15.5px;
    font-weight: 700;
    color: #2a1d16;
  }

  .wds-flow-fee-desc {
    margin: 0;
    padding: 12px 14px;
    font-size: 13px;
    line-height: 1.8;
    color: #4a3423;
    background: #fdfaf4;
    border: 1px solid #f0e4d1;
    border-radius: 12px;
  }

  .wds-flow-fee-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 8px 14px;
    margin-top: 10px;
    font-size: 12px;
    color: #9a6414;
  }

  @media (max-width: 560px) {
    .wds-flow {
      padding: 12px 8px 0;
    }

    .wds-flow-head h1 {
      font-size: 18px;
    }

    .wds-panel {
      padding: 14px 12px 16px;
    }

    .wds-contact-grid {
      grid-template-columns: 1fr;
    }

    .wds-date-grid {
      grid-template-columns: repeat(4, minmax(0, 1fr));
      gap: 6px;
    }

    .wds-checkout-bar {
      padding: 8px 8px calc(8px + env(safe-area-inset-bottom, 0px));
    }

    .wds-checkout-inner {
      gap: 8px;
    }

    .wds-checkout-pkg {
      font-size: 12.5px;
    }

    .wds-checkout-meta {
      font-size: 10.5px;
    }

    .wds-checkout-total b {
      font-size: 16px;
    }

    .wds-prev-btn {
      display: none;
    }

    .wds-checkout-cta {
      min-width: 0;
      padding: 0 14px;
      font-size: 13px;
    }

    .wds-checkout-tip {
      max-width: 150px;
      font-size: 10px;
    }

    .wds-confirm-foot {
      flex-direction: column-reverse;
    }

    .wds-confirm-submit {
      width: 100%;
      max-width: none;
    }

    .wds-ticket-code {
      align-items: flex-start;
      margin-left: 36px;
    }
  }

  /* ================= 游客预约页底部：进入后台管理 ================= */
  .wds-booking-foot {
    position: relative;
    z-index: 2;
    padding: 14px 16px 18px;
    margin-top: auto;
    background: rgba(255, 252, 245, 0.82);
    border-top: 1px solid rgba(255, 255, 255, 0.72);
    -webkit-backdrop-filter: blur(8px);
    backdrop-filter: blur(8px);
  }

  /* 预约填写模式底部有吸底结算栏，留出安全距离避免遮挡 */
  .wds-booking-foot.is-flow {
    padding-bottom: 118px;
  }

  .wds-booking-foot-inner {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 10px 16px;
    max-width: 1000px;
    margin: 0 auto;
  }

  .wds-booking-foot-text {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #7a6753;
  }

  .wds-booking-admin-btn {
    display: inline-flex;
    flex: none;
    align-items: center;
    gap: 6px;
    padding: 9px 18px;
    font-size: 13px;
    font-weight: 600;
    line-height: 1.2;
    color: #fff;
    white-space: nowrap;
    cursor: pointer;
    background: linear-gradient(135deg, #b3261e, #8a1a14);
    border: 1px solid rgba(255, 231, 176, 0.7);
    border-radius: 10px;
    box-shadow: 0 4px 12px rgba(138, 26, 20, 0.28);
    transition: all 0.2s;
  }

  .wds-booking-admin-btn:hover {
    background: linear-gradient(135deg, #c9302a, #9c1e17);
    transform: translateY(-1px);
    box-shadow: 0 6px 16px rgba(138, 26, 20, 0.34);
  }

  .wds-booking-admin-btn:active {
    transform: translateY(0);
  }

  @media (max-width: 560px) {
    .wds-booking-foot-inner {
      flex-direction: column;
      align-items: stretch;
      text-align: center;
    }

    .wds-booking-foot-text {
      justify-content: center;
    }

    .wds-booking-admin-btn {
      justify-content: center;
      width: 100%;
    }
  }
</style>
