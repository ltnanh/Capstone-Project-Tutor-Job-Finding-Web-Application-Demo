import React, { useEffect, useState } from 'react';
import { apiFetch, formatVND, badgeClass, labelStatus, labelRole, labelTxType } from '../api';

export function AdminVerifyPage() {
  const [list, setList] = useState([]);
  const [filter, setFilter] = useState('');
  const [selected, setSelected] = useState(null);
  const [reason, setReason] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = (st = filter) => {
    const q = st ? `?status=${st}` : '';
    apiFetch(`/api/admin/verifications${q}`).then((d) => {
      setList(d);
      if (d.length > 0 && !selected) setSelected(d[0]);
    });
  };
  useEffect(() => { load(); }, []);

  async function decide(decision) {
    if (!selected) return;
    setMsg(''); setErr('');
    try {
      const res = await apiFetch(`/api/admin/verifications/${selected.profile.tutorId}`, {
        method: 'POST',
        body: { decision, reason },
      });
      setMsg(res.message);
      setReason('');
      setSelected(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div>
      <div className="card">
        <div className="between">
          <h2 className="section-title" style={{ margin: 0 }}>Xét duyệt hồ sơ & CV Gia sư</h2>
          <div className="row">
            {['', 'Pending', 'Verified', 'Rejected'].map((st) => (
              <button key={st} className={`btn btn-sm ${filter === st ? 'btn-primary' : ''}`} onClick={() => { setFilter(st); load(st); }}>
                {st ? labelStatus(st) : 'Tất cả'}
              </button>
            ))}
          </div>
        </div>
        {msg && <div className="alert alert-success" style={{ marginTop: 12, marginBottom: 0 }}>{msg}</div>}
        {err && <div className="alert alert-error" style={{ marginTop: 12, marginBottom: 0 }}>{err}</div>}
      </div>

      <div className="grid-2">
        <div className="card">
          <h3 className="sub-title">Danh sách hồ sơ ({list.length})</h3>
          {list.map((item) => (
            <div
              key={item.profile.profileId}
              onClick={() => setSelected(item)}
              style={{
                padding: 12, borderRadius: 8, cursor: 'pointer', marginBottom: 8,
                border: selected?.profile.profileId === item.profile.profileId ? '2px solid var(--accent)' : '1px solid var(--border)',
              }}
            >
              <div className="between">
                <strong>{item.tutorName}</strong>
                <span className={badgeClass(item.profile.verificationStatus)}>{labelStatus(item.profile.verificationStatus)}</span>
              </div>
              <div className="muted">{item.profile.subjects || 'Chưa cập nhật môn dạy'}</div>
            </div>
          ))}
        </div>

        <div className="card">
          <h3 className="sub-title">Chi tiết hồ sơ & CV</h3>
          {!selected ? (
            <p className="muted">Chọn một hồ sơ bên trái để kiểm tra.</p>
          ) : (
            <div>
              <p><strong>Gia sư:</strong> {selected.tutorName} ({selected.tutorEmail})</p>
              <p><strong>Trạng thái:</strong> <span className={badgeClass(selected.profile.verificationStatus)}>{labelStatus(selected.profile.verificationStatus)}</span></p>
              <p><strong>Môn dạy:</strong> {selected.profile.subjects}</p>
              <p><strong>Bằng cấp:</strong> {selected.profile.qualifications}</p>
              <p><strong>Kinh nghiệm:</strong> {selected.profile.experiences}</p>
              <p><strong>Khu vực:</strong> {selected.profile.preferredAreas}</p>
              <p>
                <strong>CV đính kèm:</strong>{' '}
                {selected.profile.cvFiles ? (
                  <a href={`/api/files/${selected.profile.cvFiles}`} target="_blank" rel="noreferrer" style={{ color: 'var(--accent)', textDecoration: 'underline' }}>
                    {selected.profile.cvFiles}
                  </a>
                ) : 'Chưa tải lên'}
              </p>
              <div className="field">
                <label>Lý do từ chối</label>
                <textarea className="textarea" value={reason} onChange={(e) => setReason(e.target.value)} placeholder="Nhập lý do từ chối nếu hồ sơ không đạt..." />
              </div>
              <div className="row">
                <button className="btn btn-success" onClick={() => decide('Approve')}>✓ Phê duyệt</button>
                <button className="btn btn-danger" onClick={() => decide('Reject')}>✕ Từ chối</button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export function AdminModerationPage() {
  const [list, setList] = useState([]);
  const [filter, setFilter] = useState('');
  const [selected, setSelected] = useState(null);
  const [reason, setReason] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = (st = filter) => {
    const q = st ? `?status=${st}` : '';
    apiFetch(`/api/admin/posts${q}`).then((d) => {
      setList(d);
      if (d.length > 0 && !selected) setSelected(d[0]);
    });
  };
  useEffect(() => { load(); }, []);

  async function moderate(action) {
    if (!selected) return;
    setMsg(''); setErr('');
    try {
      const res = await apiFetch(`/api/admin/posts/${selected.post.postId}/moderate`, {
        method: 'POST',
        body: { action, reason },
      });
      setMsg(res.message);
      setReason('');
      setSelected(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div>
      <div className="card">
        <div className="between">
          <h2 className="section-title" style={{ margin: 0 }}>Kiểm duyệt bài đăng quảng cáo</h2>
          <div className="row">
            {['', 'Pending', 'Published', 'Rejected'].map((st) => (
              <button key={st} className={`btn btn-sm ${filter === st ? 'btn-primary' : ''}`} onClick={() => { setFilter(st); load(st); }}>
                {st ? labelStatus(st) : 'Tất cả'}
              </button>
            ))}
          </div>
        </div>
        {msg && <div className="alert alert-success" style={{ marginTop: 12, marginBottom: 0 }}>{msg}</div>}
        {err && <div className="alert alert-error" style={{ marginTop: 12, marginBottom: 0 }}>{err}</div>}
      </div>

      <div className="grid-2">
        <div className="card">
          <h3 className="sub-title">Bài đăng đã gửi ({list.length})</h3>
          {list.map((item) => (
            <div
              key={item.post.postId}
              onClick={() => setSelected(item)}
              style={{
                padding: 12, borderRadius: 8, cursor: 'pointer', marginBottom: 8,
                border: selected?.post.postId === item.post.postId ? '2px solid var(--accent)' : '1px solid var(--border)',
              }}
            >
              <div className="between">
                <strong>{item.post.title}</strong>
                <span className={badgeClass(item.post.status)}>{labelStatus(item.post.status)}</span>
              </div>
              <div className="muted">Gia sư: {item.tutorName} {item.post.isFeatured ? '· Bài nổi bật (50.000đ)' : ''}</div>
            </div>
          ))}
        </div>

        <div className="card">
          <h3 className="sub-title">Chi tiết bài đăng quảng cáo</h3>
          {!selected ? (
            <p className="muted">Chọn một bài đăng bên trái để kiểm duyệt.</p>
          ) : (
            <div>
              <p><strong>Tiêu đề:</strong> {selected.post.title}</p>
              <p><strong>Gia sư:</strong> {selected.tutorName} · <span className={badgeClass(selected.post.status)}>{labelStatus(selected.post.status)}</span></p>
              <p><strong>Trình độ:</strong> {selected.post.qualifications}</p>
              <p><strong>Kinh nghiệm:</strong> {selected.post.experience}</p>
              <p><strong>Dịch vụ:</strong> {selected.post.services}</p>
              {selected.post.isFeatured && (
                <div className="alert alert-info">
                  Bài đăng nổi bật (đã thanh toán 50.000đ). Nếu bấm <strong>Từ chối</strong> khi bài đang chờ duyệt, hệ thống sẽ tự động hoàn 50.000đ về ví gia sư.
                </div>
              )}
              <div className="field">
                <label>Lý do từ chối / Ghi chú kiểm duyệt</label>
                <textarea className="textarea" value={reason} onChange={(e) => setReason(e.target.value)} />
              </div>
              <div className="row">
                <button className="btn btn-success" onClick={() => moderate('Approve')}>✓ Chấp thuận đăng</button>
                <button className="btn btn-danger" onClick={() => moderate('Reject')}>✕ Từ chối</button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export function AdminComplaintsPage() {
  const [list, setList] = useState([]);
  const [filter, setFilter] = useState('');
  const [selected, setSelected] = useState(null);
  const [decision, setDecision] = useState('');
  const [refund, setRefund] = useState(false);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = (st = filter) => {
    const q = st ? `?status=${st}` : '';
    apiFetch(`/api/admin/complaints${q}`).then((d) => {
      setList(d);
      if (d.length > 0 && !selected) setSelected(d[0]);
    });
  };
  useEffect(() => { load(); }, []);

  async function resolve(action) {
    if (!selected) return;
    setMsg(''); setErr('');
    try {
      const res = await apiFetch(`/api/admin/complaints/${selected.complaint.complaintId}/resolve`, {
        method: 'POST',
        body: { action, decision, refundBrokerageFee: refund },
      });
      setMsg(res.message);
      setDecision(''); setRefund(false);
      setSelected(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div>
      <div className="card">
        <div className="between">
          <h2 className="section-title" style={{ margin: 0 }}>Xử lý khiếu nại & Tranh chấp</h2>
          <div className="row">
            {['', 'Pending', 'Resolved', 'Rejected'].map((st) => (
              <button key={st} className={`btn btn-sm ${filter === st ? 'btn-primary' : ''}`} onClick={() => { setFilter(st); load(st); }}>
                {st ? labelStatus(st) : 'Tất cả'}
              </button>
            ))}
          </div>
        </div>
        {msg && <div className="alert alert-success" style={{ marginTop: 12, marginBottom: 0 }}>{msg}</div>}
        {err && <div className="alert alert-error" style={{ marginTop: 12, marginBottom: 0 }}>{err}</div>}
      </div>

      <div className="grid-2">
        <div className="card">
          <h3 className="sub-title">Danh sách khiếu nại ({list.length})</h3>
          {list.map((item) => (
            <div
              key={item.complaint.complaintId}
              onClick={() => setSelected(item)}
              style={{
                padding: 12, borderRadius: 8, cursor: 'pointer', marginBottom: 8,
                border: selected?.complaint.complaintId === item.complaint.complaintId ? '2px solid var(--accent)' : '1px solid var(--border)',
              }}
            >
              <div className="between">
                <strong>#{item.complaint.complaintId.slice(0, 8)} — {item.reporterName} ({labelRole(item.reporterRole)})</strong>
                <span className={badgeClass(item.complaint.status)}>{labelStatus(item.complaint.status)}</span>
              </div>
              <div className="muted" style={{ marginTop: 4 }}>{item.complaint.details.slice(0, 90)}...</div>
            </div>
          ))}
        </div>

        <div className="card">
          <h3 className="sub-title">Chi tiết khiếu nại & Giải quyết</h3>
          {!selected ? (
            <p className="muted">Chọn một khiếu nại bên trái để xử lý.</p>
          ) : (
            <div>
              <p><strong>Người gửi:</strong> {selected.reporterName} ({labelRole(selected.reporterRole)}) · <span className={badgeClass(selected.complaint.status)}>{labelStatus(selected.complaint.status)}</span></p>
              <p><strong>Nội dung:</strong> {selected.complaint.details}</p>
              {selected.complaint.evidenceFiles && (
                <p>
                  <strong>Bằng chứng:</strong>{' '}
                  <a href={`/api/files/${selected.complaint.evidenceFiles}`} target="_blank" rel="noreferrer" style={{ color: 'var(--accent)', textDecoration: 'underline' }}>
                    {selected.complaint.evidenceFiles}
                  </a>
                </p>
              )}
              {selected.relatedRequest && (
                <div className="alert alert-info">
                  <strong>Lớp liên quan:</strong> {selected.relatedRequest.subject} — {selected.relatedRequest.grade} ({labelStatus(selected.relatedRequest.status)})<br />
                  <strong>Giao dịch liên quan:</strong> {selected.relatedTransactions?.length || 0} bản ghi
                  {selected.relatedTransactions?.map((t) => (
                    <div key={t.transactionId}>• {labelTxType(t.type)}: {formatVND(t.amount)} ({labelStatus(t.status)})</div>
                  ))}
                </div>
              )}
              <div className="field">
                <label style={{ fontWeight: 500, display: 'flex', gap: 8, alignItems: 'center' }}>
                  <input type="checkbox" checked={refund} onChange={(e) => setRefund(e.target.checked)} />
                  Hoàn phí môi giới về ví gia sư (nếu chấp nhận khiếu nại)
                </label>
              </div>
              <div className="field">
                <label>Phản hồi / Lý do quyết định</label>
                <textarea className="textarea" value={decision} onChange={(e) => setDecision(e.target.value)} />
              </div>
              <div className="row">
                <button className="btn btn-success" onClick={() => resolve('Resolve')}>✓ Chấp nhận & Giải quyết</button>
                <button className="btn btn-danger" onClick={() => resolve('Reject')}>✕ Từ chối</button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
