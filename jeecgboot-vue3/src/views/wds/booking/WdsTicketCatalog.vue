<template>
  <div class="wds-catalog">
    <main class="wds-catalog-main">
      <div class="wds-catalog-head">
        <h1>武当山门票预订</h1>
        <p class="wds-catalog-tip">
          <ExclamationCircleFilled class="wds-catalog-tip-icon" />
          <span>门票仅限所选游玩日当天检票入园，逾期无法检票。门票成功检票核销后，3日内有效（含核销当日），请您合理规划游览行程。</span>
        </p>
      </div>

      <!-- 活动横幅 -->
      <section class="wds-promo">
        <div class="wds-promo-content">
          <span class="wds-promo-tag">提前预订更优惠</span>
          <div class="wds-promo-title">成人票A票（全山票）提前 1 天预订 <b>¥235.00</b> 起</div>
          <div class="wds-promo-desc">含大门票 126 元 + 金顶 25 元 + 景区观光巴士 · 实名制分时预约 · 含金顶套餐限量放行</div>
        </div>
        <button type="button" class="wds-promo-btn" @click="selectCategory('成人票(提前订)')">
          查看提前订
          <ArrowRightOutlined />
        </button>
      </section>

      <div class="wds-catalog-layout">
        <!-- 左侧垂直分类导航（移动端横向滚动） -->
        <aside class="wds-cat-panel">
          <div class="wds-cat-title">票种分类</div>
          <div class="wds-cat-list" role="tablist" aria-label="票种分类">
            <button
              v-for="cat in categories"
              :key="cat.name"
              type="button"
              role="tab"
              :aria-selected="activeCategory === cat.name"
              class="wds-cat-item"
              :class="{ 'is-active': activeCategory === cat.name }"
              @click="selectCategory(cat.name)"
            >
              <span class="wds-cat-name">{{ cat.name }}</span>
              <span class="wds-cat-count">{{ cat.count }}</span>
            </button>
          </div>
        </aside>

        <!-- 右侧套餐卡片列表 -->
        <section class="wds-pkg-panel">
          <div class="wds-pkg-head">
            <div>
              <h2>{{ activeCategory || '全部套餐' }}</h2>
              <p>共 {{ filteredTypes.length }} 个套餐 · 点击「立即预订」进入预约填写</p>
            </div>
            <span class="wds-pkg-head-note"><SafetyCertificateOutlined /> 官方直售 · 实名制分时预约</span>
          </div>

          <a-spin :spinning="loading">
            <div v-if="filteredTypes.length" class="wds-pkg-list">
              <article v-for="item in filteredTypes" :key="item.id" class="wds-pkg-card">
                <!-- 缩略图占位：内联 SVG 绘制的武当山门/金顶国风小图 -->
                <div class="wds-pkg-thumb" :class="`tone-${toneOf(item)}`">
                  <svg viewBox="0 0 138 118" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
                    <circle cx="104" cy="26" r="15" fill="rgba(255, 235, 190, 0.88)" />
                    <path
                      d="M0,86 C18,70 30,76 46,60 C60,46 72,60 88,52 C104,44 116,62 138,50 L138,118 L0,118 Z"
                      fill="rgba(255, 255, 255, 0.2)"
                    />
                    <path
                      d="M0,104 C22,92 38,98 58,86 C76,76 92,90 112,82 C124,77 132,82 138,80 L138,118 L0,118 Z"
                      fill="rgba(36, 22, 16, 0.2)"
                    />
                    <g transform="translate(51 44)">
                      <path d="M-17,20 L0,4 L17,20 Z" fill="#ffe6b0" />
                      <rect x="-9" y="20" width="18" height="10" rx="1.5" fill="#f5d795" />
                      <rect x="-4" y="23" width="8" height="7" rx="1" fill="rgba(122, 60, 20, 0.45)" />
                      <path d="M-21,34 L21,34 L15,30 L-15,30 Z" fill="#e7be74" />
                    </g>
                    <path
                      d="M8,38 C16,30 28,31 33,37 C39,31 51,32 55,38 C62,32 74,34 78,39 L8,42 Z"
                      fill="rgba(255, 255, 255, 0.42)"
                    />
                    <path
                      d="M22,26 q4 -5 8 0 q4 -5 8 0 M98,72 q3 -4 6 0 q3 -4 6 0"
                      fill="none"
                      stroke="rgba(255, 255, 255, 0.66)"
                      stroke-width="1.5"
                      stroke-linecap="round"
                    />
                  </svg>
                  <span class="wds-pkg-thumb-cap">{{ item.categoryName || '套餐票' }}</span>
                </div>

                <div class="wds-pkg-body">
                  <div class="wds-pkg-title-row">
                    <h3>{{ item.typeName }}</h3>
                    <div class="wds-pkg-price"><small>¥</small>{{ formatPrice(item.price) }}<span>起</span></div>
                  </div>

                  <p class="wds-pkg-desc">{{ item.ticketDesc || defaultDesc(item) }}</p>

                  <div class="wds-pkg-tags">
                    <span class="wds-tag is-ink">{{ credentialTag(item) }}</span>
                    <span v-if="item.needRealname === '1'" class="wds-tag is-gold">需实名</span>
                    <span v-if="item.includeJinding === '1'" class="wds-tag is-blue">含金顶 · 分时预约</span>
                    <span v-else-if="item.stockMode === 'SLOT'" class="wds-tag is-blue">分时预约</span>
                    <span v-else class="wds-tag is-green">不含金顶 · 当日通用</span>
                    <span v-if="Number(item.advanceDays || 0) > 0" class="wds-tag is-red">提前{{ item.advanceDays }}天预订</span>
                  </div>

                  <div class="wds-pkg-scope">
                    <span class="wds-scope-chip"><CarOutlined /> {{ busChip(item) }}</span>
                    <span class="wds-scope-chip"><EnvironmentOutlined /> {{ scopeChip(item) }}</span>
                  </div>

                  <div class="wds-pkg-foot">
                    <button type="button" class="wds-fee-btn" @click="openFee(item)">
                      <FileTextOutlined /> 费用说明
                    </button>
                    <div class="wds-pkg-foot-right">
                      <span class="wds-pkg-foot-note">{{ slotNote(item) }}</span>
                      <button type="button" class="wds-pkg-book" @click="emit('book', item)">立即预订</button>
                    </div>
                  </div>
                </div>
              </article>
            </div>
            <a-empty v-else-if="!loading" description="该分类暂无可售套餐" />
          </a-spin>
        </section>
      </div>
    </main>

    <!-- 底部：游客须知 + 进入后台管理（前台独立布局，不出现后台侧边栏） -->
    <footer class="wds-catalog-footer">
      <p>入园请携带本人有效身份证原件，按所购日期与时段检票入园；含金顶套餐请按所选时段入园，未核销可在订单管理申请退票。</p>
      <button type="button" class="wds-catalog-admin-btn" @click="handleAdmin">
        <SettingOutlined />
        <span>进入后台管理</span>
      </button>
    </footer>

    <!-- 费用说明弹窗 -->
    <a-modal
      v-model:open="feeOpen"
      title="费用说明"
      :footer="null"
      :width="560"
      centered
      class="wds-fee-modal"
      @cancel="feeOpen = false"
    >
      <div v-if="feeItem" class="wds-fee">
        <div class="wds-fee-head">
          <div class="wds-fee-head-main">
            <span class="wds-fee-cat">{{ feeItem.categoryName || '套餐票' }}</span>
            <h3>{{ feeItem.typeName }}</h3>
          </div>
          <div class="wds-fee-price"><small>¥</small>{{ formatPrice(feeItem.price) }}<span>起</span></div>
        </div>

        <div class="wds-fee-tags">
          <span class="wds-tag is-ink">{{ credentialTag(feeItem) }}</span>
          <span v-if="feeItem.needRealname === '1'" class="wds-tag is-gold">需实名</span>
          <span v-if="feeItem.includeJinding === '1'" class="wds-tag is-blue">含金顶 · 分时预约</span>
          <span v-else-if="feeItem.stockMode === 'SLOT'" class="wds-tag is-blue">分时预约</span>
          <span v-else class="wds-tag is-green">不含金顶 · 当日通用</span>
        </div>

        <div class="wds-fee-block">
          <h4>费用包含</h4>
          <p class="wds-fee-summary">{{ feeItem.ticketDesc }}</p>
          <ul class="wds-fee-points">
            <li v-for="(point, idx) in feePoints" :key="idx">{{ point }}</li>
          </ul>
        </div>

        <div class="wds-fee-block">
          <h4>游览范围与使用说明</h4>
          <div class="wds-fee-meta">
            <div>
              <span>观光巴士</span>
              <strong>{{ busChip(feeItem) }}</strong>
            </div>
            <div>
              <span>景点范围</span>
              <strong>{{ scopeChip(feeItem) }}</strong>
            </div>
            <div>
              <span>预约方式</span>
              <strong>{{ slotNote(feeItem) }}</strong>
            </div>
            <div>
              <span>检票凭证</span>
              <strong>{{ credentialTag(feeItem) }}</strong>
            </div>
          </div>
        </div>

        <div class="wds-fee-note">
          <InfoCircleOutlined /> 门票仅限所选游玩日当天检票入园，逾期无法检票；成功检票核销后 3 日内有效（含核销当日）。
        </div>
      </div>
      <div class="wds-fee-foot">
        <a-button type="primary" class="wds-fee-close" @click="feeOpen = false">我知道了</a-button>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { computed, ref, watch } from 'vue';
  import { useRouter } from 'vue-router';
  import {
    ArrowRightOutlined,
    CarOutlined,
    EnvironmentOutlined,
    ExclamationCircleFilled,
    FileTextOutlined,
    InfoCircleOutlined,
    SafetyCertificateOutlined,
    SettingOutlined,
  } from '@ant-design/icons-vue';
  import { goAdmin } from '../shared/frontNav';
  import type { TicketType } from '../ticketType/api';

  defineOptions({ name: 'WdsTicketCatalog' });

  const router = useRouter();

  /** 底部「进入后台管理」：已登录进后台票务首页，未登录进登录页 */
  function handleAdmin() {
    goAdmin(router);
  }

  const props = withDefaults(
    defineProps<{
      types: TicketType[];
      loading?: boolean;
      initialCategory?: string;
    }>(),
    { loading: false, initialCategory: '' }
  );

  const emit = defineEmits<{
    (e: 'book', item: TicketType): void;
  }>();

  const CATEGORY_ORDER = [
    '成人票(提前订)',
    '成人票(含金顶)',
    '成人票(不含金顶)',
    '老人学生(含金顶)',
    '老人学生(不含金顶)',
    '优待人群(含金顶)',
    '优待人群(不含金顶)',
    '西北优惠',
    '索道票',
    '二次进山',
  ];

  const activeCategory = ref('');
  const feeOpen = ref(false);
  const feeItem = ref<TicketType | null>(null);

  function categoryOrder(name?: string): number {
    const idx = CATEGORY_ORDER.indexOf(name || '');
    return idx >= 0 ? idx : CATEGORY_ORDER.length;
  }

  const sortedTypes = computed(() =>
    [...(props.types || [])].sort(
      (a, b) =>
        categoryOrder(a.categoryName) - categoryOrder(b.categoryName) ||
        Number(a.price || 0) - Number(b.price || 0)
    )
  );

  const categories = computed(() => {
    const map = new Map<string, number>();
    sortedTypes.value.forEach((item) => {
      const name = item.categoryName || '其他';
      map.set(name, (map.get(name) || 0) + 1);
    });
    return Array.from(map.entries())
      .map(([name, count]) => ({ name, count }))
      .sort((a, b) => categoryOrder(a.name) - categoryOrder(b.name));
  });

  const filteredTypes = computed(() => {
    if (!activeCategory.value) return sortedTypes.value;
    return sortedTypes.value.filter((item) => (item.categoryName || '其他') === activeCategory.value);
  });

  function syncActiveCategory() {
    const cats = categories.value;
    if (!cats.length) {
      activeCategory.value = '';
      return;
    }
    if (activeCategory.value && cats.some((c) => c.name === activeCategory.value)) return;
    if (props.initialCategory && cats.some((c) => c.name === props.initialCategory)) {
      activeCategory.value = props.initialCategory;
      return;
    }
    activeCategory.value = cats[0].name;
  }

  watch(() => props.types, syncActiveCategory, { immediate: true, deep: false });
  watch(
    () => props.initialCategory,
    (cat) => {
      if (cat && categories.value.some((c) => c.name === cat)) {
        activeCategory.value = cat;
      }
    }
  );

  function selectCategory(name: string) {
    if (categories.value.some((c) => c.name === name)) {
      activeCategory.value = name;
    }
  }

  function formatPrice(value: any): string {
    const n = Number(value ?? 0);
    return Number.isFinite(n) ? n.toFixed(2) : '0.00';
  }

  function defaultDesc(item: TicketType): string {
    if (item.includeJinding === '1') return '含金顶分时预约套餐，需选择入园时段';
    if (item.stockMode === 'SLOT') return '按所选时段入园/乘坐';
    return '当日通用，无需选择入园时段';
  }

  /** 证件标签 */
  function credentialTag(item: TicketType): string {
    const code = (item.typeCode || '').toUpperCase();
    const name = item.typeName || '';
    if (code.includes('INBOUND') || name.includes('入境') || name.includes('港澳台')) {
      return '二维码或护照等';
    }
    if ((item.categoryName || '').startsWith('成人票')) return '身份证原件或二维码';
    return '身份证原件';
  }

  /** 景区观光巴士 / 索道说明 */
  function busChip(item: TicketType): string {
    const code = (item.typeCode || '').toUpperCase();
    if (code.includes('CABLE')) return '不含景区大门票';
    if (code.includes('REENTRY')) return '含景区观光巴士';
    return '含景区观光巴士 · 不限次';
  }

  /** 景点范围摘要 */
  function scopeChip(item: TicketType): string {
    const code = (item.typeCode || '').toUpperCase();
    const name = item.typeName || '';
    const cat = item.categoryName || '';
    if (code.includes('CABLE')) return '金顶索道专用';
    if (name.includes('全山票')) return '可游金顶 · 紫霄等全山景点';
    if (name.includes('不含紫霄')) return '含金顶 · 不含紫霄';
    if (name.includes('含紫霄')) return '含紫霄 · 不含金顶';
    if (code.includes('INBOUND')) return '可游金顶 · 紫霄等全山景点';
    if (code === 'WD_D_TODAY') return '不含金顶 · 不含紫霄';
    if (cat.includes('二次进山')) return '二次进山 · 3日内有效';
    if (cat.includes('不含金顶')) return '不含金顶 · 当日通用';
    if (cat.includes('含金顶')) return '含金顶 · 分时预约';
    return '武当山景区';
  }

  function slotNote(item: TicketType): string {
    if (item.includeJinding === '1') return '入园时段：08:00-12:00 / 12:00-17:00';
    if (item.stockMode === 'SLOT') return '按所选时段乘坐索道';
    return '当日开放时间内通用，无需选时段';
  }

  function toneOf(item: TicketType): number {
    const cat = item.categoryName || '';
    const code = (item.typeCode || '').toUpperCase();
    if (code.includes('CABLE')) return 5;
    if (cat.includes('提前订') || cat.includes('含金顶')) return 0;
    if (cat.includes('不含金顶')) return 1;
    if (cat.includes('老人学生')) return 2;
    if (cat.includes('优待')) return 3;
    if (cat.includes('西北')) return 4;
    if (cat.includes('二次进山')) return 6;
    return 1;
  }

  function openFee(item: TicketType) {
    feeItem.value = item;
    feeOpen.value = true;
  }

  const feePoints = computed(() => {
    const text = feeItem.value?.feeDesc || feeItem.value?.ticketDesc || '';
    const points = text
      .split(/[；;。]/)
      .map((part) => part.trim())
      .filter((part) => part.length > 0);
    return points.length ? points : [text];
  });
