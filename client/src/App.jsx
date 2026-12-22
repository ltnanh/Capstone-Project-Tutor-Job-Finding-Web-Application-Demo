import React, { useEffect, useState } from 'react';
import { apiFetch, setAuth, clearAuth, getStoredUser, labelRole } from './api';
import { HomePage, LoginPage, RegisterPage, ProfilePage, ComplaintsPage, BrowsePostsPage } from './pages/PublicAndUserPages';
import { ManageRequestsPage } from './pages/StudentParentPages';
import { TutorProfilePage, JobSearchPage, TutorPostsPage, TutorWalletPage } from './pages/TutorPages';
import { AdminVerifyPage, AdminModerationPage, AdminComplaintsPage } from './pages/AdminPages';

export default function App() {
  const [user, setUser] = useState(() => getStoredUser());
  const [page, setPage] = useState('home');
  const [pageParams, setPageParams] = useState({});
  const [logoutModal, setLogoutModal] = useState(false);
  const [notifOpen, setNotifOpen] = useState(false);
  const [notifs, setNotifs] = useState({ items: [], unreadCount: 0 });

  function navigate(nextPage, params = {}) {
    setPage(nextPage);
    setPageParams(params);
    setNotifOpen(false);
  }

  const loadNotifs = () => {
    if (!user) return;
    apiFetch('/api/notifications').then(setNotifs).catch(() => {});
  };

  useEffect(() => {
    loadNotifs();
  }, [user, page]);

  function handleLogin(token, loggedInUser) {
    setAuth(token, loggedInUser);
    setUser(loggedInUser);
    if (loggedInUser.role === 'Administrator') navigate('admin-verify');
    else if (loggedInUser.role === 'Tutor') navigate('tutor-jobs');
    else navigate('sp-requests');
  }

  function confirmLogout() {
    clearAuth();
    setUser(null);
    setLogoutModal(false);
    setNotifs({ items: [], unreadCount: 0 });
    navigate('home');
  }

  async function markAllRead() {
    await apiFetch('/api/notifications/read-all', { method: 'PUT' });
    loadNotifs();
  }

  return (
    <div>
      <header className="navbar">
        <div className="navbar-inner">
          <div className="brand" onClick={() => navigate('home')}>Tutor Job Finding</div>

          <nav className="nav-links">
            <button className={`nav-btn ${page === 'home' ? 'active' : ''}`} onClick={() => navigate('home')}>Trang chủ</button>
            <button className={`nav-btn ${page === 'browse-posts' ? 'active' : ''}`} onClick={() => navigate('browse-posts')}>Bài đăng gia sư</button>

            {(user?.role === 'Student' || user?.role === 'Parent') && (
              <>
                <button className={`nav-btn ${page === 'sp-requests' ? 'active' : ''}`} onClick={() => navigate('sp-requests')}>Quản lý yêu cầu</button>
                <button className={`nav-btn ${page === 'complaints' ? 'active' : ''}`} onClick={() => navigate('complaints')}>Khiếu nại</button>
              </>
            )}

            {user?.role === 'Tutor' && (
              <>
                <button className={`nav-btn ${page === 'tutor-jobs' ? 'active' : ''}`} onClick={() => navigate('tutor-jobs')}>Tìm lớp</button>
                <button className={`nav-btn ${page === 'tutor-profile' ? 'active' : ''}`} onClick={() => navigate('tutor-profile')}>Hồ sơ & CV</button>
                <button className={`nav-btn ${page === 'tutor-posts' ? 'active' : ''}`} onClick={() => navigate('tutor-posts')}>Đăng quảng cáo</button>
                <button className={`nav-btn ${page === 'tutor-wallet' ? 'active' : ''}`} onClick={() => navigate('tutor-wallet')}>Ví tiền</button>
                <button className={`nav-btn ${page === 'complaints' ? 'active' : ''}`} onClick={() => navigate('complaints')}>Khiếu nại</button>
              </>
            )}

            {user?.role === 'Administrator' && (
              <>
                <button className={`nav-btn ${page === 'admin-verify' ? 'active' : ''}`} onClick={() => navigate('admin-verify')}>Duyệt hồ sơ</button>
                <button className={`nav-btn ${page === 'admin-moderation' ? 'active' : ''}`} onClick={() => navigate('admin-moderation')}>Duyệt bài đăng</button>
                <button className={`nav-btn ${page === 'admin-complaints' ? 'active' : ''}`} onClick={() => navigate('admin-complaints')}>Quản lý khiếu nại</button>
              </>
            )}
          </nav>

          <div className="row">
            {!user ? (
              <>
                <button className="btn btn-sm" onClick={() => navigate('login')}>Đăng nhập</button>
                <button className="btn btn-sm btn-primary" onClick={() => navigate('register')}>Đăng ký</button>
              </>
            ) : (
              <>
                <div className="notif-wrapper">
                  <button className="btn btn-sm" onClick={() => setNotifOpen(!notifOpen)}>
                    🔔 {notifs.unreadCount > 0 ? `(${notifs.unreadCount})` : ''}
                  </button>
                  {notifOpen && (
                    <div className="notif-dropdown">
                      <div className="between" style={{ marginBottom: 8 }}>
                        <strong>Thông báo</strong>
                        <button className="btn btn-sm" onClick={markAllRead}>Đọc tất cả</button>
                      </div>
                      {notifs.items.length === 0 && <div className="muted">Chưa có thông báo.</div>}
                      {notifs.items.map((n) => (
                        <div key={n.notificationId} className={`notif-item ${!n.isRead ? 'unread' : ''}`}>
                          <div>{n.content}</div>
                          <div className="muted" style={{ fontSize: 11 }}>{n.type}</div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
                <button className="btn btn-sm" onClick={() => navigate('profile')}>
                  {user.fullName} · {labelRole(user.role)}
                </button>
                <button className="btn btn-sm btn-danger" onClick={() => setLogoutModal(true)}>Đăng xuất</button>
              </>
            )}
          </div>
        </div>
      </header>

      <main className="container">
        {page === 'home' && <HomePage user={user} navigate={navigate} />}
        {page === 'login' && <LoginPage onLogin={handleLogin} navigate={navigate} />}
        {page === 'register' && <RegisterPage onLogin={handleLogin} navigate={navigate} />}
        {page === 'browse-posts' && <BrowsePostsPage initialParams={pageParams} user={user} navigate={navigate} />}
        {page === 'profile' && user && <ProfilePage user={user} onUserUpdated={(u) => { setUser(u); localStorage.setItem('tutor_app_user', JSON.stringify(u)); }} />}
        {page === 'complaints' && user && <ComplaintsPage />}
        {page === 'sp-requests' && user && <ManageRequestsPage />}
        {page === 'tutor-profile' && user && <TutorProfilePage />}
        {page === 'tutor-jobs' && user && <JobSearchPage navigate={navigate} />}
        {page === 'tutor-posts' && user && <TutorPostsPage />}
        {page === 'tutor-wallet' && user && <TutorWalletPage />}
        {page === 'admin-verify' && user && <AdminVerifyPage />}
        {page === 'admin-moderation' && user && <AdminModerationPage />}
        {page === 'admin-complaints' && user && <AdminComplaintsPage />}
      </main>

      {/* U3: Log out Confirmation */}
      {logoutModal && (
        <div className="modal-backdrop" onClick={() => setLogoutModal(false)}>
          <div className="modal" style={{ maxWidth: 380 }} onClick={(e) => e.stopPropagation()}>
            <h2 className="section-title">Xác nhận đăng xuất</h2>
            <p>Bạn có chắc chắn muốn kết thúc phiên đăng nhập hiện tại?</p>
            <div className="row">
              <button className="btn btn-danger" onClick={confirmLogout}>Đăng xuất</button>
              <button className="btn" onClick={() => setLogoutModal(false)}>Hủy</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
