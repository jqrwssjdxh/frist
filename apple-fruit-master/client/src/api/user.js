import request from '@/utils/request'

export function login(data) {
  return request({ url: '/user/login', method: 'post', data })
}

export function register(data) {
  return request({ url: '/user/register', method: 'post', data })
}

export function forgotPassword(data) {
  return request({ url: '/user/forgotPassword', method: 'post', data })
}

export function sendCode(data) {
  return request({ url: '/user/sendCode', method: 'post', data })
}

export function verifyCode(data) {
  return request({ url: '/user/verifyCode', method: 'post', data })
}

export function getUserInfo(accessToken) {
  return request({
    url: '/user/userInfo',
    method: 'post',
    data: { accessToken },
  })
}

export function changePassword(data) {
  return request({ url: '/user/changePassword', method: 'post', data })
}

export function updateProfile(data) {
  return request({ url: '/user/updateProfile', method: 'post', data })
}
