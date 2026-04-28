import request from "@/utils/request";
import { tokenName } from "@/config";

export function login(data) {
  return request({
    url: "/login",
    method: "post",
    data,
  });
}

export function getUserInfo(accessToken) {
  return request({
    url: "/userInfo",
    method: "post",
    data: {
      [tokenName]: accessToken,
    },
  });
}

export function logout() {
  return request({
    url: "/logout",
    method: "post",
  });
}

export function getAdminList(data) {
  return request({
    url: "/admin/list",
    method: "post",
    data,
  });
}

export function addAdmin(data) {
  return request({
    url: "/admin/add",
    method: "post",
    data,
  });
}

export function updateAdmin(data) {
  return request({
    url: "/admin/update",
    method: "post",
    data,
  });
}

export function deleteAdmin(id) {
  return request({
    url: "/admin/delete",
    method: "post",
    data: { id },
  });
}

export function updateAdminStatus(id, status) {
  return request({
    url: "/admin/updateStatus",
    method: "post",
    data: { id, status },
  });
}

export function getUserList(data) {
  return request({
    url: "/user/list",
    method: "post",
    data,
  });
}

export function addUser(data) {
  return request({
    url: "/user/add",
    method: "post",
    data,
  });
}

export function updateUser(data) {
  return request({
    url: "/user/update",
    method: "post",
    data,
  });
}

export function deleteUser(id) {
  return request({
    url: "/user/delete",
    method: "post",
    data: { id },
  });
}

export function updateUserStatus(id, status) {
  return request({
    url: "/user/updateStatus",
    method: "post",
    data: { id, status },
  });
}
