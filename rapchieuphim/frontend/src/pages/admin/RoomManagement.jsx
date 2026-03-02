import React, { useEffect, useState } from 'react';
import axios from '../../api/axiosClient';

const RoomManagement = () => {
    const [rooms, setRooms] = useState([]);
    const [cinemas, setCinemas] = useState([]);
    const [editingId, setEditingId] = useState(null);
    const [form, setForm] = useState({ name: '', screen: '2D/3D', cinema_id: '' });
    const [loading, setLoading] = useState(true);

    const fetchData = async () => {
        try {
            setLoading(true);
            const [roomsData, cinemasData] = await Promise.all([
                axios.get('/rooms'),
                axios.get('/cinemas')
            ]);
            setRooms(Array.isArray(roomsData) ? roomsData : []);
            setCinemas(Array.isArray(cinemasData) ? cinemasData : []);
        } catch (err) {
            console.error('Lỗi lấy dữ liệu:', err);
            setRooms([]);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => { fetchData(); }, []);

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!form.cinema_id) {
            alert("Vui lòng chọn một rạp!");
            return;
        }

        const payload = {
            name: form.name,
            screen: form.screen,
            cinema: { id: parseInt(form.cinema_id) } 
        };

        try {
            if (editingId) {
                await axios.put(`/rooms/${editingId}`, payload);
                alert('Cập nhật phòng chiếu thành công!');
            } else {
                await axios.post('/rooms', payload);
                alert('Thêm phòng chiếu mới thành công!');
            }
            resetForm();
            fetchData();
        } catch (err) {
            alert(err); 
        }
    };

    const resetForm = () => {
        setForm({ name: '', screen: '2D/3D', cinema_id: '' });
        setEditingId(null);
    };

    const handleEdit = (room) => {
        setEditingId(room.id);
        setForm({ 
            name: room.name, 
            screen: room.screen, 
            cinema_id: room.cinema ? room.cinema.id : '' 
        });
        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    const deleteRoom = async (id) => {
        if (window.confirm('Bạn có chắc chắn muốn xóa phòng này?')) {
            try {
                await axios.delete(`/rooms/${id}`);
                fetchData();
            } catch (err) {
                alert("Không thể xóa: " + err);
            }
        }
    };

    const getCinemaDisplayName = (room) => {
        if (room.cinema && room.cinema.name) return room.cinema.name;
        const found = cinemas.find(c => c.id === (room.cinema?.id || room.cinema_id));
        return found ? found.name : 'N/A';
    };

    return (
        <div className="p-6 bg-transparent text-white min-h-screen">
            <h1 className="text-2xl font-black mb-8 italic tracking-tighter uppercase underline decoration-blue-500 underline-offset-8">
                Quản Lý Phòng Chiếu
            </h1>

            <div className="bg-zinc-900/80 border border-zinc-800 p-8 rounded-4xl mb-10 shadow-2xl backdrop-blur-md">
                <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-4 gap-6 items-end">
                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Tên phòng</label>
                        <input type="text" placeholder="Ví dụ: Phòng 01" 
                            className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm outline-none focus:border-blue-500 transition-all"
                            value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
                    </div>

                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Màn hình</label>
                        <select className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm outline-none focus:border-blue-500 cursor-pointer"
                            value={form.screen} onChange={(e) => setForm({ ...form, screen: e.target.value })}>
                            <option value="2D/3D">2D/3D Standard</option>
                            <option value="IMAX">IMAX</option>
                            <option value="4DX">4DX</option>
                        </select>
                    </div>

                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Thuộc Rạp</label>
                        <select className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm outline-none focus:border-blue-500 text-blue-400 cursor-pointer"
                            value={form.cinema_id} onChange={(e) => setForm({ ...form, cinema_id: e.target.value })} required>
                            <option value="">-- Chọn Rạp --</option>
                            {cinemas.map(c => (
                                <option key={c.id} value={c.id} className="text-white">{c.name}</option>
                            ))}
                        </select>
                    </div>

                    <div className="flex gap-2">
                        {/* Đã sửa h-[46px] thành h-11.5 */}
                        <button type="submit" className={`flex-1 ${editingId ? 'bg-amber-600 hover:bg-amber-500' : 'bg-blue-600 hover:bg-blue-500'} text-white font-black rounded-2xl py-3 text-[11px] h-11.5 hover:scale-105 transition-all shadow-lg`}>
                            {editingId ? 'CẬP NHẬT' : 'THÊM MỚI'}
                        </button>
                        {editingId && (
                            <button type="button" onClick={resetForm} className="bg-zinc-700 hover:bg-zinc-600 text-white font-black rounded-2xl py-3 px-4 text-[11px] h-11.5">HỦY</button>
                        )}
                    </div>
                </form>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {loading ? (
                    <p className="col-span-full text-center text-zinc-500 italic">Đang tải dữ liệu...</p>
                ) : (
                    rooms.map((room) => (
                        <div key={room.id} className="bg-zinc-900/50 border border-zinc-800 p-6 rounded-4xl group relative overflow-hidden hover:border-zinc-600 transition-all">
                            <div className="absolute top-0 right-0 p-4 opacity-10 group-hover:opacity-20 transition-opacity">
                                <span className="text-6xl font-black italic">#{room.id}</span>
                            </div>
                            
                            <h3 className="text-xl font-black text-white uppercase tracking-tight">{room.name}</h3>
                            <div className="flex flex-col gap-1 mt-2 mb-4">
                                <div className="flex items-center gap-2">
                                    <span className="text-[9px] bg-blue-500 text-white px-2 py-0.5 rounded-full font-black italic tracking-wider">{room.screen}</span>
                                </div>
                                <span className="text-[11px] text-blue-400 font-bold uppercase tracking-widest mt-1">
                                    Rạp: {getCinemaDisplayName(room)}
                                </span>
                            </div>
                            
                            <div className="flex gap-4 border-t border-zinc-800/50 pt-4 mt-4 relative z-10">
                                <button onClick={() => handleEdit(room)} className="flex-1 text-[10px] font-black text-blue-400 hover:bg-blue-500/10 py-2 rounded-xl border border-transparent hover:border-blue-500/20 uppercase transition-all">Sửa</button>
                                <button onClick={() => deleteRoom(room.id)} className="flex-1 text-[10px] font-black text-zinc-600 hover:text-red-500 py-2 rounded-xl border border-transparent hover:border-red-500/20 uppercase transition-all">Xóa</button>
                            </div>
                        </div>
                    ))
                )}
                {!loading && rooms.length === 0 && (
                    <p className="col-span-full text-center text-zinc-600 italic">Chưa có phòng chiếu nào được tạo.</p>
                )}
            </div>
        </div>
    );
};

export default RoomManagement;