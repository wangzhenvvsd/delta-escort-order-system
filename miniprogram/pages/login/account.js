const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    isRegister: false,  // false=登录模式, true=注册模式
    username: '',
    password: '',
    confirmPassword: '',
    submitting: false
  },

  onLoad(options) {
    // 检查是否已登录
    if (app.isLoggedIn()) {
      wx.switchTab({ url: '/pages/index/index' });
      return;
    }
    // 支持通过参数指定进入注册模式
    if (options.mode === 'register') {
      this.setData({ isRegister: true });
    }
  },

  onUsernameInput(e) {
    this.setData({ username: e.detail.value });
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value });
  },

  onConfirmInput(e) {
    this.setData({ confirmPassword: e.detail.value });
  },

  onToggleMode() {
    this.setData({
      isRegister: !this.data.isRegister,
      username: '',
      password: '',
      confirmPassword: ''
    });
  },

  onBack() {
    wx.navigateBack();
  },

  // 表单校验
  validate() {
    const { isRegister, username, password, confirmPassword } = this.data;

    if (!username.trim()) {
      wx.showToast({ title: '请输入用户名', icon: 'none' });
      return false;
    }
    if (isRegister && !/^[a-zA-Z0-9]{4,20}$/.test(username.trim())) {
      wx.showToast({ title: '用户名需4-20位字母或数字', icon: 'none' });
      return false;
    }
    if (!password) {
      wx.showToast({ title: '请输入密码', icon: 'none' });
      return false;
    }
    if (isRegister && password.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' });
      return false;
    }
    if (isRegister && password !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' });
      return false;
    }
    return true;
  },

  // 提交
  async onSubmit() {
    if (!this.validate()) return;

    this.setData({ submitting: true });

    try {
      const { isRegister, username, password } = this.data;

      let result;
      if (isRegister) {
        // 注册：用户名即昵称
        result = await api.register(username.trim(), password);
      } else {
        // 账号密码登录
        result = await api.passwordLogin(username.trim(), password);
      }

      // 保存登录状态
      app.saveLogin(result.token, result);

      wx.showToast({
        title: isRegister ? ('注册成功，ID: ' + result.userNo) : '登录成功',
        icon: 'success',
        duration: 2000
      });

      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' });
      }, 1500);
    } catch (err) {
      console.error(isRegister ? '注册失败:' : '登录失败:', err);
      wx.showModal({
        title: '提示',
        content: err.message || (this.data.isRegister ? '注册失败，请重试' : '登录失败，请重试'),
        showCancel: false
      });
    } finally {
      this.setData({ submitting: false });
    }
  }
});
