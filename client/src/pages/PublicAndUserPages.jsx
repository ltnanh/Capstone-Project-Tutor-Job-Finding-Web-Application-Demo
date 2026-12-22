import React, { useEffect, useState } from 'react';
import { apiFetch, uploadFile, formatVND, badgeClass, labelStatus, labelFormat } from '../api';

export function HomePage({ user, navigate }) {
  const [data, setData] = useState({ latestRequests: [], featuredPosts: [] });
  const [keyword, setKeyword] = useState('');

  useEffect(() => {
    apiFetch('/api/public/homepage').then(setData).catch(() => {});
  }, []);

  return (
    <div>
      <div className="card" style={{ background: 'linear-gradient(135deg, #0f172a, #1e3a8a)', color: '#fff', padding: 28 }}>
        <h1 style={{ margin: '0 0 8px', fontSize: 26 }}>Nền tảng Tìm kiếm & Kết nối Gia sư</h1>
        <p style={{ margin: '0 0 18px', opacity: 0.9, maxWidth: 680 }}>
          Kết nối Học sinh, Phụ huynh và Gia sư đã xác minh với quy trình ghép lớp minh bạch, ví điện tử tạm giữ phí môi giới và cơ chế giải quyết khiếu nại công bằng.
        </p>
        <div className="row">
          <input
            className="input"
            style={{ maxWidth: 360 }}
            placeholder="Tìm bài đăng gia sư theo môn học, khu vực..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
          />
          <button className="btn btn-accent" onClick={() => navigate('browse-posts', { keyword })}>
            Tìm gia sư ngay
          </button>
          {!user && (
            <button className="btn" onClick={() => navigate('login')}>
              Đăng nhập ngay
            </button>
          )}
        </div>
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="between" style={{ marginBottom: 12 }}>
            <h2 className="sub-title" style={{ margin: 0 }}>Yêu cầu tìm gia sư đang mở</h2>
            {user?.role === 'Tutor' && (
              <button className="btn btn-sm" onClick={() => navigate('tutor-jobs')}>Xem tất cả lớp →</button>
            )}
          </div>
          {data.latestRequests.length === 0 && <p className="muted">Chưa có yêu cầu đang mở.</p>}
          {data.latestRequests.map((r) => (
            <div key={r.requestId} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
              <div className="between">
                <strong>{r.subject} — {r.grade}</strong>
                <span className={badgeClass(r.status)}>{labelStatus(r.status)}</span>
              </div>
              <div className="muted">{r.academicLevel} · {labelFormat(r.learningFormat)} · {r.location}</div>
              <div className="between" style={{ marginTop: 6 }}>
                <span><strong>{formatVND(r.budget)}</strong> / buổi · {r.schedule}</span>
                {user?.role === 'Tutor' && (
                  <button className="btn btn-sm btn-primary" onClick={() => navigate('tutor-jobs')}>Ứng tuyển</button>
                )}
              </div>
            </div>
          ))}
        </div>

        <div className="card">
          <div className="between" style={{ marginBottom: 12 }}>
            <h2 className="sub-title" style={{ margin: 0 }}>Bài đăng gia sư nổi bật</h2>
            <button className="btn btn-sm" onClick={() => navigate('browse-posts')}>Xem tất cả bài đăng →</button>
          </div>
          {data.featuredPosts.length === 0 && <p className="muted">Chưa có bài đăng công khai.</p>}
          {data.featuredPosts.map((p) => (
            <div key={p.postId} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
              <div className="between">
                <strong>{p.title}</strong>
                {p.isFeatured && <span className="badge badge-featured">Nổi bật</span>}
              </div>
              <div className="muted">
                {p.tutorName} · ★ {Number(p.averageRating || 0).toFixed(1)} ({p.totalReviews} đánh giá)
              </div>
              <div style={{ fontSize: 13.5, marginTop: 4 }}>{p.qualifications}</div>
              <div className="muted" style={{ marginTop: 2 }}>{p.services}</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export function LoginPage({ onLogin, navigate }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [showQuickLogin, setShowQuickLogin] = useState(false);

  async function doLogin(eEmail, ePass) {
    setError('');
    setLoading(true);
    try {
      const res = await apiFetch('/api/auth/login', {
        method: 'POST',
        body: { email: eEmail, password: ePass },
      });
      onLogin(res.token, res.user);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div style={{ maxWidth: 460, margin: '24px auto' }}>
      <div className="card">
        <h2 className="section-title">Đăng nhập</h2>
        <p className="muted">Vui lòng nhập email và mật khẩu để truy cập hệ thống.</p>
        {error && <div className="alert alert-error">{error}</div>}
        <form
          onSubmit={(e) => {
            e.preventDefault();
            doLogin(email, password);
          }}
        >
          <div className="field">
            <label>Email</label>
            <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div className="field">
            <label>Mật khẩu</label>
            <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </div>
          <button className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
            {loading ? 'Đang đăng nhập...' : 'Đăng nhập'}
          </button>
        </form>
        <div className="between" style={{ marginTop: 14 }}>
          <span className="muted">
            Chưa có tài khoản?{' '}
            <button className="btn btn-sm" onClick={() => navigate('register')}>Đăng ký ngay</button>
          </span>
          <button
            type="button"
            className="btn btn-sm"
            style={{ color: 'var(--muted)' }}
            onClick={() => setShowQuickLogin(!showQuickLogin)}
          >
            {showQuickLogin ? 'Ẩn đăng nhập nhanh ▴' : 'Đăng nhập nhanh ▾'}
          </button>
        </div>

        {showQuickLogin && (
          <div style={{ marginTop: 14, paddingTop: 12, borderTop: '1px solid var(--border)' }}>
            <div className="muted" style={{ marginBottom: 8 }}>Chọn tài khoản để đăng nhập nhanh:</div>
            <div className="row">
              <button className="btn btn-sm" onClick={() => doLogin('parent@gmail.com', '123456')}>Phụ huynh (Trần Thị Lan)</button>
              <button className="btn btn-sm" onClick={() => doLogin('student@gmail.com', '123456')}>Học sinh (Lê Minh Hoàng)</button>
              <button className="btn btn-sm" onClick={() => doLogin('tutor@gmail.com', '123456')}>Gia sư đã duyệt (Minh Anh)</button>
              <button className="btn btn-sm" onClick={() => doLogin('tutor2@gmail.com', '123456')}>Gia sư chờ duyệt (Hoàng Nam)</button>
              <button className="btn btn-sm btn-accent" onClick={() => doLogin('admin@gmail.com', '123456')}>Quản trị viên</button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

export function RegisterPage({ onLogin, navigate }) {
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('Parent');
  const [agreed, setAgreed] = useState(true);
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    if (!agreed) return setError('Bạn cần đồng ý với điều khoản và chính sách bảo vệ dữ liệu cá nhân.');
    try {
      const res = await apiFetch('/api/auth/register', {
        method: 'POST',
        body: { fullName, email, password, role },
      });
      onLogin(res.token, res.user);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div style={{ maxWidth: 460, margin: '24px auto' }}>
      <div className="card">
        <h2 className="section-title">Đăng ký tài khoản</h2>
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>Họ và tên</label>
            <input className="input" value={fullName} onChange={(e) => setFullName(e.target.value)} required />
          </div>
          <div className="field">
            <label>Email</label>
            <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div className="field">
            <label>Mật khẩu (tối thiểu 6 ký tự)</label>
            <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={6} />
          </div>
          <div className="field">
            <label>Vai trò</label>
            <div className="row">
              {['Student', 'Parent', 'Tutor'].map((r) => (
                <button
                  key={r}
                  type="button"
                  className={`btn btn-sm ${role === r ? 'btn-primary' : ''}`}
                  onClick={() => setRole(r)}
                >
                  {r === 'Student' ? 'Học sinh' : r === 'Parent' ? 'Phụ huynh' : 'Gia sư'}
                </button>
              ))}
            </div>
          </div>
          <div className="field">
            <label style={{ fontWeight: 400, display: 'flex', gap: 8, alignItems: 'center' }}>
              <input type="checkbox" checked={agreed} onChange={(e) => setAgreed(e.target.checked)} />
              Tôi đồng ý với điều khoản dịch vụ & Nghị định 13/2023/ND-CP về bảo vệ dữ liệu cá nhân.
            </label>
          </div>
          <button className="btn btn-primary" style={{ width: '100%' }}>Đăng ký</button>
        </form>
        <div style={{ textAlign: 'center', marginTop: 12 }} className="muted">
          Đã có tài khoản?{' '}
          <button className="btn btn-sm" onClick={() => navigate('login')}>Đăng nhập</button>
        </div>
      </div>
    </div>
  );
}

export function ProfilePage({ user, onUserUpdated }) {
  const [form, setForm] = useState({ fullName: '', phoneNumber: '', location: '', gradeLevel: '', schoolName: '' });
  const [pw, setPw] = useState({ currentPassword: '', newPassword: '', confirm: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    apiFetch('/api/user/profile').then((d) => {
      setForm({
        fullName: d.fullName || '',
        phoneNumber: d.phoneNumber || '',
        location: d.location || '',
        gradeLevel: d.gradeLevel || '',
        schoolName: d.schoolName || '',
      });
    });
  }, []);

  async function saveProfile(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      const updated = await apiFetch('/api/user/profile', { method: 'PUT', body: form });
      onUserUpdated(updated);
      setMsg('Cập nhật thông tin cá nhân thành công.');
    } catch (ex) { setErr(ex.message); }
  }

  async function savePassword(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    if (pw.newPassword !== pw.confirm) return setErr('Mật khẩu xác nhận không khớp.');
    try {
      await apiFetch('/api/user/password', {
        method: 'PUT',
        body: { currentPassword: pw.currentPassword, newPassword: pw.newPassword },
      });
      setPw({ currentPassword: '', newPassword: '', confirm: '' });
      setMsg('Đổi mật khẩu thành công.');
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div className="grid-2">
      <div className="card">
        <h2 className="section-title">Cập nhật thông tin cá nhân</h2>
        {msg && <div className="alert alert-success">{msg}</div>}
        {err && <div className="alert alert-error">{err}</div>}
        <form onSubmit={saveProfile}>
          <div className="field">
            <label>Họ và tên</label>
            <input className="input" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
          </div>
          <div className="field">
            <label>Email</label>
            <input className="input" value={user.email} disabled />
          </div>
          <div className="field">
            <label>Số điện thoại</label>
            <input className="input" value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} />
          </div>
          <div className="field">
            <label>Khu vực / Địa chỉ</label>
            <input className="input" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
          </div>
          {(user.role === 'Student' || user.role === 'Parent') && (
            <>
              <div className="field">
                <label>Khối lớp (tùy chọn)</label>
                <input className="input" value={form.gradeLevel} onChange={(e) => setForm({ ...form, gradeLevel: e.target.value })} />
              </div>
              <div className="field">
                <label>Trường học (tùy chọn)</label>
                <input className="input" value={form.schoolName} onChange={(e) => setForm({ ...form, schoolName: e.target.value })} />
              </div>
            </>
          )}
          <button className="btn btn-primary">Lưu thông tin</button>
        </form>
      </div>

      <div className="card">
        <h2 className="section-title">Đổi mật khẩu</h2>
        <form onSubmit={savePassword}>
          <div className="field">
            <label>Mật khẩu hiện tại</label>
            <input className="input" type="password" value={pw.currentPassword} onChange={(e) => setPw({ ...pw, currentPassword: e.target.value })} required />
          </div>
          <div className="field">
            <label>Mật khẩu mới</label>
            <input className="input" type="password" value={pw.newPassword} onChange={(e) => setPw({ ...pw, newPassword: e.target.value })} required minLength={6} />
          </div>
          <div className="field">
            <label>Xác nhận mật khẩu mới</label>
            <input className="input" type="password" value={pw.confirm} onChange={(e) => setPw({ ...pw, confirm: e.target.value })} required />
          </div>
          <button className="btn btn-primary">Cập nhật mật khẩu</button>
        </form>
      </div>
    </div>
  );
}

export function ComplaintsPage() {
  const [list, setList] = useState([]);
  const [details, setDetails] = useState('');
  const [relatedRequestId, setRelatedRequestId] = useState('');
  const [evidenceFiles, setEvidenceFiles] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = () => apiFetch('/api/user/complaints').then(setList).catch(() => {});
  useEffect(() => { load(); }, []);

  async function handleFile(e) {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const res = await uploadFile(file);
      setEvidenceFiles(res.filename);
      setMsg('Đã tải lên tệp bằng chứng: ' + res.filename);
    } catch (ex) { setErr(ex.message); }
  }

  async function submit(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      await apiFetch('/api/user/complaints', {
        method: 'POST',
        body: { details, relatedRequestId, evidenceFiles },
      });
      setDetails(''); setRelatedRequestId(''); setEvidenceFiles('');
      setMsg('Đã gửi khiếu nại thành công. Quản trị viên sẽ sớm xem xét.');
      load();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div className="grid-2">
      <div className="card">
        <h2 className="section-title">Theo dõi khiếu nại</h2>
        {list.length === 0 && <p className="muted">Bạn chưa gửi khiếu nại nào.</p>}
        {list.map((c) => (
          <div key={c.complaintId} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
            <div className="between">
              <strong>Mã #{c.complaintId.slice(0, 8)}</strong>
              <span className={badgeClass(c.status)}>{labelStatus(c.status)}</span>
            </div>
            <p style={{ margin: '6px 0', fontSize: 14 }}>{c.details}</p>
            {c.evidenceFiles && (
              <div className="muted">
                Bằng chứng: <a href={`/api/files/${c.evidenceFiles}`} target="_blank" rel="noreferrer" style={{ color: 'var(--accent)', textDecoration: 'underline' }}>{c.evidenceFiles}</a>
              </div>
            )}
            {c.resolutionDecision && (
              <div className="alert alert-info" style={{ marginTop: 8, marginBottom: 0 }}>
                <strong>Phản hồi từ quản trị viên:</strong> {c.resolutionDecision}
              </div>
            )}
          </div>
        ))}
      </div>

      <div className="card">
        <h2 className="section-title">Gửi khiếu nại mới</h2>
        {msg && <div className="alert alert-success">{msg}</div>}
        {err && <div className="alert alert-error">{err}</div>}
        <form onSubmit={submit}>
          <div className="field">
            <label>Mã yêu cầu liên quan (nếu có)</label>
            <input className="input" placeholder="Dán requestId nếu tranh chấp liên quan lớp học" value={relatedRequestId} onChange={(e) => setRelatedRequestId(e.target.value)} />
          </div>
          <div className="field">
            <label>Mô tả chi tiết tranh chấp *</label>
            <textarea className="textarea" value={details} onChange={(e) => setDetails(e.target.value)} required />
          </div>
          <div className="field">
            <label>Đính kèm tệp bằng chứng (ảnh/PDF/txt)</label>
            <input type="file" onChange={handleFile} />
            {evidenceFiles && <div className="muted" style={{ marginTop: 4 }}>Đã đính kèm: {evidenceFiles}</div>}
          </div>
          <button className="btn btn-primary">Gửi khiếu nại</button>
        </form>
      </div>
    </div>
  );
}

export function BrowsePostsPage({ initialParams, user, navigate }) {
  const [posts, setPosts] = useState([]);
  const [keyword, setKeyword] = useState(initialParams?.keyword || '');
  const [subject, setSubject] = useState('');
  const [area, setArea] = useState('');
  const [minRating, setMinRating] = useState('0');
  const [selectedTutor, setSelectedTutor] = useState(null);

  const load = () => {
    const q = new URLSearchParams({ keyword, subject, area, minRating }).toString();
    apiFetch(`/api/public/posts?${q}`).then(setPosts).catch(() => {});
  };
  useEffect(() => { load(); }, []);

  async function viewTutor(tutorId) {
    const detail = await apiFetch(`/api/public/tutors/${tutorId}`);
    setSelectedTutor(detail);
  }

  return (
    <div>
      <div className="card">
        <h2 className="section-title">Bài đăng quảng bá & Tìm kiếm Gia sư</h2>
        <div className="row">
          <input className="input" style={{ flex: 2, minWidth: 180 }} placeholder="Từ khóa (tên gia sư, môn học...)" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
          <input className="input" style={{ flex: 1, minWidth: 130 }} placeholder="Môn học" value={subject} onChange={(e) => setSubject(e.target.value)} />
          <input className="input" style={{ flex: 1, minWidth: 130 }} placeholder="Khu vực" value={area} onChange={(e) => setArea(e.target.value)} />
          <select className="select" style={{ width: 150 }} value={minRating} onChange={(e) => setMinRating(e.target.value)}>
            <option value="0">Mọi đánh giá</option>
            <option value="4">Từ 4.0★ trở lên</option>
            <option value="4.5">Từ 4.5★ trở lên</option>
          </select>
          <button className="btn btn-primary" onClick={load}>Tìm kiếm</button>
        </div>
      </div>

      {posts.length === 0 ? (
        <div className="card"><p className="muted">Không tìm thấy bài đăng gia sư nào phù hợp với bộ lọc.</p></div>
      ) : (
        <div className="grid-2">
          {posts.map((p) => (
            <div key={p.postId} className="card">
              <div className="between">
                <h3 className="sub-title" style={{ margin: 0 }}>{p.title}</h3>
                {p.isFeatured && <span className="badge badge-featured">Nổi bật</span>}
              </div>
              <div className="muted" style={{ margin: '4px 0 8px' }}>
                Gia sư: <strong>{p.tutorName}</strong> · ★ {Number(p.averageRating || 0).toFixed(1)} ({p.totalReviews} đánh giá) ·{' '}
                <span className={badgeClass(p.verificationStatus)}>{labelStatus(p.verificationStatus)}</span>
              </div>
              <p style={{ margin: '4px 0', fontSize: 14 }}><strong>Trình độ:</strong> {p.qualifications}</p>
              <p style={{ margin: '4px 0', fontSize: 14 }}><strong>Kinh nghiệm:</strong> {p.experience}</p>
              {p.achievements && <p style={{ margin: '4px 0', fontSize: 14 }}><strong>Thành tích:</strong> {p.achievements}</p>}
              <p style={{ margin: '4px 0', fontSize: 14 }}><strong>Dịch vụ:</strong> {p.services}</p>
              <div className="row" style={{ marginTop: 12 }}>
                <button className="btn btn-sm btn-primary" onClick={() => viewTutor(p.tutorId)}>Xem hồ sơ & Đánh giá</button>
                {(user?.role === 'Student' || user?.role === 'Parent') && (
                  <button className="btn btn-sm" onClick={() => navigate('sp-requests')}>Tạo yêu cầu tìm gia sư</button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {selectedTutor && (
        <div className="modal-backdrop" onClick={() => setSelectedTutor(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="between">
              <h2 className="section-title" style={{ margin: 0 }}>{selectedTutor.fullName}</h2>
              <button className="btn btn-sm" onClick={() => setSelectedTutor(null)}>Đóng</button>
            </div>
            <p className="muted">
              ★ {Number(selectedTutor.averageRating || 0).toFixed(1)} ({selectedTutor.totalReviews} đánh giá) · {selectedTutor.location || 'Hà Nội'}
            </p>
            <div style={{ fontSize: 14, marginBottom: 14 }}>
              <p><strong>Môn dạy:</strong> {selectedTutor.profile?.subjects}</p>
              <p><strong>Bằng cấp:</strong> {selectedTutor.profile?.qualifications}</p>
              <p><strong>Kinh nghiệm:</strong> {selectedTutor.profile?.experiences}</p>
              <p><strong>Kỹ năng:</strong> {selectedTutor.profile?.skills}</p>
              <p><strong>Khu vực dạy:</strong> {selectedTutor.profile?.preferredAreas}</p>
              <p><strong>Lịch rảnh:</strong> {selectedTutor.profile?.availability}</p>
            </div>
            <h3 className="sub-title">Đánh giá từ Học sinh / Phụ huynh ({selectedTutor.reviews?.length || 0})</h3>
            {(!selectedTutor.reviews || selectedTutor.reviews.length === 0) && <p className="muted">Chưa có đánh giá nào.</p>}
            {selectedTutor.reviews?.map((r) => (
              <div key={r.reviewId} style={{ padding: '8px 0', borderTop: '1px solid var(--border)' }}>
                <div className="between">
                  <strong>{r.reviewerName}</strong>
                  <span>{'★'.repeat(r.rating)} ({r.rating}/5)</span>
                </div>
                <div style={{ fontSize: 13.5 }}>{r.feedback}</div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
