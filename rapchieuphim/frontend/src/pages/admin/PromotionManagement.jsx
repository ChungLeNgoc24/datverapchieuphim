import React, { useState, useEffect, useRef, useCallback } from 'react';
import axios from 'axios';
import { Plus, Edit2, Trash2, Loader2, X, Save, Clock, MapPin, Upload, Link as LinkIcon } from 'lucide-react';

const PromotionManagement = () => {
    const [promotions, setPromotions] = useState([]);
    const [loading, setLoading] = useState(true);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const fileInputRef = useRef(null);

    // State cho Form
    const [formData, setFormData] = useState({
        name: '',
        title: '',
        content: '',
        description: '',
        conditionPromotion: '',
        image: '',
        location: '',
        startDate: '',
        endDate: ''
    });

    const API_URL = "http://localhost:8080/api/promotions";
    const token = localStorage.getItem('token');

    // --- HÀM FIX HIỂN THỊ THỜI GIAN ---
    const formatTimeDisplay = (timeStr) => {
        if (!timeStr) return "Chưa cập nhật";
        const parts = timeStr.split(' đến ');
        const formattedParts = parts.map(date => {
            if (date.match(/^\d{4}-\d{2}-\d{2}$/)) {
                const [y, m, d] = date.split('-');
                return `${d}/${m}/${y}`;
            }
            return date;
        });
        return formattedParts.join(' - ');
    };

    // --- HÀM XỬ LÝ UP ẢNH TỪ THIẾT BỊ ---
    const handleFileUpload = (e) => {
        const file = e.target.files[0];
        if (file) {
            if (file.size > 2 * 1024 * 1024) { // Giới hạn 2MB
                alert("File quá lớn! Vui lòng chọn ảnh dưới 2MB.");
                return;
            }
            const reader = new FileReader();
            reader.onloadend = () => {
                setFormData({ ...formData, image: reader.result }); // Chuyển ảnh thành chuỗi Base64
            };
            reader.readAsDataURL(file);
        }
    };

    // --- FETCH DATA ---
    const fetchPromotions = useCallback(async () => {
        try {
            const response = await axios.get(API_URL);
            setPromotions(response.data);
        } catch (err) {
            console.error("Lỗi tải dữ liệu", err);
        } finally {
            setLoading(false);
        }
    }, [API_URL]);

    useEffect(() => {
        fetchPromotions();
    }, [fetchPromotions]);

    const handleOpenAdd = () => {
        setEditingId(null);
        setFormData({ name: '', title: '', content: '', description: '', conditionPromotion: '', image: '', location: '', startDate: '', endDate: '' });
        setIsModalOpen(true);
    };

    const handleOpenEdit = (promo) => {
        setEditingId(promo.id);
        const dates = promo.time ? promo.time.split(' đến ') : ['', ''];
        setFormData({ 
            ...promo, 
            startDate: dates[0] || '', 
            endDate: dates[1] || '' 
        });
        setIsModalOpen(true);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const config = { headers: { Authorization: `Bearer ${token}` } };
            const submissionData = {
                ...formData,
                time: `${formData.startDate} đến ${formData.endDate}`
            };

            if (editingId) {
                await axios.put(`${API_URL}/${editingId}`, submissionData, config);
                alert("Cập nhật thành công!");
            } else {
                await axios.post(API_URL, submissionData, config);
                alert("Thêm mới thành công!");
            }
            setIsModalOpen(false);
            fetchPromotions();
        } catch (err) {
            alert("Lỗi: " + (err.response?.data?.message || "Không thể lưu. Kiểm tra quyền Admin."));
        }
    };

    const handleDelete = async (id) => {
        if (window.confirm("Xác nhận xóa khuyến mãi này?")) {
            try {
                await axios.delete(`${API_URL}/${id}`, {
                    headers: { Authorization: `Bearer ${token}` }
                });
                fetchPromotions();
            } catch (error) {
                // FIX: Sử dụng error thay vì err để thống nhất và xử lý logic catch
                console.error("Xóa thất bại", error);
                alert("Xóa thất bại!");
            }
        }
    };

    if (loading) return (
        <div className="flex justify-center items-center h-screen bg-black text-blue-500 font-bold">
            <Loader2 className="animate-spin w-10 h-10 mr-2" /> ĐANG TẢI...
        </div>
    );

    return (
        <div className="space-y-6 bg-black p-6 min-h-screen text-white font-sans">
            {/* Header */}
            <div className="flex justify-between items-center border-b border-zinc-800 pb-6">
                <div>
                    <h2 className="text-3xl font-black uppercase italic tracking-tighter">
                        Quản Lý <span className="text-blue-500">Khuyến Mãi</span>
                    </h2>
                    <p className="text-zinc-500 text-xs mt-1 uppercase tracking-widest font-bold">Hệ thống quản trị rạp chiếu phim</p>
                </div>
                <button onClick={handleOpenAdd} className="bg-blue-600 hover:bg-blue-700 px-6 py-3 rounded-xl font-black flex items-center gap-2 transition-all transform active:scale-95 shadow-lg shadow-blue-500/30">
                    <Plus className="w-5 h-5" /> THÊM MỚI
                </button>
            </div>

            {/* Grid Danh sách */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {promotions.map((promo) => (
                    <div key={promo.id} className="bg-zinc-900 border border-zinc-800 rounded-3xl overflow-hidden flex flex-col group hover:border-blue-500/50 transition-all duration-500 shadow-2xl">
                        <div className="h-48 bg-zinc-800 relative overflow-hidden">
                            <img 
                                src={promo.image || 'https://via.placeholder.com/400x220?text=Cinema+Promotion'} 
                                alt="" 
                                className="w-full h-full object-cover opacity-70 group-hover:scale-110 transition-transform duration-700"
                                onError={(e) => { e.target.src = 'https://via.placeholder.com/400x220?text=Image+Error'; }}
                            />
                            {/* FIX: bg-gradient-to-t -> bg-linear-to-t */}
                            <div className="absolute inset-0 bg-linear-to-t from-zinc-900 via-transparent to-transparent" />
                            <span className="absolute top-4 left-4 bg-blue-600 px-4 py-1.5 rounded-full text-[10px] font-black uppercase tracking-widest shadow-xl">
                                {promo.name}
                            </span>
                        </div>

                        <div className="p-6 flex-1 flex flex-col">
                            <h3 className="font-bold text-xl mb-3 uppercase leading-tight group-hover:text-blue-400 transition-colors italic">
                                {promo.title}
                            </h3>
                            
                            <div className="space-y-3 mb-6 text-zinc-400">
                                <div className="flex items-center gap-3 text-sm">
                                    <MapPin className="w-4 h-4 text-blue-500" /> 
                                    <span className="font-medium">{promo.location || "Tất cả các rạp"}</span>
                                </div>
                                <div className="flex items-center gap-3 text-sm">
                                    <Clock className="w-4 h-4 text-blue-500" /> 
                                    <span className="font-bold text-zinc-300">
                                        {formatTimeDisplay(promo.time)}
                                    </span>
                                </div>
                            </div>

                            <div className="mt-auto flex gap-3">
                                <button onClick={() => handleOpenEdit(promo)} className="flex-1 bg-white hover:bg-zinc-200 text-black py-3 rounded-xl font-black text-xs flex items-center justify-center gap-2 transition-colors uppercase">
                                    <Edit2 className="w-3.5 h-3.5" /> Sửa
                                </button>
                                <button onClick={() => handleDelete(promo.id)} className="px-4 bg-red-500/10 hover:bg-red-500 text-red-500 hover:text-white rounded-xl transition-all border border-red-500/20">
                                    <Trash2 className="w-5 h-5" />
                                </button>
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            {/* Modal Form */}
            {isModalOpen && (
                <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/90 backdrop-blur-md animate-in fade-in duration-300">
                    {/* FIX: rounded-[2rem] -> rounded-4xl */}
                    <div className="bg-zinc-900 border border-zinc-800 w-full max-w-2xl rounded-4xl overflow-hidden shadow-[0_0_50px_-12px_rgba(59,130,246,0.5)] max-h-[90vh] overflow-y-auto">
                        <div className="p-8 border-b border-zinc-800 flex justify-between items-center bg-zinc-900/50 sticky top-0 z-10 backdrop-blur-md">
                            <h3 className="text-2xl font-black uppercase italic tracking-widest">
                                {editingId ? 'Cập Nhật' : 'Tạo Mới'} <span className="text-blue-500">Khuyến Mãi</span>
                            </h3>
                            <button onClick={() => setIsModalOpen(false)} className="p-2 hover:bg-zinc-800 rounded-full text-zinc-500 hover:text-white transition-colors">
                                <X className="w-6 h-6" />
                            </button>
                        </div>

                        <form onSubmit={handleSubmit} className="p-8 grid grid-cols-2 gap-5">
                            <div className="col-span-2 md:col-span-1 space-y-2">
                                <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Mã chương trình</label>
                                <input required className="w-full bg-zinc-950 border border-zinc-800 rounded-2xl p-4 text-sm focus:outline-none focus:border-blue-500 transition-all" value={formData.name} onChange={(e) => setFormData({...formData, name: e.target.value})} placeholder="VD: KM_NEWYEAR" />
                            </div>
                            <div className="col-span-2 md:col-span-1 space-y-2">
                                <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Tiêu đề khuyến mãi</label>
                                <input required className="w-full bg-zinc-950 border border-zinc-800 rounded-2xl p-4 text-sm focus:outline-none focus:border-blue-500 transition-all" value={formData.title} onChange={(e) => setFormData({...formData, title: e.target.value})} placeholder="VD: Giảm 50% vé xem phim" />
                            </div>

                            <div className="col-span-2 md:col-span-1 space-y-2">
                                <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Ngày bắt đầu</label>
                                {/* FIX: [color-scheme:dark] -> scheme-dark */}
                                <input required type="date" className="w-full bg-zinc-950 border border-zinc-800 rounded-2xl p-4 text-sm focus:outline-none focus:border-blue-500 scheme-dark" value={formData.startDate} onChange={(e) => setFormData({...formData, startDate: e.target.value})} />
                            </div>
                            <div className="col-span-2 md:col-span-1 space-y-2">
                                <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Ngày kết thúc</label>
                                {/* FIX: [color-scheme:dark] -> scheme-dark */}
                                <input required type="date" min={formData.startDate} className="w-full bg-zinc-950 border border-zinc-800 rounded-2xl p-4 text-sm focus:outline-none focus:border-blue-500 scheme-dark" value={formData.endDate} onChange={(e) => setFormData({...formData, endDate: e.target.value})} />
                            </div>

                            <div className="col-span-2 space-y-4 bg-zinc-950/50 p-6 rounded-3xl border border-zinc-800/50">
                                <div className="flex items-center justify-between mb-2">
                                    <label className="text-[10px] font-black text-blue-500 uppercase tracking-widest ml-1">Hình ảnh chương trình</label>
                                    <span className="text-[9px] text-zinc-500 italic">Chọn 1 trong 2 cách bên dưới</span>
                                </div>

                                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                    <div className="space-y-2">
                                        <div className="flex items-center gap-2 text-[10px] text-zinc-400 font-bold uppercase mb-1">
                                            <LinkIcon className="w-3 h-3" /> Cách 1: Dán Link ảnh
                                        </div>
                                        <input 
                                            className="w-full bg-zinc-900 border border-zinc-800 rounded-xl p-3 text-xs focus:outline-none focus:border-blue-500 transition-all" 
                                            value={formData.image.startsWith('data:') ? '' : formData.image} 
                                            onChange={(e) => setFormData({...formData, image: e.target.value})} 
                                            placeholder="https://example.com/image.jpg" 
                                        />
                                    </div>

                                    <div className="space-y-2">
                                        <div className="flex items-center gap-2 text-[10px] text-zinc-400 font-bold uppercase mb-1">
                                            <Upload className="w-3 h-3" /> Cách 2: Tải lên từ máy
                                        </div>
                                        <input 
                                            type="file" 
                                            ref={fileInputRef}
                                            onChange={handleFileUpload}
                                            accept="image/*"
                                            className="hidden" 
                                        />
                                        <button 
                                            type="button"
                                            onClick={() => fileInputRef.current.click()}
                                            className="w-full bg-zinc-800 hover:bg-zinc-700 border border-zinc-700 py-3 rounded-xl text-xs font-bold transition-all flex items-center justify-center gap-2"
                                        >
                                            <Upload className="w-4 h-4" /> CHỌN FILE ẢNH
                                        </button>
                                    </div>
                                </div>

                                {formData.image && (
                                    <div className="mt-4 relative group w-full h-40 bg-black rounded-2xl overflow-hidden border border-zinc-800">
                                        <img src={formData.image} className="w-full h-full object-contain" alt="Preview" />
                                        <button 
                                            type="button"
                                            onClick={() => setFormData({...formData, image: ''})}
                                            className="absolute top-2 right-2 bg-red-600 p-1.5 rounded-full hover:scale-110 transition-transform"
                                        >
                                            <X className="w-4 h-4" />
                                        </button>
                                    </div>
                                )}
                            </div>

                            <div className="col-span-2 space-y-2">
                                <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Địa điểm áp dụng</label>
                                <input className="w-full bg-zinc-950 border border-zinc-800 rounded-2xl p-4 text-sm focus:outline-none focus:border-blue-500 transition-all" value={formData.location} onChange={(e) => setFormData({...formData, location: e.target.value})} placeholder="VD: Toàn quốc hoặc chi nhánh cụ thể" />
                            </div>

                            <div className="col-span-2 space-y-2">
                                <label className="text-[10px] font-black text-zinc-500 uppercase tracking-widest ml-1">Điều kiện áp dụng</label>
                                <textarea className="w-full bg-zinc-950 border border-zinc-800 rounded-2xl p-4 text-sm focus:outline-none focus:border-blue-500 h-24 resize-none" value={formData.conditionPromotion} onChange={(e) => setFormData({...formData, conditionPromotion: e.target.value})} placeholder="Nhập các điều kiện đi kèm..." />
                            </div>

                            <div className="col-span-2 mt-6 flex gap-4">
                                {/* FIX: flex-[2] -> flex-2 */}
                                <button type="submit" className="flex-2 bg-blue-600 hover:bg-blue-700 py-5 rounded-2xl font-black uppercase text-sm flex items-center justify-center gap-3 shadow-lg shadow-blue-500/20 transition-all active:scale-95">
                                    <Save className="w-5 h-5" /> LƯU THÔNG TIN
                                </button>
                                <button type="button" onClick={() => setIsModalOpen(false)} className="flex-1 bg-zinc-800 hover:bg-zinc-700 rounded-2xl font-black text-sm uppercase transition-all">
                                    HỦY
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default PromotionManagement;