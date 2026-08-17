const app = getApp();

// 封装请求
function request(url, method = 'GET', data = {}) {
  return new Promise((resolve, reject) => {
    const token = app.globalData.token;
    const headers = {
      'Content-Type': 'application/json'
    };
    if (token) {
      headers['Authorization'] = token;
    }

    wx.request({
      url: `${app.globalData.apiBaseUrl}${url}`,
      method: method,
      data: data,
      header: headers,
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data.data);
          } else if (res.data.code === 401) {
            // token过期，跳转登录
            app.clearLogin();
            wx.navigateTo({ url: '/pages/login/login' });
            reject(new Error(res.data.message));
          } else {
            reject(new Error(res.data.message));
          }
        } else {
          reject(new Error(`请求失败: ${res.statusCode}`));
        }
      },
      fail: (err) => {
        reject(new Error('网络错误，请检查网络连接'));
      }
    });
  });
}

// 用户相关
export function login(code, nickname, avatar) {
  const deviceId = app.getDeviceId ? app.getDeviceId() : '';
  return request('/user/login', 'POST', { code, nickname, avatar, deviceId });
}

// 账号密码注册
export function register(username, password) {
  return request('/user/register', 'POST', { username, password });
}

// 账号密码登录
export function passwordLogin(username, password) {
  return request('/user/login/password', 'POST', { username, password });
}

export function getUserInfo() {
  return request('/user/info');
}

export function updateUserInfo(data) {
  return request('/user/info', 'PUT', data);
}

// 上传头像
export function uploadAvatar(filePath) {
  return new Promise((resolve, reject) => {
    const token = app.globalData.token;
    wx.uploadFile({
      url: `${app.globalData.apiBaseUrl}/upload/avatar`,
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': token
      },
      success: (res) => {
        try {
          const data = JSON.parse(res.data);
          if (data.code === 200) {
            resolve(data.data);
          } else {
            reject(new Error(data.message || '上传失败'));
          }
        } catch (e) {
          reject(new Error('上传响应解析失败'));
        }
      },
      fail: (err) => {
        reject(new Error('网络错误，上传失败'));
      }
    });
  });
}

// 服务相关
export function getServiceList(category, keyword) {
  let url = '/service/list?';
  if (category) url += `category=${category}&`;
  if (keyword) url += `keyword=${keyword}&`;
  return request(url);
}

export function getServiceDetail(id) {
  return request(`/service/${id}`);
}

// 订单相关
export function createOrder(data) {
  return request('/order/create', 'POST', data);
}

export function payOrder(orderId) {
  return request(`/order/pay/${orderId}`, 'POST');
}

export function getOrderList(status) {
  let url = '/order/list';
  if (status) url += `?status=${status}`;
  return request(url);
}

// 打手接单相关
export function getAvailableOrders() {
  return request('/order/available');
}

export function acceptOrder(orderId) {
  return request(`/order/${orderId}/accept`, 'POST');
}

export function completeOrder(orderId) {
  return request(`/order/${orderId}/complete`, 'POST');
}

export function getPlayerOrders(status) {
  let url = '/order/player-orders';
  if (status) url += `?status=${status}`;
  return request(url);
}

export function getOrderDetail(orderId) {
  return request(`/order/${orderId}`);
}

export function cancelOrder(orderId) {
  return request(`/order/${orderId}/cancel`, 'POST');
}

// 角色切换
export function switchUserType(userType) {
  return request(`/user/type?userType=${userType}`, 'PUT');
}

// 充值相关
export function recharge(amount) {
  return request('/user/recharge', 'POST', { amount });
}

export function getRechargeRecords() {
  return request('/user/recharges');
}
