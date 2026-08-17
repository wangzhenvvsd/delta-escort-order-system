const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    serviceId: null,
    service: null,
    loading: true
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ serviceId: options.id });
      this.loadDetail();
    }
  },

  async loadDetail() {
    try {
      const service = await api.getServiceDetail(this.data.serviceId);
      this.setData({ service, loading: false });
    } catch (err) {
      this.setData({ loading: false });
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 检查登录后下单
  onOrderNow() {
    if (!app.isLoggedIn()) {
      wx.navigateTo({
        url: '/pages/login/login'
      });
      return;
    }
    wx.navigateTo({
      url: `/pages/order-create/order-create?id=${this.data.serviceId}`
    });
  },

  // 预览图片
  onPreviewImage(e) {
    const url = e.currentTarget.dataset.url;
    wx.previewImage({
      urls: [url],
      current: url
    });
  }
});
