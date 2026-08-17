const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    userType: 'BOSS',
    // 老板状态标签
    bossTabs: [
      { key: '', name: '全部' },
      { key: 'pending', name: '待支付' },
      { key: 'paid', name: '待接单' },
      { key: 'accepted', name: '护航中' },
      { key: 'completed', name: '已完成' }
    ],
    // 打手状态标签
    playerTabs: [
      { key: '', name: '全部' },
      { key: 'accepted', name: '进行中' },
      { key: 'completed', name: '已完成' }
    ],
    activeTab: '',
    orders: [],
    loading: true,
    needLogin: false
  },

  onShow() {
    if (!app.isLoggedIn()) {
      this.setData({ needLogin: true, orders: [], loading: false });
      return;
    }
    this.setData({ needLogin: false });
    const userType = app.globalData.userType || 'BOSS';
    this.setData({ userType, activeTab: '' });
    this.loadOrders();
  },

  onPullDownRefresh() {
    this.loadOrders().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  async loadOrders() {
    if (this.data.needLogin) return;
    this.setData({ loading: true });
    try {
      let orders;
      const userType = this.data.userType;
      if (userType === 'PLAYER') {
        orders = await api.getPlayerOrders(this.data.activeTab);
      } else {
        orders = await api.getOrderList(this.data.activeTab);
      }
      this.setData({ orders, loading: false });
    } catch (err) {
      this.setData({ loading: false });
    }
  },

  onTabTap(e) {
    const tab = e.currentTarget.dataset.tab;
    this.setData({ activeTab: tab });
    this.loadOrders();
  },

  onOrderTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/order-detail/order-detail?id=${id}`
    });
  },

  // 老板：立即支付
  async onPay(e) {
    const id = e.currentTarget.dataset.id;
    try {
      wx.showLoading({ title: '支付中...' });
      await api.payOrder(id);
      wx.hideLoading();
      wx.showToast({ title: '支付成功', icon: 'success' });
      this.loadOrders();
    } catch (err) {
      wx.hideLoading();
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 打手：完成护航
  async onComplete(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '完成确认',
      content: '确认已完成该订单的护航服务？完成后将可以接新单。',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '完成中...' });
            await api.completeOrder(id);
            wx.hideLoading();
            wx.showToast({ title: '订单已完成', icon: 'success' });
            this.loadOrders();
            app.checkLogin();
          } catch (err) {
            wx.hideLoading();
            wx.showToast({ title: err.message, icon: 'none' });
          }
        }
      }
    });
  },

  goLogin() {
    wx.navigateTo({
      url: '/pages/login/login'
    });
  }
});
