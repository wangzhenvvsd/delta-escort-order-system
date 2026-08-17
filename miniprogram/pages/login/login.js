const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    canLogin: false,
    nickname: '',
    avatar: '',
    logging: false
  },

  onLoad() {
    // 检查是否已登录
    if (app.isLoggedIn()) {
      wx.switchTab({ url: '/pages/index/index' });
      return;
    }
  },

  // 微信一键登录
  onGetUserInfo(e) {
    console.log("onGetUserInfo",e)
    if (e.detail.userInfo) {
      const { nickName, avatarUrl } = e.detail.userInfo;
      this.setData({
        nickname: nickName,
        avatar: avatarUrl,
        canLogin: true
      });
      this.doLogin();
    }
  },

  // 执行登录
  async doLogin() {
    if (this.data.logging) return;

    this.setData({ logging: true });

    try {
      // 获取微信登录code
      const loginRes = await new Promise((resolve, reject) => {
        wx.login({
          success: resolve,
          fail: reject
        });
      });

      // 调用后端登录接口
      const result = await api.login(
        loginRes.code,
        this.data.nickname,
        this.data.avatar
      );

      // 保存登录状态
      app.saveLogin(result.token, result);

      wx.showToast({ title: '登录成功', icon: 'success' });

      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' });
      }, 1000);
    } catch (err) {
      console.error('登录失败:', err);
      this.setData({ logging: false });
      wx.showModal({
        title: '提示',
        content: '登录失败，请重试',
        showCancel: false
      });
    }
  },

  // 获取手机号
  onGetPhoneNumber(e) {
    if (e.detail.errMsg === 'getPhoneNumber:ok') {
      wx.showToast({ title: '已获取手机号', icon: 'success' });
    }
  },

  // 跳过登录
  onSkip() {
    wx.switchTab({ url: '/pages/index/index' });
  },

  // 跳转账号密码登录
  onGoAccountLogin() {
    wx.navigateTo({ url: '/pages/login/account' });
  },

  // 跳转注册
  onGoRegister() {
    wx.navigateTo({ url: '/pages/login/account?mode=register' });
  }
});
