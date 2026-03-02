import React, { useEffect, useState, useCallback } from 'react';
import axios from '../../api/axiosClient';
import { Trash2, Edit2, Image as ImageIcon, Phone, MapPin } from 'lucide-react';

const CinemaManagement = () => {
    const [cinemas, setCinemas] = useState([]);
    // FIX 1: Đồng bộ tên field thành phone_number để khớp với API và các hàm xử lý
    const [form, setForm] = useState({ 
        name: '', 
        address: '', 
        phoneNumber: '', 
        image: '' 
    });
    const [editingId, setEditingId] = useState(null);

    const fetchCinemas = useCallback(async () => {
        try {
            const res = await axios.get('/cinemas');
            const data = res?.data || res || [];
            const activeCinemas = Array.isArray(data) 
                ? data.filter(c => !c.is_delete) 
                : [];
            setCinemas(activeCinemas);
        } catch (err) {
            console.error("Lỗi fetch:", err);
            setCinemas([]);
        }
    }, []);

    useEffect(() => {
        let isMounted = true;
        const loadData = async () => {
            if (isMounted) await fetchCinemas();
        };
        loadData();
        return () => { isMounted = false; };
    }, [fetchCinemas]);

    const handleCancel = () => {
        // FIX 2: Đảm bảo reset về chuỗi rỗng, không để undefined
        setForm({ name: '', address: '', phoneNumber: '', image: '' });
        setEditingId(null);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            if (editingId) {
                await axios.put(`/cinemas/${editingId}`, form);
            } else {
                await axios.post('/cinemas', form);
            }
            handleCancel();
            fetchCinemas();
        } catch (err) {
            console.error("Lỗi lưu:", err);
            alert("Lỗi khi lưu dữ liệu!");
        }
    };

    const handleDelete = async (id) => {
        if (window.confirm("Bạn có chắc muốn xóa rạp này?")) {
            try {
                await axios.delete(`/cinemas/${id}`);
                fetchCinemas();
            } catch (err) {
                console.error("Lỗi xóa:", err);
                alert("Lỗi khi xóa!");
            }
        }
    };

    const handleChange = (field, value) => {
        setForm(prev => ({ ...prev, [field]: value }));
    };

    return (
        <div className="p-6 text-white max-w-7xl mx-auto">
            <h1 className="text-2xl font-black mb-6 uppercase italic flex items-center gap-3">
                <div className="w-2 h-8 bg-blue-600"></div>
                Quản Lý Hệ Thống Rạp
            </h1>
            
            <form onSubmit={handleSubmit} 
                className={`p-6 rounded-3xl mb-8 shadow-2xl transition-all border ${
                    editingId ? 'bg-amber-900/10 border-amber-500/30' : 'bg-zinc-900/80 border-zinc-800'
                }`}>
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
                    <div className="space-y-1">
                        <label className="text-[10px] uppercase font-bold text-zinc-500 ml-2">Tên rạp</label>
                        <input type="text" placeholder="ICA Thủ Đức..." className="w-full bg-zinc-800 p-3 rounded-xl outline-none focus:ring-2 ring-blue-500 text-white"
                            value={form.name || ''} onChange={e => handleChange('name', e.target.value)} required />
                    </div>
                    <div className="space-y-1">
                        <label className="text-[10px] uppercase font-bold text-zinc-500 ml-2">Số điện thoại</label>
                        <input type="text" placeholder="0901 xxxx..." className="w-full bg-zinc-800 p-3 rounded-xl outline-none focus:ring-2 ring-blue-500 text-white"
                            value={form.phoneNumber || ''} onChange={e => handleChange('phoneNumber', e.target.value)} required />
                    </div>
                    <div className="space-y-1">
                        <label className="text-[10px] uppercase font-bold text-zinc-500 ml-2">Địa chỉ</label>
                        <input type="text" placeholder="Số 1, Võ Văn Ngân..." className="w-full bg-zinc-800 p-3 rounded-xl outline-none focus:ring-2 ring-blue-500 text-white"
                            value={form.address || ''} onChange={e => handleChange('address', e.target.value)} required />
                    </div>
                    <div className="space-y-1">
                        <label className="text-[10px] uppercase font-bold text-zinc-500 ml-2">Link hình ảnh</label>
                        <input type="text" placeholder="https://..." className="w-full bg-zinc-800 p-3 rounded-xl outline-none focus:ring-2 ring-blue-500 text-white"
                            value={form.image || ''} onChange={e => handleChange('image', e.target.value)} />
                    </div>
                </div>
                
                <div className="flex gap-2 mt-6">
                    <button type="submit" className={`grow py-3 font-bold rounded-xl hover:scale-[1.01] active:scale-95 transition-all shadow-lg ${
                        editingId ? 'bg-amber-600 shadow-amber-900/20' : 'bg-blue-600 shadow-blue-900/20'
                    }`}>
                        {editingId ? 'CẬP NHẬT THÔNG TIN' : 'XÁC NHẬN THÊM RẠP'}
                    </button>
                    {editingId && (
                        <button type="button" onClick={handleCancel} className="bg-zinc-700 px-6 rounded-xl hover:bg-zinc-600 transition-colors text-xs font-bold">
                            HỦY
                        </button>
                    )}
                </div>
            </form>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {cinemas.map(c => (
                    <div key={c.id} className="bg-zinc-900 border border-zinc-800 rounded-[28px] overflow-hidden group hover:border-blue-500/50 transition-all shadow-xl">
                        <div className="h-40 bg-zinc-800 relative overflow-hidden">
                            {c.image ? (
                                <img src={c.image} alt={c.name} className="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500" />
                            ) : (
                                <div className="flex items-center justify-center h-full text-zinc-600"><ImageIcon size={48} /></div>
                            )}
                            <div className="absolute top-4 left-4 bg-black/60 backdrop-blur-md px-3 py-1 rounded-full text-[10px] font-bold">
                                ID: #{c.id}
                            </div>
                        </div>

                        <div className="p-5">
                            <h3 className="font-black text-xl mb-3 text-white truncate uppercase">{c.name}</h3>
                            <div className="space-y-2 mb-5">
                                <div className="flex items-center gap-2 text-zinc-400 text-sm">
                                    <Phone size={14} className="text-blue-500" />
                                    <span>{c.phoneNumber || 'N/A'}</span>
                                </div>
                                <div className="flex items-start gap-2 text-zinc-400 text-sm">
                                    <MapPin size={14} className="text-red-500 mt-1 shrink-0" />
                                    <span className="line-clamp-2">{c.address || 'Chưa cập nhật'}</span>
                                </div>
                            </div>

                            <div className="flex gap-2 pt-4 border-t border-zinc-800">
                                <button onClick={() => {
                                    setEditingId(c.id); 
                                    // FIX 3: Luôn dùng || '' để phòng trường hợp dữ liệu từ API bị null/undefined
                                    setForm({
                                        name: c.name || '', 
                                        address: c.address || '', 
                                        phoneNumber: c.phoneNumber || '', 
                                        image: c.image || ''
                                    });
                                }} className="flex-1 flex items-center justify-center gap-2 py-2 bg-zinc-800 text-amber-500 hover:bg-amber-500 hover:text-white rounded-xl transition-all font-bold text-xs">
                                    <Edit2 size={14} /> SỬA
                                </button>
                                <button onClick={() => handleDelete(c.id)} 
                                    className="flex-1 flex items-center justify-center gap-2 py-2 bg-zinc-800 text-red-500 hover:bg-red-500 hover:text-white rounded-xl transition-all font-bold text-xs">
                                    <Trash2 size={14} /> XÓA
                                </button>
                            </div>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default CinemaManagement;