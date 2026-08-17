const api = require('../../utils/api');
const app = getApp();

Page({
  data: {
    userNo: '',
    nickname: '',
    avatar: '',
    phone: '',
    userType: 'BOSS',
    balance: '0.00',
    editing: false,
    editNickname: '',
    editAvatar: '',
    editPhone: '',
    saving: false,
    uploading: false   // 头像上传中
  },

  onShow() {
    this.loadUserInfo();
  },

  loadUserInfo() {
    const userInfo = app.globalData.userInfo;
    if (!userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      setTimeout(() => wx.navigateBack(), 1500);
      return;
    }
    const userType = app.globalData.userType || userInfo.userType || 'BOSS';
    const roleName = userType === 'BOSS' ? '老板' : userType === 'PLAYER' ? '打手' : '管理员';
    this.setData({
      userNo: userInfo.userNo || '',
      nickname: userInfo.nickname || '',
      avatar: userInfo.avatar || '',
      phone: userInfo.phone || '',
      userType,
      roleName,
      balance: (userInfo.balance || 0).toString()
    });
  },

  onEdit() {
    this.setData({
      editing: true,
      editNickname: this.data.nickname,
      editAvatar: this.data.avatar,
      editPhone: this.data.phone
    });
  },

  onCancel() {
    this.setData({ editing: false, saving: false });
  },

  onNicknameInput(e) {
    this.setData({ editNickname: e.detail.value });
  },

  onPhoneInput(e) {
    this.setData({ editPhone: e.detail.value });
  },

  // 从手机相册选择头像
  onChooseAvatar() {
    const that = this;
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success(res) {
        const tempFilePath = res.tempFiles[0].tempFilePath;
        // 先本地预览
        that.setData({ editAvatar: tempFilePath, uploading: true });
        // 上传到服务器
        api.uploadAvatar(tempFilePath).then(result => {
          that.setData({ editAvatar: result.url, uploading: false });
          wx.showToast({ title: '头像上传成功', icon: 'success' });
        }).catch(err => {
          that.setData({ uploading: false });
          wx.showToast({ title: err.message || '上传失败', icon: 'none' });
        });
      }
    });
  },

  // 保留手动输入URL的备用方式
  onAvatarInput(e) {
    this.setData({ editAvatar: e.detail.value });
  },

  async onSave() {
    const { editNickname, editAvatar, editPhone } = this.data;
    if (!editNickname.trim()) {
      wx.showToast({ title: '昵称不能为空', icon: 'none' });
      return;
    }

    this.setData({ saving: true });
    try {
      wx.showLoading({ title: '保存中...' });
      await api.updateUserInfo({
        nickname: editNickname.trim(),
        avatar: editAvatar.trim(),
        phone: editPhone.trim()
      });
      wx.hideLoading();

      // 更新本地缓存
      if (app.globalData.userInfo) {
        app.globalData.userInfo.nickname = editNickname.trim();
        app.globalData.userInfo.avatar = editAvatar.trim();
        app.globalData.userInfo.phone = editPhone.trim();
      }

      this.setData({
        nickname: editNickname.trim(),
        avatar: editAvatar.trim(),
        phone: editPhone.trim(),
        editing: false,
        saving: false
      });
      wx.showToast({ title: '保存成功', icon: 'success' });
    } catch (err) {
      wx.hideLoading();
      this.setData({ saving: false });
      wx.showToast({ title: err.message || '保存失败', icon: 'none' });
    }
  }
});
