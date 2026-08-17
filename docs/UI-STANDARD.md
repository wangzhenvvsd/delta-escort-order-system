# 🎨 小程序 UI 设计与自适应标准（v1.0）

> 本文档是**三角洲行动护航小程序**所有页面开发的强制标准。
> 新页面 / 新功能必须遵循本规范，后续所有 UI 改动以此为准。

---

## 1. 设计基准

| 项 | 标准值 | 说明 |
|---|---|---|
| 设计稿宽度 | **750rpx** | 微信小程序标准设计稿，所有尺寸用 rpx |
| 内容最大宽度 | **960rpx** | 平板 / 大屏时内容居中，避免拉伸过宽 |
| 页面左右内边距 | **24rpx**（页面级） / **32rpx**（卡片级） | 统一呼吸感 |
| 最小可点击区域 | **88rpx × 88rpx** | 按钮、可点项，避免误触 |

**核心原则：所有布局使用弹性布局（flex / 百分比 / gap），禁止写死固定宽度。**

---

## 2. 设计令牌（CSS 变量）

全局变量定义在 `app.wxss` 的 `page` 选择器中，所有页面直接引用。

### 2.1 颜色

| 变量 | 值 | 用途 |
|---|---|---|
| `--bg` | `#0d0d18` | 页面背景（深空黑） |
| `--surface` | `#161627` | 卡片表面 |
| `--surface-2` | `#1f1f36` | 表面高亮 / hover |
| `--border` | `#282842` | 分隔线 / 描边 |
| `--primary` | `#ff6b35` | 主色（战术橙） |
| `--primary-2` | `#f7931e` | 主色渐变端 |
| `--info` | `#38bdf8` | 信息蓝 |
| `--success` | `#34d399` | 成功绿 |
| `--warning` | `#fbbf24` | 警告黄 |
| `--danger` | `#f87171` | 危险红 |
| `--text-1` | `#f5f5fa` | 主文字 |
| `--text-2` | `#a3a3bd` | 次要文字 |
| `--text-3` | `#6d6d89` | 弱化文字 / 占位 |

### 2.2 字号

| 变量 | 值 | 用途 |
|---|---|---|
| `--fs-xs` | 22rpx | 辅助说明 |
| `--fs-sm` | 26rpx | 次要信息 |
| `--fs-md` | 28rpx | 正文 |
| `--fs-lg` | 32rpx | 标题/强调 |
| `--fs-xl` | 40rpx | 大标题 |
| `--fs-xxl` | 52rpx | 价格大字 / 主视觉 |

### 2.3 间距（8rpx 基准网格）

| 变量 | 值 | 用途 |
|---|---|---|
| `--sp-1` | 8rpx | 图标与文字间隙 |
| `--sp-2` | 16rpx | 元素间小间隙 |
| `--sp-3` | 24rpx | 页面边距 |
| `--sp-4` | 32rpx | 区块间距 |
| `--sp-5` | 48rpx | 大区块间距 |

### 2.4 圆角 / 阴影

| 变量 | 值 | 用途 |
|---|---|---|
| `--radius-sm` | 12rpx | 小元素（输入框、标签内） |
| `--radius-md` | 20rpx | 卡片 |
| `--radius-lg` | 32rpx | 大容器 / hero |
| `--radius-full` | 999rpx | 胶囊按钮 / 头像 |
| `--shadow-card` | `0 8rpx 32rpx rgba(0,0,0,.35)` | 卡片阴影 |
| `--shadow-float` | `0 -8rpx 32rpx rgba(0,0,0,.5)` | 底部浮层投影 |

---

## 3. 布局规范

### 3.1 页面容器

所有页面最外层必须使用 `.page`，内容使用 `.page-content`：

```xml
<view class="page">
  <view class="page-content">
    <!-- 页面内容 -->
  </view>
</view>
```

```css
.page {
  min-height: 100vh;
  background: var(--bg);
}
.page-content {
  width: 100%;
  max-width: 960rpx;      /* 大屏居中，不拉伸 */
  margin: 0 auto;
  padding: 24rpx;
  box-sizing: border-box;
}
```

### 3.2 弹性布局规则

