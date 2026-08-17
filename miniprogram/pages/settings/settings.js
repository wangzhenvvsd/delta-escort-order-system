const api = require('../../utils/api');
const app = getApp();

const ROLE_NAMES = {
  'BOSS': '老板（可下单）',
  'PLAYER': '打手（可接单）'
};

Page({
  data: {
    userType: 'BOSS',
    roleLabel: '老板（可下单）'
  },

  onShow() {
    const userType = app.globalData.userType || 'BOSS';
    this.setData({
      userType: userType,
      roleLabel: ROLE_NAMES[userType] || '老板（可下单）'
    });
  },

  // 选择身份（三选一）
  onSwitchRole() {
    const roles = ['BOSS', 'PLAYER'];
    const names = roles.map(r => ROLE_NAMES[r]);
    wx.showActionSheet({
      itemList: names,
      success: async (res) => {
        const newType = roles[res.tapIndex];
        if (newType === this.data.userType) return;
        await this.doSwitchRole(newType);
      }
    });
  },

  async doSwitchRole(newType) {
    const roleName = ROLE_NAMES[newType];
    try {
      wx.showLoading({ title: '切换中...' });
      await api.switchUserType(newType);
      wx.hideLoading();
      app.globalData.userType = newType;
      if (app.globalData.userInfo) {
        app.globalData.userInfo.userType = newType;
      }
      this.setData({ userType: newType, roleLabel: roleName });
      wx.showToast({ title: `已切换身份`, icon: 'success', duration: 1500 });
      // 通知其他页面刷新
      setTimeout(() => {
        const pages = getCurrentPages();
        pages.forEach(page => {
          if (page.updateRoleAndLoad) page.updateRoleAndLoad();
          if (page.loadOrders) page.loadOrders();
          if (page.refreshUserInfo) page.refreshUserInfo();
        });
      }, 500);
    } catch (err) {
      wx.hideLoading();
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 退出登录
  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          app.clearLogin();
          wx.showToast({ title: '已退出', icon: 'success' });
          setTimeout(() => wx.navigateBack(), 1000);
        }
      }
    });
  }
});
