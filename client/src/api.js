export function getToken() {
  return localStorage.getItem('tutor_app_token');
}

export function setAuth(token, user) {
  localStorage.setItem('tutor_app_token', token);
  localStorage.setItem('tutor_app_user', JSON.stringify(user));
}

export function clearAuth() {
  localStorage.removeItem('tutor_app_token');
  localStorage.removeItem('tutor_app_user');
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem('tutor_app_user');
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export async function apiFetch(path, options = {}) {
  const token = getToken();
  const headers = { ...(options.headers || {}) };
  if (!(options.body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  const res = await fetch(path, {
    ...options,
    headers,
    body:
      options.body && !(options.body instanceof FormData) && typeof options.body !== 'string'
        ? JSON.stringify(options.body)
        : options.body,
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || `Lỗi hệ thống (${res.status})`);
  }
  return data;
}

export async function uploadFile(file) {
  const fd = new FormData();
  fd.append('file', file);
  return apiFetch('/api/files/upload', { method: 'POST', body: fd });
}

export function formatVND(amount) {
  if (amount === null || amount === undefined) return '0đ';
  return Number(amount).toLocaleString('vi-VN') + 'đ';
}

export function badgeClass(status) {
  const s = (status || '').toLowerCase();
  return `badge badge-${s}`;
}

export function labelStatus(status) {
  const map = {
    Open: 'Đang mở',
    Matched: 'Đã ghép lớp',
    Closed: 'Đã đóng',
    Pending: 'Chờ duyệt',
    Verified: 'Đã xác minh',
    Published: 'Đã đăng',
    Rejected: 'Từ chối',
    UnderReview: 'Đang xem xét',
    Resolved: 'Đã giải quyết',
    Completed: 'Hoàn tất',
    Succeeded: 'Thành công',
    Failed: 'Thất bại',
    Withdrawn: 'Đã rút',
  };
  return map[status] || status;
}

export function labelRole(role) {
  const map = {
    Student: 'Học sinh',
    Parent: 'Phụ huynh',
    Tutor: 'Gia sư',
    Administrator: 'Quản trị viên',
  };
  return map[role] || role;
}

export function labelTxType(type) {
  const map = {
    Deposit: 'Nạp tiền',
    BrokerageFee: 'Phí môi giới',
    AdFee: 'Phí quảng cáo',
    Refund: 'Hoàn tiền',
  };
  return map[type] || type;
}

export function labelFormat(fmt) {
  const map = {
    Offline: 'Trực tiếp',
    Online: 'Trực tuyến',
    Hybrid: 'Kết hợp',
  };
  return map[fmt] || fmt;
}