1. **横向排列** → `display: flex; align-items: center;` 需要自适应伸缩的元素加 `flex: 1`
2. **平均分列** → `display: flex;` + 子元素 `flex: 1`（不要写死宽度）
3. **图标 + 文字** → 图标固定 rpx 尺寸，文字 `flex: 1` 自动换行省略
4. **禁用固定宽度** → 列表/卡片宽度永远用百分比或 flex 分配
5. 一行放不下的标签组 → `flex-wrap: wrap` + `gap`

### 3.3 安全区适配（刘海屏 / iPhone 底部横条）

**所有固定在底部的操作栏**必须做安全区适配：

```css
.fixed-bottom-bar {
  position: fixed;
  left: 0; right: 0; bottom: 0;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}
```

同时页面容器底部预留高度：`padding-bottom: 200rpx;`（含安全区余量）。

### 3.4 状态栏 / 导航栏

- 导航栏由 `app.json` 全局配置（`#0d0d18` 深色 + 白色文字）
- 页面顶部若有大图 hero，可用 `"navigationStyle": "custom"`，但**非必须**，默认保留系统导航栏以保证一致性

---

## 4. 组件规范

### 4.1 卡片 `.card`

- 背景 `var(--surface)`，圆角 `var(--radius-md)`，阴影 `var(--shadow-card)`
- 卡片内边距 `24-32rpx`，卡片间距 ≥ `20rpx`
- 卡片不写死宽度（用外层容器控制）

### 4.2 按钮

| 类型 | 样式 | 用途 |
|---|---|---|
| `.btn-primary` | 主色渐变 `--primary → --primary-2` | 主要操作（下单、支付） |
| `.btn-outline` | 透明底 + 主色描边 | 次要操作（取消） |
| `.btn-success` | 绿色渐变 | 完成类操作 |
| `.btn-ghost` | 透明底 + 弱文字 | 最弱操作 |

- 默认高度 ≥ 88rpx，圆角 `--radius-full`（胶囊）或 `--radius-sm`（表单内）
- 宽度：需要撑满时 `width: 100%`；按钮组用 flex 分配

### 4.3 标签 `.tag`

- 圆角 `--radius-full`，半透明背景 + 同色文字
- 场景色：`tag-orange`（护航）、`tag-blue`（教学）、`tag-green`（带打BOSS）、`tag-warn`（任务）

### 4.4 表单

- 输入行：label（`--text-2`）+ 输入框（`--text-1`），行分隔线 `--border`
- 输入框圆角 `--radius-sm`，内边距 16-20rpx，聚焦时边框变主色
- 文本输入右对齐（金额/短值）或左对齐（长文本）视场景而定，保持全 app 一致

### 4.5 状态色（订单）

| 状态 | 颜色 | 说明 |
|---|---|---|
| pending | `--warning` | 待支付 |
| paid | `--info` | 待接单 |
| accepted / processing | `--primary` | 护航中 |
| completed | `--success` | 已完成 |
| cancelled | `--text-3` | 已取消 |

---

## 5. 自适应检查清单（提交前必须逐项通过）

- [ ] 所有尺寸使用 **rpx**，无固定 px / 写死宽度
- [ ] 卡片 / 列表宽度由 flex 或百分比决定，**不溢出屏幕**
- [ ] 最长文字（订单号、备注、服务名）已验证省略号或换行，不挤压布局
- [ ] 底部固定操作栏已做 `safe-area-inset-bottom` 适配
- [ ] 页面内容容器使用 `.page-content`（960rpx 内居中）
- [ ] 颜色 / 字号 / 间距引用 CSS 变量，不硬编码
- [ ] 在 **iPhone SE（320px 宽）** 和 **平板 / 大屏** 两种模拟器上预览过
- [ ] 深色主题下对比度达标（正文与背景对比度 ≥ 4.5:1）

---

## 6. 新增页面步骤（标准流程）

1. 复制模板：`<view class="page"><view class="page-content">…`
2. 顶部声明用到的 CSS 变量，不引入新硬编码色值
3. 引用 `app.wxss` 通用类（`.card`、`.btn-*`、`.tag`、`.form-*`）
4. 页面专属样式写在页面 wxss，粒度 20rpx 间隔
5. 按 §5 检查清单逐项验证