</script>

<style scoped>
  .wds-catalog {
    --wds-ink: #2a1d16;
    --wds-red: #b02020;
    --wds-gold: #c8942c;
    position: relative;
    z-index: 1;
    display: flex;
    flex: 1;
    flex-direction: column;
    min-height: calc(100vh - 62px);
    color: var(--wds-ink);
  }

  .wds-catalog-main {
    flex: 1;
    box-sizing: border-box;
    width: 100%;
    max-width: 1180px;
    padding: 22px 20px 110px;
    margin: 0 auto;
  }

  .wds-catalog-head h1 {
    margin: 0;
    font-size: 26px;
    font-weight: 800;
    letter-spacing: 1px;
    color: #5a1414;
    text-shadow: 0 1px 0 rgba(255, 255, 255, 0.6);
  }

  .wds-catalog-tip {
    display: flex;
    align-items: flex-start;
    gap: 7px;
    width: fit-content;
    max-width: 100%;
    margin: 9px 0 0;
    padding: 8px 13px;
    font-size: 13px;
    line-height: 1.65;
    color: #c02626;
    background: rgba(255, 241, 240, 0.9);
    border: 1px solid #ffd6d2;
    border-radius: 10px;
    box-sizing: border-box;
    -webkit-backdrop-filter: blur(6px);
    backdrop-filter: blur(6px);
  }

  .wds-catalog-tip-icon {
    flex: none;
    margin-top: 3px;
  }

  .wds-promo {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 18px;
    padding: 20px 26px;
    margin-top: 16px;
    color: #fff6e2;
    background:
      radial-gradient(circle at 88% 12%, rgba(255, 221, 150, 0.26), transparent 40%),
      linear-gradient(110deg, #7c1f1a, #b4401c);
    border: 1px solid rgba(255, 224, 170, 0.35);
    border-radius: 16px;
    box-shadow: 0 10px 26px rgba(104, 26, 16, 0.2);
  }

  .wds-promo-tag {
    display: inline-block;
    padding: 2px 10px;
    font-size: 12px;
    color: #7a1616;
    background: linear-gradient(135deg, #ffe7b0, #e4b04a);
    border-radius: 999px;
  }

  .wds-promo-title {
    margin-top: 8px;
    font-size: 19px;
    font-weight: 700;
  }

  .wds-promo-title b {
    font-size: 24px;
    color: #ffe7b0;
  }

  .wds-promo-desc {
    margin-top: 5px;
    font-size: 12.5px;
    color: rgba(255, 240, 215, 0.84);
  }

  .wds-promo-btn {
    display: inline-flex;
    align-items: center;
    flex: none;
    gap: 6px;
    padding: 9px 20px;
    font-size: 13px;
    font-weight: 600;
    color: #7a1616;
    cursor: pointer;
    background: #ffe7b0;
    border: none;
    border-radius: 999px;
    transition: transform 0.2s;
  }

  .wds-promo-btn:hover {
    transform: translateY(-1px);
  }

  .wds-catalog-layout {
    display: grid;
    grid-template-columns: 232px minmax(0, 1fr);
    gap: 18px;
    align-items: start;
    margin-top: 20px;
  }

  .wds-cat-panel {
    position: sticky;
    top: 78px;
    padding: 14px 10px;
    background: rgba(255, 253, 248, 0.82);
    border: 1px solid rgba(255, 255, 255, 0.7);
    border-radius: 16px;
    box-shadow: 0 10px 28px rgba(43, 74, 70, 0.12);
    -webkit-backdrop-filter: blur(10px);
    backdrop-filter: blur(10px);
  }

  .wds-cat-title {
    padding: 4px 10px 10px;
    font-size: 12px;
    color: #8a775f;
    letter-spacing: 1px;
  }

  .wds-cat-list {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  .wds-cat-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    width: 100%;
    padding: 10px 12px;
    font-size: 13.5px;
    color: #4a3a2c;
    text-align: left;
    cursor: pointer;
    background: transparent;
    border: none;
    border-radius: 10px;
    transition: all 0.18s;
  }

  .wds-cat-item:hover {
    background: rgba(255, 247, 230, 0.9);
  }

  .wds-cat-item.is-active {
    font-weight: 700;
    color: #fff;
    background: linear-gradient(135deg, #9b2020, #c0392b);
    box-shadow: 0 6px 14px rgba(155, 32, 32, 0.24);
  }

  .wds-cat-count {
    flex: none;
    min-width: 22px;
    padding: 1px 7px;
    font-size: 11px;
    text-align: center;
    color: #8a775f;
    background: rgba(245, 238, 226, 0.9);
    border-radius: 999px;
  }

  .wds-cat-item.is-active .wds-cat-count {
    color: #7a1616;
    background: #ffe7b0;
  }

  .wds-pkg-head {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 12px;
  }

  .wds-pkg-head h2 {
    margin: 0;
    font-size: 18px;
    font-weight: 700;
    color: #4a2c1e;
  }

  .wds-pkg-head p {
    margin: 4px 0 0;
    font-size: 12px;
    color: #7b6650;
  }

  .wds-pkg-head-note {
    display: inline-flex;
    align-items: center;
    flex: none;
    gap: 5px;
    padding: 4px 10px;
    font-size: 11.5px;
    color: #8a5a1a;
    background: rgba(255, 247, 230, 0.86);
    border: 1px solid rgba(242, 223, 184, 0.9);
    border-radius: 999px;
  }

  .wds-pkg-list {
    display: flex;
    flex-direction: column;
    gap: 14px;
  }

  .wds-pkg-card {
    display: flex;
    gap: 16px;
    padding: 16px;
    background: rgba(255, 253, 248, 0.84);
    border: 1px solid rgba(255, 255, 255, 0.72);
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(43, 74, 70, 0.1);
    -webkit-backdrop-filter: blur(10px);
    backdrop-filter: blur(10px);
    transition: border-color 0.2s, box-shadow 0.2s, transform 0.2s;
  }

  .wds-pkg-card:hover {
    border-color: rgba(231, 197, 138, 0.95);
    box-shadow: 0 12px 30px rgba(43, 74, 70, 0.16);
    transform: translateY(-1px);
  }

  .wds-pkg-thumb {
    position: relative;
    display: flex;
    flex: none;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 138px;
    height: 118px;
    overflow: hidden;
    color: #fff;
    border-radius: 12px;
    box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.28);
  }

  .wds-pkg-thumb svg {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
  }

  .wds-pkg-thumb.tone-0 {
    background: linear-gradient(150deg, #8c1c1c, #d0682f);
  }

  .wds-pkg-thumb.tone-1 {
    background: linear-gradient(150deg, #2c6a72, #4f9a94);
  }

  .wds-pkg-thumb.tone-2 {
    background: linear-gradient(150deg, #9b5a12, #d9a441);
  }

  .wds-pkg-thumb.tone-3 {
    background: linear-gradient(150deg, #3a4a8c, #6a7fc0);
  }

  .wds-pkg-thumb.tone-4 {
    background: linear-gradient(150deg, #7a6a1c, #b89c3a);
  }

  .wds-pkg-thumb.tone-5 {
    background: linear-gradient(150deg, #1f4f6b, #3d7fa3);
  }

  .wds-pkg-thumb.tone-6 {
    background: linear-gradient(150deg, #4b5a2a, #7b9142);
  }

  .wds-pkg-thumb-cap {
    position: absolute;
    bottom: 7px;
    left: 7px;
    max-width: calc(100% - 14px);
    overflow: hidden;
    padding: 2px 8px;
    font-size: 10.5px;
    line-height: 1.5;
    color: #fff;
    text-overflow: ellipsis;
    white-space: nowrap;
    background: rgba(30, 16, 10, 0.34);
    border: 1px solid rgba(255, 255, 255, 0.2);
    border-radius: 999px;
    -webkit-backdrop-filter: blur(4px);
    backdrop-filter: blur(4px);
  }

  .wds-pkg-body {
    flex: 1;
    min-width: 0;
  }

  .wds-pkg-title-row {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
  }

  .wds-pkg-title-row h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 700;
    line-height: 1.4;
    color: #2a1d16;
  }

  .wds-pkg-price {
    flex: none;
    font-size: 22px;
    font-weight: 800;
    line-height: 1.1;
    color: #c02626;
    white-space: nowrap;
  }

  .wds-pkg-price small {
    margin-right: 1px;
    font-size: 13px;
    font-weight: 600;
  }

  .wds-pkg-price span {
    margin-left: 2px;
    font-size: 11px;
    font-weight: 400;
    color: #a8845e;
  }

  .wds-pkg-desc {
    margin: 6px 0 8px;
    font-size: 12.5px;
    line-height: 1.65;
    color: #6f5a44;
  }

  .wds-pkg-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
  }

  .wds-tag {
    padding: 1px 8px;
    font-size: 11.5px;
    line-height: 1.65;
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

  .wds-tag.is-ink {
    color: #5d4632;
    background: #f7f1e6;
    border: 1px solid #ead9bd;
  }

  .wds-pkg-scope {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    margin-top: 8px;
  }

  .wds-scope-chip {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 2px 9px;
    font-size: 11.5px;
    color: #3f6b5a;
    background: rgba(236, 246, 240, 0.9);
    border: 1px solid rgba(196, 224, 208, 0.9);
    border-radius: 999px;
  }

  .wds-pkg-foot {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-top: 12px;
  }

  .wds-fee-btn {
    display: inline-flex;
    align-items: center;
    flex: none;
    gap: 5px;
    padding: 6px 12px;
    font-size: 12.5px;
    color: #8a5a1a;
    cursor: pointer;
    background: rgba(255, 247, 230, 0.85);
    border: 1px solid #ecd5a6;
    border-radius: 999px;
    transition: all 0.18s;
  }

  .wds-fee-btn:hover {
    color: #b02020;
    background: #fff1df;
    border-color: #e2b770;
  }

  .wds-pkg-foot-right {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    flex: 1;
    min-width: 0;
    gap: 12px;
  }

  .wds-pkg-foot-note {
    overflow: hidden;
    font-size: 11.5px;
    color: #96836c;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .wds-pkg-book {
    flex: none;
    padding: 8px 24px;
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    cursor: pointer;
    background: linear-gradient(135deg, #d13a2e, #b02020);
    border: none;
    border-radius: 999px;
    box-shadow: 0 6px 14px rgba(176, 32, 32, 0.24);
    transition: transform 0.18s, box-shadow 0.18s;
  }

  .wds-pkg-book:hover {
    transform: translateY(-1px);
    box-shadow: 0 8px 18px rgba(176, 32, 32, 0.32);
  }

  .wds-catalog-footer {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: center;
    gap: 10px 18px;
    padding: 16px 20px 22px;
    background: rgba(241, 232, 216, 0.78);
    border-top: 1px solid rgba(255, 255, 255, 0.5);
    -webkit-backdrop-filter: blur(8px);
    backdrop-filter: blur(8px);
  }

  .wds-catalog-footer p {
    max-width: 760px;
    margin: 0;
    font-size: 12px;
    line-height: 1.7;
    color: #7f6c55;
  }

  /* 底部“进入后台管理”按钮：与顶部入口同色系，明显但不抢“立即预订”主按钮 */
  .wds-catalog-admin-btn {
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
    box-shadow: 0 4px 12px rgba(138, 26, 20, 0.26);
    transition: all 0.2s;
  }

  .wds-catalog-admin-btn:hover {
    background: linear-gradient(135deg, #c9302a, #9c1e17);
    transform: translateY(-1px);
    box-shadow: 0 6px 16px rgba(138, 26, 20, 0.32);
  }

  .wds-catalog-admin-btn:active {
    transform: translateY(0);
  }

  /* ---------- 费用说明弹窗 ---------- */
  .wds-fee {
    font-size: 13px;
    color: #3a2418;
  }

  .wds-fee-head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
  }

  .wds-fee-cat {
    display: inline-block;
    padding: 1px 8px;
    margin-bottom: 6px;
    font-size: 11.5px;
    color: #fff;
    background: linear-gradient(135deg, #9b2020, #c0392b);
    border-radius: 5px;
  }

  .wds-fee-head h3 {
    margin: 0;
    font-size: 16.5px;
    font-weight: 700;
    line-height: 1.4;
    color: #2a1d16;
  }

  .wds-fee-price {
    flex: none;
    font-size: 23px;
    font-weight: 800;
    line-height: 1.1;
    color: #c02626;
    white-space: nowrap;
  }

  .wds-fee-price small {
    font-size: 13px;
  }

  .wds-fee-price span {
    margin-left: 2px;
    font-size: 11px;
    font-weight: 400;
    color: #a8845e;
  }

  .wds-fee-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    margin-top: 10px;
  }

  .wds-fee-block {
    margin-top: 14px;
    padding: 12px 14px;
    background: #fdfaf4;
    border: 1px solid #f0e4d1;
    border-radius: 12px;
  }

  .wds-fee-block h4 {
    margin: 0 0 8px;
    font-size: 13px;
    font-weight: 700;
    color: #4a2c1e;
  }

  .wds-fee-summary {
    margin: 0 0 8px;
    font-size: 12.5px;
    line-height: 1.7;
    color: #6f5a44;
  }

  .wds-fee-points {
    padding-left: 18px;
    margin: 0;
    font-size: 13px;
    line-height: 1.75;
    color: #3a2418;
  }

  .wds-fee-points li + li {
    margin-top: 4px;
  }

  .wds-fee-meta {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px 14px;
  }

  .wds-fee-meta > div {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .wds-fee-meta span {
    font-size: 11.5px;
    color: #9a8872;
  }

  .wds-fee-meta strong {
    font-size: 12.5px;
    font-weight: 600;
    line-height: 1.5;
    color: #3a2418;
  }

  .wds-fee-note {
    display: flex;
    align-items: flex-start;
    gap: 6px;
    margin-top: 12px;
    font-size: 12px;
    line-height: 1.6;
    color: #b35a00;
  }

  .wds-fee-note :deep(.anticon) {
    margin-top: 2px;
  }

  .wds-fee-foot {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
    padding-top: 12px;
    border-top: 1px solid #f0e7da;
  }

  .wds-fee-close {
    min-width: 112px;
    color: #fff;
    background: linear-gradient(135deg, #d13a2e, #b02020);
    border-color: transparent;
  }

  .wds-fee-close:hover {
    color: #fff !important;
    background: linear-gradient(135deg, #c93428, #9f1c1c) !important;
  }

  @media (max-width: 860px) {
    .wds-catalog-main {
      padding: 16px 12px 100px;
    }

    .wds-catalog-head h1 {
      font-size: 22px;
    }

    .wds-catalog-tip {
      font-size: 12px;
      padding: 7px 10px;
    }

    .wds-promo {
      flex-direction: column;
      align-items: flex-start;
      padding: 16px 18px;
    }

    .wds-promo-title {
      font-size: 16px;
    }

    .wds-promo-title b {
      font-size: 20px;
    }

    .wds-catalog-layout {
      display: block;
    }

    .wds-cat-panel {
      position: static;
      padding: 8px 6px;
      margin-bottom: 14px;
    }

    .wds-cat-title {
      display: none;
    }

    .wds-cat-list {
      flex-direction: row;
      gap: 6px;
      padding-bottom: 4px;
      overflow-x: auto;
      -webkit-overflow-scrolling: touch;
    }

    .wds-cat-item {
      flex: none;
      width: auto;
      gap: 6px;
      padding: 8px 12px;
      white-space: nowrap;
    }

    .wds-pkg-head {
      flex-direction: column;
      align-items: flex-start;
      gap: 6px;
    }

    .wds-pkg-card {
      flex-direction: column;
      gap: 12px;
      padding: 14px;
    }

    .wds-pkg-thumb {
      width: 100%;
      height: 68px;
    }

    .wds-pkg-title-row h3 {
      font-size: 15px;
    }

    .wds-pkg-price {
      font-size: 20px;
    }

    .wds-pkg-foot {
      flex-wrap: wrap;
      gap: 10px;
    }

    .wds-pkg-foot-note {
      display: none;
    }

    .wds-pkg-foot-right {
      flex: 1 1 100%;
      justify-content: space-between;
    }

    .wds-pkg-book {
      flex: 1;
      padding: 9px 0;
      font-size: 15px;
    }

    .wds-fee-meta {
      grid-template-columns: 1fr;
    }
  }
</style>
