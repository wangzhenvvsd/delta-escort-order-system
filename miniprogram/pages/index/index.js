const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    // 当前角色
    userType: 'BOSS',
    // 老板模式 - 服务大厅
    categories: [
      { key: '', name: '全部' },
      { key: 'escort', name: '护航' },
      { key: 'coaching', name: '教学' },
      { key: 'boss', name: '带打BOSS' },
      { key: 'task', name: '任务' }
    ],
    activeCategory: '',
    keyword: '',
    services: [],
    // 打手模式 - 订单池
    orderPool: [],
    loading: true,
    showLoginTip: false
  },

  onLoad() {
    this.updateRoleAndLoad();
  },

  onShow() {
    if (!app.isLoggedIn()) {
      this.setData({ showLoginTip: true, services: [], orderPool: [] });
      return;
    }
    this.setData({ showLoginTip: false });
    this.updateRoleAndLoad();
  },

  updateRoleAndLoad() {
    const userType = app.globalData.userType || 'BOSS';
    this.setData({ userType });
    if (userType === 'BOSS') {
      this.loadServices();
    } else {
      this.loadOrderPool();
    }
  },

  onPullDownRefresh() {
    const userType = this.data.userType;
    if (userType === 'BOSS') {
      this.loadServices().then(() => wx.stopPullDownRefresh());
    } else {
      this.loadOrderPool().then(() => wx.stopPullDownRefresh());
    }
  },

  // ========== 老板模式 ==========

  async loadServices() {
    this.setData({ loading: true });
    try {
      const services = await api.getServiceList(this.data.activeCategory, this.data.keyword);
      this.setData({ services, loading: false });
    } catch (err) {
      this.setData({ loading: false });
    }
  },

  onCategoryTap(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({ activeCategory: category });
    this.loadServices();
  },

  onSearchInput(e) {
    this.setData({ keyword: e.detail.value });
  },

  onSearch() {
    this.loadServices();
  },

  onClearSearch() {
    this.setData({ keyword: '' });
    this.loadServices();
  },

  onServiceTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/service-detail/service-detail?id=${id}` });
  },

  // ========== 打手模式 ==========

  async loadOrderPool() {
    this.setData({ loading: true });
    try {
      const orders = await api.getAvailableOrders();
      this.setData({ orderPool: orders, loading: false });
    } catch (err) {
      this.setData({ loading: false });
    }
  },

  // 打手接单
  async onAcceptOrder(e) {
    const orderId = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认接单',
      content: '接单后需要完成该订单才能接新单，确定接单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '接单中...' });
            await api.acceptOrder(orderId);
            wx.hideLoading();
            wx.showToast({ title: '接单成功', icon: 'success' });
            this.loadOrderPool();
            // 更新用户信息
            app.checkLogin();
          } catch (err) {
            wx.hideLoading();
            wx.showToast({ title: err.message, icon: 'none' });
          }
        }
      }
    });
  },

  // 前往登录
  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' });
  },

  closeLoginTip() {
    this.setData({ showLoginTip: false });
  }
});
