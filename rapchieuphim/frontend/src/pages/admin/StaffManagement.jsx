import React, { useState, useEffect, useCallback } from 'react';
import { Plus, Edit2, Trash2, Mail, Phone, MapPin, X, CreditCard, Loader2, UserCircle, Lock, ShieldCheck } from 'lucide-react';
import axios from 'axios';

const StaffManagement = () => {
  const [staffs, setStaffs] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isEditMode, setIsEditMode] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  const API_URL = "http://localhost:8080/api/admin/employees";

  const initialForm = {
    id: '', 
    fullName: '', 
    email: '', 
    phoneNumber: '', 
    address: '',
    birthday: '', 
    gender: 'true', 
    cardId: '', 
    image: 'default-avatar.png',
    username: '', 
    password: '', 
    positionId: 2, 
    isActivated: true
  };

  const [formData, setFormData] = useState(initialForm);

  const getAuthHeader = useCallback(() => {
    const token = localStorage.getItem('token');
    return token ? { headers: { 'Authorization': `Bearer ${token}` } } : {};
  }, []);

  const fetchEmployees = useCallback(async () => {
    try {
      setIsLoading(true);
      const response = await axios.get(API_URL, getAuthHeader());
      setStaffs(response.data);
    } catch (error) {
      console.error("Lỗi lấy dữ liệu:", error);
    } finally {
      setIsLoading(false);
    }
  }, [getAuthHeader]);

  useEffect(() => { fetchEmployees(); }, [fetchEmployees]);

  const openEditModal = (staff) => {
    setIsEditMode(true);
    setFormData({
      id: staff.id || '',
      fullName: staff.fullName || '',
      email: staff.email || '',
      phoneNumber: staff.phoneNumber || '',
      address: staff.address || '',
      birthday: staff.birthday ? new Date(staff.birthday).toISOString().split('T')[0] : '',
      gender: String(staff.gender ?? true),
      cardId: staff.cardId || '', 
      image: staff.image || 'default-avatar.png',
      username: staff.username || '',
      password: '', 
      positionId: staff.positionId || 2, 
      isActivated: staff.isActivated ?? true
    });
    setIsModalOpen(true);
  };

  const openCreateModal = () => {
    setIsEditMode(false);
    setFormData(initialForm);
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...formData,
        gender: formData.gender === 'true',
        positionId: Number(formData.positionId),
        password: isEditMode && !formData.password ? "KEEP_OLD_PASSWORD" : formData.password
      };

      if (isEditMode) {
        await axios.put(`${API_URL}/update/${formData.id}`, payload, getAuthHeader());
        alert("Cập nhật thành công!");
      } else {
        await axios.post(`${API_URL}/create`, payload, getAuthHeader());
        alert("Tạo mới thành công!");
      }
      setIsModalOpen(false);
      fetchEmployees();
    } catch (error) {
      console.error("Lỗi submit 400:", error.response?.data);
      const errorMsg = error.response?.data?.message || "Dữ liệu không hợp lệ, vui lòng kiểm tra lại!";
      alert("Lỗi: " + errorMsg);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm(`Xác nhận xóa nhân viên ${id}?`)) {
      try {
        await axios.delete(`${API_URL}/delete/${id}`, getAuthHeader());
        alert("Đã xóa thành công!");
        fetchEmployees();
      } catch (error) {
        // FIX: Sử dụng biến error thay vì err để hết lỗi no-unused-vars
        console.error("Lỗi khi xóa nhân viên:", error);
        alert("Lỗi khi xóa!"); 
      }
    }
  };

  return (
    <div className="p-8 bg-[#020202] min-h-screen text-white font-sans selection:bg-blue-500/30">
      {/* Header */}
      <div className="flex justify-between items-end mb-12 px-2">
        <div>
          <h1 className="text-4xl font-black italic uppercase tracking-tighter">
            Hệ thống <span className="text-blue-500">Nhân sự</span>
          </h1>
          <p className="text-zinc-500 text-[11px] font-bold uppercase tracking-[0.4em] mt-3">Staff Management Console — 2026</p>
        </div>
        <button onClick={openCreateModal} className="bg-blue-600 hover:bg-blue-500 px-8 py-4 rounded-2xl font-black text-xs uppercase tracking-widest transition-all flex items-center gap-3 shadow-lg shadow-blue-600/20">
          <Plus size={20} /> Đăng ký mới
        </button>
      </div>

      {/* Table */}
      <div className="bg-zinc-900/30 border border-zinc-800/50 rounded-[2.5rem] overflow-hidden backdrop-blur-xl shadow-2xl">
        <table className="w-full text-left border-separate border-spacing-0">
          <thead>
            <tr className="bg-zinc-800/30 text-zinc-500 text-[10px] font-black uppercase tracking-[0.2em]">
              <th className="p-8">Hồ sơ & Chức vụ</th>
              <th className="p-8">Liên lạc</th>
              <th className="p-8">Địa chỉ & CCCD</th>
              <th className="p-8 text-right px-12">Thao tác</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-zinc-800/50">
            {isLoading ? (
              <tr><td colSpan="4" className="p-32 text-center"><Loader2 className="animate-spin text-blue-500 mx-auto" size={48} /></td></tr>
            ) : staffs.map((staff) => (
              /* FIX: hover:bg-white/[0.03] -> hover:bg-white/3 */
              <tr key={staff.id} className="hover:bg-white/3 transition-all group">
                <td className="p-8">
                  <div className="flex items-center gap-5">
                    <div className="relative">
                      <div className="w-14 h-14 rounded-2xl bg-zinc-800 overflow-hidden border border-zinc-700 group-hover:border-blue-500/50 transition-all">
                        {staff.image && staff.image !== 'default-avatar.png' ? (
                            <img src={staff.image} alt="Avatar" className="w-full h-full object-cover" />
                        ) : (
                            <div className="flex items-center justify-center h-full text-blue-500"><UserCircle size={28} /></div>
                        )}
                      </div>
                      {Number(staff.positionId) === 1 && (
                        <div className="absolute -top-2 -right-2 bg-amber-500 text-black p-1 rounded-lg">
                          <ShieldCheck size={14} />
                        </div>
                      )}
                    </div>
                    <div>
                      <div className="font-bold text-zinc-100 uppercase text-base group-hover:text-blue-400 transition-colors">{staff.fullName}</div>
                      <div className="flex items-center gap-2 mt-1">
                        <span className="text-blue-500 text-[10px] font-black font-mono bg-blue-500/10 px-2 py-0.5 rounded">#{staff.id}</span>
                        <span className="text-zinc-500 text-[10px] font-bold uppercase tracking-widest">
                            {staff.positionName || (Number(staff.positionId) === 1 ? "Quản lý" : "Nhân viên")}
                        </span>
                      </div>
                    </div>
                  </div>
                </td>
                <td className="p-8 text-zinc-400">
                  <div className="space-y-1 text-sm">
                    <div className="flex items-center gap-2"><Mail size={12} className="text-blue-500"/> {staff.email}</div>
                    <div className="flex items-center gap-2"><Phone size={12} className="text-blue-500"/> {staff.phoneNumber}</div>
                  </div>
                </td>
                <td className="p-8 text-zinc-400">
                  <div className="space-y-1 text-sm">
                    <div className="flex items-center gap-2"><MapPin size={12} className="text-zinc-600"/> {staff.address}</div>
                    <div className="flex items-center gap-2 font-mono"><CreditCard size={12} className="text-zinc-600"/> {staff.cardId || <span className="text-red-500/50 italic">Thiếu CCCD</span>}</div>
                  </div>
                </td>
                <td className="p-8 text-right px-12">
                  <div className="flex justify-end gap-3 opacity-0 group-hover:opacity-100 transition-opacity">
                    <button onClick={() => openEditModal(staff)} className="p-3 bg-zinc-800 hover:bg-zinc-700 rounded-xl transition-all"><Edit2 size={16} /></button>
                    <button onClick={() => handleDelete(staff.id)} className="p-3 bg-zinc-800 hover:bg-red-500/20 hover:text-red-500 rounded-xl transition-all"><Trash2 size={16} /></button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Modal */}
      {isModalOpen && (
        <div className="fixed inset-0 bg-black/90 backdrop-blur-md flex items-center justify-center z-50 p-4">
          <div className="bg-[#0c0c0c] border border-zinc-800 w-full max-w-4xl rounded-[2.5rem] p-12 shadow-2xl overflow-y-auto max-h-[95vh]">
              <div className="flex justify-between items-center mb-10">
                <h2 className="text-3xl font-black text-white uppercase italic tracking-tighter">
                  {isEditMode ? "Cập nhật hồ sơ" : "Tạo nhân sự mới"}
                </h2>
                <button onClick={() => setIsModalOpen(false)} className="bg-zinc-900 p-3 rounded-full text-zinc-500 hover:text-white transition-all"><X size={24}/></button>
              </div>

              <form onSubmit={handleSubmit} className="grid grid-cols-2 gap-8">
                <div className="col-span-2 space-y-2">
                    <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Link Ảnh đại diện</label>
                    <input className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none" 
                     placeholder="Nhập URL ảnh..."
                     value={formData.image} onChange={e => setFormData({...formData, image: e.target.value})} />
                </div>

                <div className="space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Mã NV (ID)</label>
                   <input required disabled={isEditMode} className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none disabled:opacity-40 font-mono text-blue-500" 
                    placeholder="VD: NV001"
                    value={formData.id} onChange={e => setFormData({...formData, id: e.target.value})} />
                </div>

                <div className="space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Tài khoản</label>
                   <input required disabled={isEditMode} className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none disabled:opacity-40" 
                    value={formData.username} onChange={e => setFormData({...formData, username: e.target.value})} />
                </div>

                <div className="col-span-2 space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1 flex items-center gap-2">
                    <Lock size={12}/> {isEditMode ? "Đổi mật khẩu (Bỏ trống nếu không đổi)" : "Mật khẩu thiết lập"}
                   </label>
                   <input 
                    required={!isEditMode} 
                    type="password" 
                    className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none" 
                    value={formData.password} onChange={e => setFormData({...formData, password: e.target.value})} 
                   />
                </div>

                <div className="col-span-2 space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Họ tên đầy đủ</label>
                   <input required className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none font-bold text-lg" 
                    value={formData.fullName} onChange={e => setFormData({...formData, fullName: e.target.value})} />
                </div>

                <div className="space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Email</label>
                   <input type="email" required className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none" 
                    value={formData.email} onChange={e => setFormData({...formData, email: e.target.value})} />
                </div>

                <div className="space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Số điện thoại</label>
                   <input required className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none font-mono" 
                    value={formData.phoneNumber} onChange={e => setFormData({...formData, phoneNumber: e.target.value})} />
                </div>

                <div className="col-span-2 space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Địa chỉ thường trú</label>
                   <input required className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none" 
                    value={formData.address} onChange={e => setFormData({...formData, address: e.target.value})} />
                </div>

                <div className="space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1 flex items-center gap-2"><CreditCard size={12}/> Số CCCD</label>
                   <input required className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none font-mono text-blue-400" 
                    value={formData.cardId} onChange={e => setFormData({...formData, cardId: e.target.value})} />
                </div>

                <div className="space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Ngày sinh</label>
                   <input type="date" required className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none" 
                    value={formData.birthday} onChange={e => setFormData({...formData, birthday: e.target.value})} />
                </div>

                <div className="space-y-2">
                   <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Giới tính</label>
                   <select className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none"
                    value={formData.gender} onChange={e => setFormData({...formData, gender: e.target.value})}>
                      <option value="true">Nam</option>
                      <option value="false">Nữ</option>
                   </select>
                </div>

                <div className="space-y-2">
                  <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Vai trò hệ thống</label>
                  <select required className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-5 py-4 outline-none text-blue-500 font-bold"
                    value={formData.positionId} 
                    onChange={e => setFormData({...formData, positionId: e.target.value})}>
                    <option value={1}>Quản lý</option>
                    <option value={2}>Nhân viên</option>
                  </select>
                </div>

                <div className="col-span-2 flex gap-4 mt-8">
                   <button type="button" onClick={() => setIsModalOpen(false)} className="flex-1 bg-zinc-900 text-zinc-500 py-4 rounded-2xl font-black text-xs uppercase tracking-widest hover:text-white transition-all border border-zinc-800">Hủy</button>
                   <button type="submit" className="flex-1 bg-blue-600 text-white py-4 rounded-2xl font-black text-xs uppercase tracking-widest hover:bg-blue-500 transition-all shadow-lg shadow-blue-500/20">
                    {isEditMode ? "Lưu thay đổi" : "Kích hoạt nhân sự"}
                   </button>
                </div>
              </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default StaffManagement;