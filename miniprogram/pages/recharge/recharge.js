const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    balance: '0.00',
    amountOptions: [10, 30, 50, 100, 200, 500],
    selectedAmount: 50,
    customAmount: '',
    payAmount: '50.00',
    submitting: false,
    records: []
  },

  onShow() {
    this.loadBalance();
    this.loadRecords();
  },

  loadBalance() {
    const userInfo = app.globalData.userInfo;
    if (userInfo && userInfo.balance !== undefined) {
      this.setData({ balance: userInfo.balance.toString() });
    }
    // 从服务端拉取最新余额
    api.getUserInfo().then(user => {
      if (user && user.balance !== undefined) {
        this.setData({ balance: user.balance.toString() });
        if (app.globalData.userInfo) {
          app.globalData.userInfo.balance = user.balance;
        }
      }
    }).catch(() => {});
  },

  loadRecords() {
    api.getRechargeRecords().then(list => {
      const records = (list || []).map(item => ({
        ...item,
        amountText: Number(item.amount).toFixed(2),
        timeText: this.formatTime(item.createdAt)
      }));
      this.setData({ records });
    }).catch(() => {});
  },

  formatTime(timeStr) {
    if (!timeStr) return '';
    // 服务端返回 LocalDateTime: 2026-08-17T12:30:00
    const t = String(timeStr).replace('T', ' ');
    return t.substring(0, 16);
  },

  onSelectAmount(e) {
    const amount = e.currentTarget.dataset.amount;
    this.setData({
      selectedAmount: amount,
      customAmount: '',
      payAmount: Number(amount).toFixed(2)
    });
  },

  onCustomInput(e) {
    const value = e.detail.value;
    // 只允许数字和小数点
    const cleaned = value.replace(/[^\d.]/g, '');
    this.setData({
      customAmount: cleaned,
      selectedAmount: 0,
      payAmount: cleaned ? Number(cleaned).toFixed(2) : '0.00'
    });
  },

  async onRecharge() {
    const { payAmount, submitting } = this.data;
    const amount = parseFloat(payAmount);
    if (isNaN(amount) || amount <= 0) {
      wx.showToast({ title: '请输入充值金额', icon: 'none' });
      return;
    }
    if (amount > 50000) {
      wx.showToast({ title: '单次充值不能超过50000元', icon: 'none' });
      return;
    }
    if (submitting) return;

    // 支付确认
    const that = this;
    wx.showModal({
      title: '确认充值',
      content: `充值金额：¥${amount.toFixed(2)}`,
      confirmText: '确认支付',
      cancelText: '取消',
      success(res) {
        if (res.confirm) {
          that.doRecharge(amount);
        }
      }
    });
  },

  async doRecharge(amount) {
    this.setData({ submitting: true });
    try {
      wx.showLoading({ title: '创建订单...' });
      const result = await api.recharge(amount);
      wx.hideLoading();

      if (result.mode === 'wxpay') {
        // 真实微信支付
        this.requestWxPay(result.payParams, result.rechargeNo);
      } else {
        // 模拟支付直接到账
        if (app.globalData.userInfo) {
          app.globalData.userInfo.balance = result.balance;
        }
        this.setData({ balance: result.balance.toString(), submitting: false });
        wx.showToast({ title: '充值成功', icon: 'success' });
        this.loadBalance();
        this.loadRecords();
      }
    } catch (err) {
      wx.hideLoading();
      this.setData({ submitting: false });
      wx.showToast({ title: err.message || '充值失败', icon: 'none' });
    }
  },

  requestWxPay(payParams, rechargeNo) {
    wx.requestPayment({
      timeStamp: payParams.timeStamp,
      nonceStr: payParams.nonceStr,
      package: payParams.package,
      signType: payParams.signType,
      paySign: payParams.paySign,
      success: () => {
        this.setData({ submitting: false });
        wx.showToast({ title: '支付成功', icon: 'success' });
        // 支付回调可能稍有延迟，延时后刷新余额和记录
        setTimeout(() => {
          this.loadBalance();
          this.loadRecords();
        }, 1500);
      },
      fail: (err) => {
        this.setData({ submitting: false });
        if (err.errMsg && err.errMsg.includes('cancel')) {
          wx.showToast({ title: '已取消支付', icon: 'none' });
        } else {
          wx.showToast({ title: '支付失败', icon: 'none' });
        }
      }
    });
  }
});
