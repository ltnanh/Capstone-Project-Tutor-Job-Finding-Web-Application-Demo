import React, { useEffect, useState } from 'react';
import { apiFetch, uploadFile, formatVND, badgeClass, labelStatus, labelTxType, labelFormat } from '../api';

export function TutorProfilePage() {
  const [form, setForm] = useState({
    subjects: '', qualifications: '', experiences: '', skills: '', preferredAreas: '', availability: '', cvFiles: '',
  });
  const [meta, setMeta] = useState({ verificationStatus: 'Pending', rejectionReason: null, averageRating: 0, totalReviews: 0 });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = () => {
    apiFetch('/api/tutor/profile').then((d) => {
      const p = d.profile || {};
      setForm({
        subjects: p.subjects || '',
        qualifications: p.qualifications || '',
        experiences: p.experiences || '',
        skills: p.skills || '',
        preferredAreas: p.preferredAreas || '',
        availability: p.availability || '',
        cvFiles: p.cvFiles || '',
      });
      setMeta({
        verificationStatus: p.verificationStatus || 'Pending',
        rejectionReason: p.rejectionReason,
        averageRating: d.averageRating,
        totalReviews: d.totalReviews,
      });
    });
  };
  useEffect(() => { load(); }, []);

  async function handleCV(e) {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const res = await uploadFile(file);
      setForm((f) => ({ ...f, cvFiles: res.filename }));
      setMsg('Đã tải lên file CV: ' + res.filename + '. Hãy bấm Lưu để gửi duyệt.');
    } catch (ex) { setErr(ex.message); }
  }

  async function save(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      await apiFetch('/api/tutor/profile', { method: 'PUT', body: form });
      setMsg('Đã lưu hồ sơ & CV! Trạng thái chuyển sang chờ quản trị viên xác minh.');
      load();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div className="card" style={{ maxWidth: 920, margin: '0 auto' }}>
      <div className="between" style={{ marginBottom: 14 }}>
        <h2 className="section-title" style={{ margin: 0 }}>Hồ sơ chuyên môn & CV Gia sư</h2>
        <div>
          <span className={badgeClass(meta.verificationStatus)}>Trạng thái: {labelStatus(meta.verificationStatus)}</span>{' '}
          <span className="muted">★ {Number(meta.averageRating || 0).toFixed(1)} ({meta.totalReviews} đánh giá)</span>
        </div>
      </div>
      {meta.rejectionReason && (
        <div className="alert alert-error"><strong>Lý do từ chối từ Admin:</strong> {meta.rejectionReason}</div>
      )}
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-error">{err}</div>}

      <form onSubmit={save}>
        <div className="grid-2">
          <div className="field">
            <label>Môn giảng dạy *</label>
            <input className="input" value={form.subjects} onChange={(e) => setForm({ ...form, subjects: e.target.value })} required />
          </div>
          <div className="field">
            <label>Khu vực dạy *</label>
            <input className="input" value={form.preferredAreas} onChange={(e) => setForm({ ...form, preferredAreas: e.target.value })} required />
          </div>
        </div>
        <div className="field">
          <label>Bằng cấp / Chứng chỉ *</label>
          <input className="input" value={form.qualifications} onChange={(e) => setForm({ ...form, qualifications: e.target.value })} required />
        </div>
        <div className="field">
          <label>Kinh nghiệm giảng dạy *</label>
          <textarea className="textarea" value={form.experiences} onChange={(e) => setForm({ ...form, experiences: e.target.value })} required />
        </div>
        <div className="field">
          <label>Kỹ năng sư phạm</label>
          <input className="input" value={form.skills} onChange={(e) => setForm({ ...form, skills: e.target.value })} />
        </div>
        <div className="field">
          <label>Lịch rảnh hàng tuần *</label>
          <input className="input" value={form.availability} onChange={(e) => setForm({ ...form, availability: e.target.value })} required />
        </div>
        <div className="field">
          <label>Tải lên CV / Chứng chỉ (PDF/Ảnh)</label>
          <input type="file" onChange={handleCV} />
          {form.cvFiles && (
            <div className="muted" style={{ marginTop: 4 }}>
              CV hiện tại: <a href={`/api/files/${form.cvFiles}`} target="_blank" rel="noreferrer" style={{ color: 'var(--accent)', textDecoration: 'underline' }}>{form.cvFiles}</a>
            </div>
          )}
        </div>
        <button className="btn btn-primary">Lưu & Gửi xác minh</button>
      </form>
    </div>
  );
}

