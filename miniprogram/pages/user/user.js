const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    isLoggedIn: false,
    userInfo: null,
    userType: 'BOSS',
    menuItems: [
      { icon: '📋', title: '我的订单', key: 'orders' },
      { icon: '💰', title: '我的余额', key: 'balance' },
      { icon: '📞', title: '联系客服', key: 'service' },
      { icon: '❓', title: '常见问题', key: 'faq' },
      { icon: '⚙️', title: '设置', key: 'settings' }
    ]
  },

  onShow() {
    this.refreshUserInfo();
  },

  async onPullDownRefresh() {
    await this.doFullRefresh();
    wx.stopPullDownRefresh();
  },

  /** 完整刷新：始终从服务端拉取所有数据 */
  async doFullRefresh() {
    const loggedIn = app.isLoggedIn();
    this.setData({ isLoggedIn: loggedIn });
    if (loggedIn) {
      await this.fetchUserInfo();
    }
  },

  refreshUserInfo() {
    const loggedIn = app.isLoggedIn();
    const userInfo = loggedIn ? app.globalData.userInfo : null;
    const userType = app.globalData.userType || 'BOSS';
    this.setData({ isLoggedIn: loggedIn, userInfo, userType });

    if (loggedIn && !userInfo) {
      this.fetchUserInfo();
    }
  },

  async fetchUserInfo() {
    try {
      const userInfo = await api.getUserInfo();
      app.globalData.userInfo = userInfo;
      app.globalData.userType = userInfo.userType || 'BOSS';
      this.setData({ userInfo, userType: app.globalData.userType });
    } catch (err) {
      // 静默处理
    }
  },

  onLogin() {
    wx.navigateTo({ url: '/pages/login/login' });
  },

  // 点击头像区域查看/修改个人信息
  onProfileTap() {
    wx.navigateTo({ url: '/pages/profile/profile' });
  },

  // 点击余额进入充值页
  onBalanceTap() {
    wx.navigateTo({ url: '/pages/recharge/recharge' });
  },

  onMenuTap(e) {
    const key = e.currentTarget.dataset.key;

    if (!app.isLoggedIn() && key !== 'settings') {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }

    switch (key) {
      case 'orders':
        wx.switchTab({ url: '/pages/orders/orders' });
        break;
      case 'balance':
        wx.navigateTo({ url: '/pages/recharge/recharge' });
        break;
      case 'service':
        wx.showModal({
          title: '联系客服',
          content: '客服微信：escort_service\n工作时间：9:00-24:00',
          showCancel: false
        });
        break;
      case 'faq':
        wx.showModal({
          title: '常见问题',
          content: '1. 下单后多久开始服务？\n付款后打手接单即可开始\n\n2. 如何申请退款？\n在订单详情页申请退款',
          showCancel: false
        });
        break;
      case 'settings':
        wx.navigateTo({ url: '/pages/settings/settings' });
        break;
    }
  },

});
