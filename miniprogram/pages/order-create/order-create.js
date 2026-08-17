const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    serviceId: null,
    service: null,
    regions: ['安卓微信区', '苹果微信区', '安卓QQ区', '苹果QQ区'],
    regionIndex: 0,
    form: {
      quantity: 1,
      gameRegion: '',
      gameId: '',
      contactInfo: '',
      remark: ''
    },
    totalAmount: 0
  },

  onLoad(options) {
    // 检查是否登录和角色
    if (!app.isLoggedIn()) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      setTimeout(() => wx.navigateBack(), 1500);
      return;
    }
    const userType = app.globalData.userType || 'BOSS';
    if (userType !== 'BOSS') {
      wx.showModal({
        title: '提示',
        content: '打手不能下单，请切换为老板身份后再下单',
        showCancel: false,
        success: () => wx.navigateBack()
      });
      return;
    }
    if (options.id) {
      this.setData({ serviceId: options.id });
      this.loadService();
    }
  },

  async loadService() {
    try {
      const service = await api.getServiceDetail(this.data.serviceId);
      this.setData({
        service,
        totalAmount: service.price,
        'form.gameRegion': this.data.regions[0]
      });
    } catch (err) {
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 数量操作
  onQuantityMinus() {
    if (this.data.form.quantity <= 1) return;
    const qty = this.data.form.quantity - 1;
    this.setData({
      'form.quantity': qty,
      totalAmount: (this.data.service.price * qty).toFixed(2)
    });
  },

  onQuantityPlus() {
    const qty = this.data.form.quantity + 1;
    this.setData({
      'form.quantity': qty,
      totalAmount: (this.data.service.price * qty).toFixed(2)
    });
  },

  // 选择大区
  onRegionChange(e) {
    const index = e.detail.value;
    this.setData({
      regionIndex: index,
      'form.gameRegion': this.data.regions[index]
    });
  },

  // 表单输入
  onGameIdInput(e) {
    this.setData({ 'form.gameId': e.detail.value });
  },

  onContactInput(e) {
    this.setData({ 'form.contactInfo': e.detail.value });
  },

  onRemarkInput(e) {
    this.setData({ 'form.remark': e.detail.value });
  },

  // 提交订单
  async onSubmit() {
    const { form, serviceId } = this.data;

    if (!form.gameId.trim()) {
      wx.showToast({ title: '请输入游戏ID', icon: 'none' });
      return;
    }
    if (!form.contactInfo.trim()) {
      wx.showToast({ title: '请输入联系方式', icon: 'none' });
      return;
    }

    try {
      wx.showLoading({ title: '提交中...' });
      const order = await api.createOrder({
        serviceId: Number(serviceId),
        quantity: form.quantity,
        gameRegion: form.gameRegion,
        gameId: form.gameId,
        contactInfo: form.contactInfo,
        remark: form.remark
      });
      wx.hideLoading();
      wx.showToast({ title: '下单成功', icon: 'success' });

      setTimeout(() => {
        wx.redirectTo({
          url: `/pages/order-detail/order-detail?id=${order.id}`
        });
      }, 1000);
    } catch (err) {
      wx.hideLoading();
      wx.showToast({ title: err.message, icon: 'none' });
    }
  }
});
