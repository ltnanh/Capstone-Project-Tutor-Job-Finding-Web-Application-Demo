import React, { useEffect, useState } from 'react';
import { apiFetch, formatVND, badgeClass, labelStatus, labelFormat } from '../api';

const EMPTY_FORM = {
  subject: '',
  grade: '',
  academicLevel: 'Khá',
  learningFormat: 'Offline',
  location: 'Cầu Giấy, Hà Nội',
  budget: 250000,
  schedule: 'Thứ 3 & Thứ 5 - 19:00',
  description: '',
};

export function ManageRequestsPage() {
  const [items, setItems] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const [formModal, setFormModal] = useState(null); // { mode: 'create' | 'edit', id?, data }
  const [closeTarget, setCloseTarget] = useState(null);
  const [applicantsModal, setApplicantsModal] = useState(null); // { request, list }
  const [reviewModal, setReviewModal] = useState(null); // { requestId, tutorName, rating, feedback }

  const load = () => {
    const q = new URLSearchParams({ keyword }).toString();
    apiFetch(`/api/sp/requests?${q}`).then(setItems).catch(() => {});
  };
  useEffect(() => { load(); }, []);

  async function saveRequest(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      if (formModal.mode === 'create') {
        await apiFetch('/api/sp/requests', { method: 'POST', body: formModal.data });
        setMsg('Tạo yêu cầu tìm gia sư mới thành công!');
      } else {
        await apiFetch(`/api/sp/requests/${formModal.id}`, { method: 'PUT', body: formModal.data });
        setMsg('Cập nhật yêu cầu thành công!');
      }
      setFormModal(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  async function confirmClose() {
    setMsg(''); setErr('');
    try {
      const res = await apiFetch(`/api/sp/requests/${closeTarget.requestId}/close`, { method: 'POST' });
      setMsg(res.message);
      setCloseTarget(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  async function openApplicants(req) {
    setErr('');
    try {
      const list = await apiFetch(`/api/sp/requests/${req.requestId}/applicants`);
      setApplicantsModal({ request: req, list });
    } catch (ex) { setErr(ex.message); }
  }

  async function acceptTutor(requestId, applicationId) {
    setMsg(''); setErr('');
    try {
      const res = await apiFetch(`/api/sp/requests/${requestId}/accept/${applicationId}`, { method: 'POST' });
      setMsg(res.message);
      setApplicantsModal(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  async function submitReview(e) {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      await apiFetch('/api/sp/reviews', {
        method: 'POST',
        body: {
          requestId: reviewModal.requestId,
          rating: reviewModal.rating,
          feedback: reviewModal.feedback,
        },
      });
      setMsg('Cảm ơn bạn đã gửi đánh giá gia sư!');
      setReviewModal(null);
      load();
    } catch (ex) { setErr(ex.message); }
  }

  return (
    <div>
      <div className="card">
        <div className="between" style={{ marginBottom: 14 }}>
          <h2 className="section-title" style={{ margin: 0 }}>Quản lý yêu cầu tìm gia sư</h2>
          <button className="btn btn-primary" onClick={() => setFormModal({ mode: 'create', data: { ...EMPTY_FORM } })}>
            + Tạo yêu cầu mới
          </button>
        </div>
        {msg && <div className="alert alert-success">{msg}</div>}
        {err && <div className="alert alert-error">{err}</div>}
        <div className="row">
          <input className="input" style={{ maxWidth: 340 }} placeholder="Tìm theo môn học, khối lớp, địa điểm..." value={keyword} onChange={(e) => setKeyword(e.target.value)} />
          <button className="btn" onClick={load}>Tìm kiếm</button>
        </div>
      </div>

      {items.length === 0 && <div className="card"><p className="muted">Bạn chưa có yêu cầu tìm gia sư nào.</p></div>}
      {items.map(({ request: r, applicantCount, hasReviewed, matchedTutorName }) => (
        <div key={r.requestId} className="card">
          <div className="between">
            <div>
              <strong style={{ fontSize: 16 }}>{r.subject} — {r.grade}</strong>{' '}
              <span className={badgeClass(r.status)}>{labelStatus(r.status)}</span>
            </div>
            <span className="muted">Mã lớp: <code>{r.requestId.slice(0, 8)}</code></span>
          </div>
          <div className="muted" style={{ marginTop: 4 }}>
            Học lực: {r.academicLevel} · Hình thức: {labelFormat(r.learningFormat)} · Địa điểm: {r.location}
          </div>
          <div style={{ marginTop: 6, fontSize: 14 }}>
            Học phí: <strong>{formatVND(r.budget)}/buổi</strong> · Lịch học: {r.schedule}
          </div>
          {r.description && <p className="muted" style={{ margin: '6px 0' }}>{r.description}</p>}
          {matchedTutorName && (
            <div className="alert alert-info" style={{ marginTop: 8, marginBottom: 8 }}>
              Đã ghép lớp thành công với gia sư: <strong>{matchedTutorName}</strong>
            </div>
          )}
          <div className="row" style={{ marginTop: 10 }}>
            {r.status === 'Open' && (
              <>
                <button className="btn btn-sm btn-accent" onClick={() => openApplicants(r)}>
                  Xem ứng viên ({applicantCount})
                </button>
                <button className="btn btn-sm" onClick={() => setFormModal({ mode: 'edit', id: r.requestId, data: { ...r } })}>
                  Cập nhật
                </button>
                <button className="btn btn-sm btn-danger" onClick={() => setCloseTarget(r)}>
                  Đóng yêu cầu
                </button>
              </>
            )}
            {r.status === 'Matched' && !hasReviewed && (
              <button
                className="btn btn-sm btn-success"
                onClick={() => setReviewModal({ requestId: r.requestId, tutorName: matchedTutorName, rating: 5, feedback: '' })}
              >
                ★ Đánh giá gia sư
              </button>
            )}
            {r.status === 'Matched' && hasReviewed && (
              <span className="badge badge-resolved">Đã đánh giá gia sư</span>
            )}
          </div>
        </div>
      ))}

      {/* SP2 / SP3 Modal */}
      {formModal && (
        <div className="modal-backdrop" onClick={() => setFormModal(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2 className="section-title">{formModal.mode === 'create' ? 'Tạo yêu cầu tìm gia sư' : 'Cập nhật yêu cầu'}</h2>
            <form onSubmit={saveRequest}>
              <div className="grid-2">
                <div className="field">
                  <label>Môn học *</label>
                  <input className="input" value={formModal.data.subject} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, subject: e.target.value } })} required />
                </div>
                <div className="field">
                  <label>Khối lớp *</label>
                  <input className="input" value={formModal.data.grade} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, grade: e.target.value } })} required />
                </div>
                <div className="field">
                  <label>Học lực / Mục tiêu</label>
                  <input className="input" value={formModal.data.academicLevel} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, academicLevel: e.target.value } })} />
                </div>
                <div className="field">
                  <label>Hình thức học</label>
                  <select className="select" value={formModal.data.learningFormat} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, learningFormat: e.target.value } })}>
                    <option value="Offline">Trực tiếp</option>
                    <option value="Online">Trực tuyến</option>
                    <option value="Hybrid">Kết hợp</option>
                  </select>
                </div>
                <div className="field">
                  <label>Địa điểm</label>
                  <input className="input" value={formModal.data.location} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, location: e.target.value } })} />
                </div>
                <div className="field">
                  <label>Học phí dự kiến (VNĐ / buổi)</label>
                  <input className="input" type="number" min="50000" step="10000" value={formModal.data.budget} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, budget: Number(e.target.value) } })} required />
                </div>
              </div>
              <div className="field">
                <label>Lịch học mong muốn *</label>
                <input className="input" value={formModal.data.schedule} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, schedule: e.target.value } })} required />
              </div>
              <div className="field">
                <label>Mô tả thêm</label>
                <textarea className="textarea" value={formModal.data.description || ''} onChange={(e) => setFormModal({ ...formModal, data: { ...formModal.data, description: e.target.value } })} />
              </div>
              <div className="row">
                <button className="btn btn-primary" type="submit">Lưu yêu cầu</button>
                <button className="btn" type="button" onClick={() => setFormModal(null)}>Hủy</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* SP4 Close Confirm Modal */}
      {closeTarget && (
        <div className="modal-backdrop" onClick={() => setCloseTarget(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2 className="section-title">Xác nhận đóng yêu cầu</h2>
            <p>
              Bạn chắc chắn muốn đóng yêu cầu <strong>{closeTarget.subject} — {closeTarget.grade}</strong>?
              Mọi khoản phí môi giới đang tạm giữ của các gia sư ứng tuyển sẽ tự động được giải phóng về ví khả dụng của họ.
            </p>
            <div className="row">
              <button className="btn btn-danger" onClick={confirmClose}>Xác nhận đóng</button>
              <button className="btn" onClick={() => setCloseTarget(null)}>Hủy</button>
            </div>
          </div>
        </div>
      )}

      {/* SP5 Applicants Modal */}
      {applicantsModal && (
        <div className="modal-backdrop" onClick={() => setApplicantsModal(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="between">
              <h2 className="section-title" style={{ margin: 0 }}>Danh sách gia sư ứng tuyển</h2>
              <button className="btn btn-sm" onClick={() => setApplicantsModal(null)}>Đóng</button>
            </div>
            <p className="muted">
              Lớp: {applicantsModal.request.subject} — {applicantsModal.request.grade} ({formatVND(applicantsModal.request.budget)}/buổi)
            </p>
            {applicantsModal.list.length === 0 && <p className="muted">Chưa có gia sư nào ứng tuyển vào yêu cầu này.</p>}
            {applicantsModal.list.map(({ application: app, tutorName, averageRating, totalReviews, profile }) => (
              <div key={app.applicationId} className="card" style={{ padding: 14 }}>
                <div className="between">
                  <strong>{tutorName}</strong>
                  <span>★ {Number(averageRating || 0).toFixed(1)} ({totalReviews} đánh giá)</span>
                </div>
                <div className="muted" style={{ marginTop: 4 }}>{profile?.qualifications}</div>
                <div style={{ fontSize: 13.5, marginTop: 4 }}>{profile?.experiences}</div>
                <div className="between" style={{ marginTop: 10 }}>
                  <span className="muted">Phí tạm giữ: {formatVND(app.reservedFee)} · <span className={badgeClass(app.status)}>{labelStatus(app.status)}</span></span>
                  {app.status === 'Pending' && (
                    <button className="btn btn-sm btn-success" onClick={() => acceptTutor(applicantsModal.request.requestId, app.applicationId)}>
                      Chấp nhận ghép lớp
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* SP6 Review Modal */}
      {reviewModal && (
        <div className="modal-backdrop" onClick={() => setReviewModal(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2 className="section-title">Đánh giá gia sư</h2>
            <p className="muted">Gia sư: <strong>{reviewModal.tutorName}</strong></p>
            <form onSubmit={submitReview}>
              <div className="field">
                <label>Chấm điểm (1 – 5 sao)</label>
                <div className="row">
                  {[1, 2, 3, 4, 5].map((star) => (
                    <button
                      key={star}
                      type="button"
                      className={`btn btn-sm ${reviewModal.rating === star ? 'btn-primary' : ''}`}
                      onClick={() => setReviewModal({ ...reviewModal, rating: star })}
                    >
                      {star} ★
                    </button>
                  ))}
                </div>
              </div>
              <div className="field">
                <label>Nhận xét chi tiết</label>
                <textarea className="textarea" value={reviewModal.feedback} onChange={(e) => setReviewModal({ ...reviewModal, feedback: e.target.value })} required />
              </div>
              <div className="row">
                <button className="btn btn-primary" type="submit">Gửi đánh giá</button>
                <button className="btn" type="button" onClick={() => setReviewModal(null)}>Hủy</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
