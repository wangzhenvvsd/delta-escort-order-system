App({
  globalData: {
    token: null,
    userInfo: null,
    userType: 'BOSS',
    apiBaseUrl: 'http://localhost:8080/api'
  },

  onLaunch() {
    // 生成持久化设备ID，用于开发环境识别用户（不随退出登录而丢失）
    this.initDeviceId();
    // 检查登录状态
    const token = wx.getStorageSync('token');
    if (token) {
      this.globalData.token = token;
      this.checkLogin();
    }
  },

  // 初始化设备ID：第一次生成后持久化存储，确保同一设备始终标识同一用户
  initDeviceId() {
    let deviceId = wx.getStorageSync('_device_id');
    if (!deviceId) {
      // 生成一个简单的唯一ID：时间戳 + 随机数
      deviceId = 'd' + Date.now().toString(36) + Math.random().toString(36).substring(2, 8);
      wx.setStorageSync('_device_id', deviceId);
    }
    this.globalData.deviceId = deviceId;
  },

  // 获取设备ID
  getDeviceId() {
    return this.globalData.deviceId;
  },

  // 检查登录是否有效
  checkLogin() {
    if (!this.globalData.token) return;
    wx.request({
      url: `${this.globalData.apiBaseUrl}/user/info`,
      header: {
        'Authorization': this.globalData.token
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.globalData.userInfo = res.data.data;
          this.globalData.userType = res.data.data.userType || 'BOSS';
        } else {
          this.clearLogin();
        }
      },
      fail: () => {}
    });
  },

  // 保存登录状态
  saveLogin(token, userInfo) {
    this.globalData.token = token;
    this.globalData.userInfo = userInfo;
    this.globalData.userType = userInfo.userType || 'BOSS';
    wx.setStorageSync('token', token);
    wx.setStorageSync('userInfo', userInfo);
  },

  // 清除登录状态
  clearLogin() {
    this.globalData.token = null;
    this.globalData.userInfo = null;
    this.globalData.userType = 'BOSS';
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
  },

  // 是否已登录
  isLoggedIn() {
    return !!this.globalData.token;
  }
});