export function JobSearchPage({ navigate }) {
  const [jobs, setJobs] = useState([]);
  const [myApps, setMyApps] = useState([]);
  const [wallet, setWallet] = useState(null);
  const [tab, setTab] = useState('marketplace');
  const [filters, setFilters] = useState({ keyword: '', subject: '', format: '', location: '', minBudget: '' });
  const [detailJob, setDetailJob] = useState(null);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadJobs = () => {
    const q = new URLSearchParams({
      keyword: filters.keyword,
      subject: filters.subject,
      format: filters.format,
      location: filters.location,
      minBudget: filters.minBudget || '0',
    }).toString();
    apiFetch(`/api/tutor/jobs?${q}`).then(setJobs).catch(() => {});
    apiFetch('/api/tutor/applications').then(setMyApps).catch(() => {});
    apiFetch('/api/tutor/wallet').then((d) => setWallet(d.wallet)).catch(() => {});
  };
  useEffect(() => { loadJobs(); }, []);

  async function applyJob(requestId) {
    setMsg(''); setErr('');
    try {
      const res = await apiFetch(`/api/tutor/jobs/${requestId}/apply`, { method: 'POST' });
      setMsg(res.message);
      setDetailJob(null);
      loadJobs();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div>
      <div className="card">
        <div className="between" style={{ marginBottom: 12 }}>
          <h2 className="section-title" style={{ margin: 0 }}>Tìm kiếm lớp & Ứng tuyển</h2>
          <div className="row">
            <button className={`btn btn-sm ${tab === 'marketplace' ? 'btn-primary' : ''}`} onClick={() => setTab('marketplace')}>
              Lớp đang mở ({jobs.length})
            </button>
            <button className={`btn btn-sm ${tab === 'my-apps' ? 'btn-primary' : ''}`} onClick={() => setTab('my-apps')}>
              Đơn đã ứng tuyển ({myApps.length})
            </button>
          </div>
        </div>
        {wallet && (
          <div className="alert alert-info" style={{ marginBottom: 12 }}>
            Số dư khả dụng: <strong>{formatVND(wallet.availableBalance)}</strong> · Đang tạm giữ: <strong>{formatVND(wallet.reservedBalance)}</strong>{' '}
            <button className="btn btn-sm" style={{ marginLeft: 8 }} onClick={() => navigate('tutor-wallet')}>Nạp thêm tiền</button>
          </div>
        )}
        {msg && <div className="alert alert-success">{msg}</div>}
        {err && <div className="alert alert-error">{err}</div>}

        {tab === 'marketplace' && (
          <div className="row">
            <input className="input" style={{ flex: 2, minWidth: 160 }} placeholder="Từ khóa..." value={filters.keyword} onChange={(e) => setFilters({ ...filters, keyword: e.target.value })} />
            <input className="input" style={{ flex: 1, minWidth: 120 }} placeholder="Môn học" value={filters.subject} onChange={(e) => setFilters({ ...filters, subject: e.target.value })} />
            <select className="select" style={{ width: 150 }} value={filters.format} onChange={(e) => setFilters({ ...filters, format: e.target.value })}>
              <option value="">Mọi hình thức</option>
              <option value="Offline">Trực tiếp</option>
              <option value="Online">Trực tuyến</option>
              <option value="Hybrid">Kết hợp</option>
            </select>
            <input className="input" style={{ width: 140 }} type="number" placeholder="Học phí tối thiểu" value={filters.minBudget} onChange={(e) => setFilters({ ...filters, minBudget: e.target.value })} />
            <button className="btn btn-primary" onClick={loadJobs}>Lọc lớp</button>
          </div>
        )}
      </div>

      {tab === 'marketplace' ? (
        jobs.length === 0 ? (
          <div className="card"><p className="muted">Không có lớp đang mở nào khớp bộ lọc.</p></div>
        ) : (
          jobs.map((item) => {
            const r = item.request;
            return (
              <div key={r.requestId} className="card">
                <div className="between">
                  <div>
                    <strong style={{ fontSize: 16 }}>{r.subject} — {r.grade}</strong>{' '}
                    {item.isRecommended && <span className="badge badge-featured">Gợi ý phù hợp</span>}
                    {item.hasApplied && <span className="badge badge-pending" style={{ marginLeft: 6 }}>Đã ứng tuyển</span>}
                  </div>
                  <strong>{formatVND(r.budget)}/buổi</strong>
                </div>
                <div className="muted" style={{ marginTop: 4 }}>
                  {r.academicLevel} · {labelFormat(r.learningFormat)} · {r.location} · Lịch: {r.schedule}
                </div>
                {r.description && <p style={{ fontSize: 13.5, margin: '6px 0' }}>{r.description}</p>}
                <div className="between" style={{ marginTop: 10 }}>
                  <span className="muted">Phí môi giới tạm giữ (20%): <strong>{formatVND(item.requiredBrokerageFee)}</strong> · {item.applicantCount} ứng viên</span>
                  <button className="btn btn-sm btn-primary" disabled={item.hasApplied} onClick={() => setDetailJob(item)}>
                    {item.hasApplied ? 'Đã ứng tuyển' : 'Xem chi tiết & Ứng tuyển'}
                  </button>
                </div>
              </div>
            );
          })
        )
      ) : (
        <div className="card">
          <table className="table">
            <thead>
              <tr>
                <th>Môn học & Lớp</th>
                <th>Học phí</th>
                <th>Phí tạm giữ</th>
                <th>Trạng thái đơn</th>
              </tr>
            </thead>
            <tbody>
              {myApps.map(({ application: a, request: r }) => (
                <tr key={a.applicationId}>
                  <td>{r ? `${r.subject} — ${r.grade}` : a.requestId}</td>
                  <td>{r ? formatVND(r.budget) : '-'}</td>
                  <td>{formatVND(a.reservedFee)}</td>
                  <td><span className={badgeClass(a.status)}>{labelStatus(a.status)}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {detailJob && (
        <div className="modal-backdrop" onClick={() => setDetailJob(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2 className="section-title">Chi tiết lớp & Xác nhận ứng tuyển</h2>
            <p><strong>{detailJob.request.subject} — {detailJob.request.grade}</strong></p>
            <p className="muted">{detailJob.request.academicLevel} · {labelFormat(detailJob.request.learningFormat)} · {detailJob.request.location}</p>
            <p>Học phí: <strong>{formatVND(detailJob.request.budget)}/buổi</strong> · Lịch: {detailJob.request.schedule}</p>
            <p>{detailJob.request.description}</p>
            <div className="alert alert-info">
              Phí môi giới cần tạm giữ: <strong>{formatVND(detailJob.requiredBrokerageFee)}</strong><br />
              Số dư khả dụng của bạn: <strong>{formatVND(wallet?.availableBalance)}</strong><br />
              <span className="muted">Phí sẽ chỉ bị khấu trừ thật khi Phụ huynh/Học sinh chấp nhận bạn; nếu lớp đóng hoặc chọn gia sư khác, phí sẽ hoàn về ví ngay lập tức.</span>
            </div>
            <div className="row">
              <button className="btn btn-primary" onClick={() => applyJob(detailJob.request.requestId)}>Xác nhận ứng tuyển & Tạm giữ phí</button>
              <button className="btn" onClick={() => setDetailJob(null)}>Đóng</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export function TutorPostsPage() {
  const [posts, setPosts] = useState([]);
  const [form, setForm] = useState({
    title: '', qualifications: '', experience: '', achievements: '', services: '', isFeatured: false,
  });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = () => apiFetch('/api/tutor/posts').then(setPosts).catch(() => {});
  useEffect(() => { load(); }, []);

  async function submit(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      const res = await apiFetch('/api/tutor/posts', { method: 'POST', body: form });
      setMsg(res.message);
      setForm({ title: '', qualifications: '', experience: '', achievements: '', services: '', isFeatured: false });
      load();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div className="grid-2">
      <div className="card">
        <h2 className="section-title">Đăng bài quảng bá gia sư</h2>
        {msg && <div className="alert alert-success">{msg}</div>}
        {err && <div className="alert alert-error">{err}</div>}
        <form onSubmit={submit}>
          <div className="field">
            <label>Tiêu đề bài đăng *</label>
            <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          </div>
          <div className="field">
            <label>Trình độ / Bằng cấp nổi bật *</label>
            <input className="input" value={form.qualifications} onChange={(e) => setForm({ ...form, qualifications: e.target.value })} required />
          </div>
          <div className="field">
            <label>Kinh nghiệm giảng dạy</label>
            <textarea className="textarea" value={form.experience} onChange={(e) => setForm({ ...form, experience: e.target.value })} />
          </div>
          <div className="field">
            <label>Thành tích</label>
            <input className="input" value={form.achievements} onChange={(e) => setForm({ ...form, achievements: e.target.value })} />
          </div>
          <div className="field">
            <label>Dịch vụ & Học phí đề xuất *</label>
            <textarea className="textarea" value={form.services} onChange={(e) => setForm({ ...form, services: e.target.value })} required />
          </div>
          <div className="field">
            <label style={{ fontWeight: 500, display: 'flex', gap: 8, alignItems: 'center' }}>
              <input type="checkbox" checked={form.isFeatured} onChange={(e) => setForm({ ...form, isFeatured: e.target.checked })} />
              Đăng bài nổi bật — Phí 50.000đ (tự động hoàn nếu không được duyệt)
            </label>
          </div>
          <button className="btn btn-primary">Gửi bài chờ Admin duyệt</button>
        </form>
      </div>

      <div className="card">
        <h2 className="section-title">Bài quảng cáo của tôi</h2>
        {posts.length === 0 && <p className="muted">Bạn chưa có bài đăng nào.</p>}
        {posts.map((p) => (
          <div key={p.postId} style={{ padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
            <div className="between">
              <strong>{p.title}</strong>
              <span className={badgeClass(p.status)}>{labelStatus(p.status)}</span>
            </div>
            <div className="muted" style={{ marginTop: 4 }}>
              {p.isFeatured ? 'Bài nổi bật (50.000đ) · ' : 'Bài thường · '}
              {p.services}
            </div>
            {p.rejectionReason && (
              <div className="alert alert-error" style={{ marginTop: 6, marginBottom: 0 }}>
                Lý do từ chối: {p.rejectionReason}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}

export function TutorWalletPage() {
  const [data, setData] = useState({ wallet: null, transactions: [], paymentSessions: [] });
  const [amount, setAmount] = useState(200000);
  const [gateway, setGateway] = useState('VNPay');
  const [activeSession, setActiveSession] = useState(null);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = () => apiFetch('/api/tutor/wallet').then(setData).catch(() => {});
  useEffect(() => { load(); }, []);

  async function startDeposit(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      const session = await apiFetch('/api/tutor/wallet/deposit/initiate', {
        method: 'POST',
        body: { amount: Number(amount), gateway },
      });
      setActiveSession(session);
    } catch (ex) { setErr(ex.message); }
  }

  async function confirmPayment() {
    setMsg(''); setErr('');
    try {
      const res = await apiFetch(`/api/tutor/wallet/deposit/${activeSession.sessionId}/confirm`, { method: 'POST' });
      setMsg(res.message);
      setActiveSession(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  async function cancelPayment() {
    await apiFetch(`/api/tutor/wallet/deposit/${activeSession.sessionId}/cancel`, { method: 'POST' });
    setActiveSession(null);
    setErr('Giao dịch nạp tiền đã bị hủy.');
    load();
  }

  return (
    <div>
      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-error">{err}</div>}

      <div className="grid-2">
        <div className="card">
          <h2 className="section-title">Ví Gia sư</h2>
          <div className="grid-2">
            <div className="card" style={{ background: '#f0fdf4', borderColor: '#bbf7d0', marginBottom: 0 }}>
              <div className="muted">Số dư khả dụng</div>
              <div style={{ fontSize: 26, fontWeight: 700, color: '#166534' }}>
                {formatVND(data.wallet?.availableBalance)}
              </div>
            </div>
            <div className="card" style={{ background: '#fefce8', borderColor: '#fde68a', marginBottom: 0 }}>
              <div className="muted">Đang tạm giữ</div>
              <div style={{ fontSize: 26, fontWeight: 700, color: '#92400e' }}>
                {formatVND(data.wallet?.reservedBalance)}
              </div>
            </div>
          </div>
        </div>

        <div className="card">
          <h2 className="section-title">Nạp tiền vào ví</h2>
          <form onSubmit={startDeposit}>
            <div className="grid-2">
              <div className="field">
                <label>Số tiền nạp (VNĐ)</label>
                <input className="input" type="number" min="10000" step="10000" value={amount} onChange={(e) => setAmount(e.target.value)} required />
              </div>
              <div className="field">
                <label>Cổng thanh toán bên thứ ba</label>
                <select className="select" value={gateway} onChange={(e) => setGateway(e.target.value)}>
                  <option value="VNPay">VNPay</option>
                  <option value="MoMo">MoMo</option>
                  <option value="Stripe">Stripe</option>
                </select>
              </div>
            </div>
            <button className="btn btn-primary">Tiếp tục thanh toán</button>
          </form>
        </div>
      </div>

      <div className="card">
        <h2 className="section-title">Lịch sử giao dịch</h2>
        <table className="table">
          <thead>
            <tr>
              <th>Mã giao dịch</th>
              <th>Loại giao dịch</th>
              <th>Số tiền</th>
              <th>Mã tham chiếu</th>
              <th>Trạng thái</th>
            </tr>
          </thead>
          <tbody>
            {data.transactions.map((t) => (
              <tr key={t.transactionId}>
                <td><code>{t.transactionId.slice(0, 8)}</code></td>
                <td><strong>{labelTxType(t.type)}</strong></td>
                <td>{formatVND(t.amount)}</td>
                <td><code>{t.referenceId ? t.referenceId.slice(0, 8) : '--'}</code></td>
                <td><span className={badgeClass(t.status)}>{labelStatus(t.status)}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Mock Third-Party Payment Gateway QR Modal */}
      {activeSession && (
        <div className="modal-backdrop">
          <div className="modal" style={{ textAlign: 'center', maxWidth: 420 }}>
            <h2 className="section-title">Cổng thanh toán {activeSession.gateway}</h2>
            <p className="muted">Mã phiên: <code>{activeSession.sessionId.slice(0, 12)}</code></p>
            <div style={{ fontSize: 26, fontWeight: 700, margin: '10px 0', color: 'var(--accent)' }}>
              {formatVND(activeSession.amount)}
            </div>
            <div style={{ width: 160, height: 160, margin: '14px auto', border: '2px dashed #94a3b8', borderRadius: 10, display: 'flex', alignItems: 'center', justifyContent: 'center', background: '#f8fafc', fontSize: 13, color: '#475569' }}>
              [MÃ QR {activeSession.gateway}]<br />Quét để thanh toán
            </div>
            <p className="muted">Bấm nút bên dưới để giả lập callback xác nhận từ {activeSession.gateway}:</p>
            <div className="row" style={{ justifyContent: 'center', marginTop: 14 }}>
              <button className="btn btn-success" onClick={confirmPayment}>✓ Xác nhận thanh toán thành công</button>
              <button className="btn btn-danger" onClick={cancelPayment}>Hủy giao dịch</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
