const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    order: null,
    loading: true,
    userType: 'BOSS',
    statusMap: {
      'pending': '待支付',
      'paid': '待接单',
      'accepted': '已接单 · 护航中',
      'completed': '已完成',
      'cancelled': '已取消',
      'refunded': '已退款'
    }
  },

  onLoad(options) {
    if (options.id) {
      this.loadOrder(options.id);
    }
  },

  async loadOrder(id) {
    try {
      const order = await api.getOrderDetail(id);
      const userType = app.globalData.userType || 'BOSS';
      // 是否有可操作按钮：老板待支付 / 打手待接单 / 打手进行中
      const showActions =
        (userType === 'BOSS' && order.status === 'pending') ||
        (userType === 'PLAYER' && order.status === 'paid' && !order.playerId) ||
        (userType === 'PLAYER' && order.status === 'accepted' && order.playerId);
      this.setData({
        order,
        loading: false,
        userType,
        showActions
      });
    } catch (err) {
      this.setData({ loading: false });
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 老板：支付
  async onPay() {
    try {
      wx.showLoading({ title: '支付中...' });
      await api.payOrder(this.data.order.id);
      wx.hideLoading();
      wx.showToast({ title: '支付成功', icon: 'success' });
      this.loadOrder(this.data.order.id);
    } catch (err) {
      wx.hideLoading();
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 老板：取消订单
  async onCancel() {
    wx.showModal({
      title: '提示',
      content: '确定要取消该订单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await api.cancelOrder(this.data.order.id);
            wx.showToast({ title: '已取消', icon: 'success' });
            this.loadOrder(this.data.order.id);
          } catch (err) {
            wx.showToast({ title: err.message, icon: 'none' });
          }
        }
      }
    });
  },

  // 打手：接单
  async onAccept() {
    wx.showModal({
      title: '确认接单',
      content: '接单后需要完成该订单才能接新单，确定接单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '接单中...' });
            await api.acceptOrder(this.data.order.id);
            wx.hideLoading();
            wx.showToast({ title: '接单成功', icon: 'success' });
            this.loadOrder(this.data.order.id);
          } catch (err) {
            wx.hideLoading();
            wx.showToast({ title: err.message, icon: 'none' });
          }
        }
      }
    });
  },

  // 打手：完成订单
  async onComplete() {
    wx.showModal({
      title: '完成确认',
      content: '确认已完成该订单的护航服务？',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '完成中...' });
            await api.completeOrder(this.data.order.id);
            wx.hideLoading();
            wx.showToast({ title: '订单已完成', icon: 'success' });
            this.loadOrder(this.data.order.id);
          } catch (err) {
            wx.hideLoading();
            wx.showToast({ title: err.message, icon: 'none' });
          }
        }
      }
    });
  },

  onCopyOrderNo() {
    wx.setClipboardData({
      data: this.data.order.orderNo,
      success: () => {
        wx.showToast({ title: '已复制', icon: 'success' });
      }
    });
  }
});
