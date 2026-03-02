import React, { useEffect, useState, useCallback } from 'react';
import axios from 'axios';

const ShowtimeManagement = () => {
    const [movies, setMovies] = useState([]);
    const [showtimes, setShowtimes] = useState([]);
    const [rooms, setRooms] = useState([]);
    const [editingId, setEditingId] = useState(null);

    const [form, setForm] = useState({
        movieId: '',
        roomId: '',
        date: '',
        startTime: '',
        endTime: '',
        soldOut: false
    });

    const API_BASE = "http://localhost:8080/api/show_times";

    // Lấy danh sách lịch chiếu
    const fetchShowtimes = useCallback(async () => {
        try {
            const res = await axios.get(API_BASE);
            // Spring Boot Pageable trả về trong .content
            setShowtimes(res.data.content || res.data || []);
        } catch (err) {
            console.error('Lỗi lấy lịch chiếu:', err);
        }
    }, []);

    // Tải dữ liệu ban đầu (Phim & Phòng)
    useEffect(() => {
        const loadInitialData = async () => {
            try {
                const [moviesRes, roomsRes] = await Promise.all([
                    axios.get('http://localhost:8080/api/movies'),
                    axios.get('http://localhost:8080/api/rooms')
                ]);
                setMovies(moviesRes.data.content || moviesRes.data || []);
                setRooms(roomsRes.data.content || roomsRes.data || []);
                fetchShowtimes();
            } catch (err) {
                console.error('Lỗi khi tải dữ liệu hệ thống:', err);
            }
        };
        loadInitialData();
    }, [fetchShowtimes]);

    // Hàm bổ trợ để hiển thị Tên khi Backend chỉ trả về ID
    const getMovieName = (st) => {
        if (st.movie?.name) return st.movie.name;
        const movie = movies.find(m => m.id === Number(st.movieId));
        return movie ? movie.name : "N/A";
    };

    const getRoomName = (st) => {
        

        if (st.room?.name) return st.room.name;
        const room = rooms.find(r => r.id === Number(st.roomId));
        return room ? room.name : "Chưa xếp";
    };

    const handleEdit = (st) => {
        setEditingId(st.id);
        setForm({
            movieId: st.movie?.id || st.movieId || '',
            roomId: st.room?.id || st.roomId || '',
            date: st.date ? st.date.split('T')[0] : '',
            startTime: st.startTime ? st.startTime.substring(0, 5) : '',
            endTime: st.endTime ? st.endTime.substring(0, 5) : '',
            soldOut: st.soldOut || false
        });
        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            // Chuẩn hóa format gửi lên Backend
            const payload = {
                id: editingId ? Number(editingId) : null,
                date: `${form.date}T00:00:00`, 
                startTime: form.startTime.length === 5 ? `${form.startTime}:00` : form.startTime,
                endTime: form.endTime.length === 5 ? `${form.endTime}:00` : form.endTime,
                soldOut: Boolean(form.soldOut),
                isDelete: false,
                movieId: Number(form.movieId),
                roomId: Number(form.roomId)
            };

            if (editingId) {
                await axios.put(`${API_BASE}/admin/${editingId}`, payload);
                alert('Cập nhật thành công!');
            } else {
                await axios.post(`${API_BASE}/admin/save`, payload);
                alert('Thêm thành công!');
            }

            // Reset form và load lại danh sách
            setEditingId(null);
            setForm({ movieId: '', roomId: '', date: '', startTime: '', endTime: '', soldOut: false });
            fetchShowtimes();
        } catch (error) {
            const errorMsg = error.response?.data?.details 
                ? JSON.stringify(error.response.data.details) 
                : (error.response?.data?.message || "Lỗi hệ thống");
            alert('LỖI: ' + errorMsg);
        }
    };

    const deleteShowtime = async (id) => {
        if (window.confirm('Bạn có chắc muốn xóa lịch chiếu này?')) {
            try {
                await axios.delete(`${API_BASE}/admin/${id}`);
                fetchShowtimes();
            } catch (err) {
                console.error('Lỗi khi xóa:', err);
                alert('Lỗi khi xóa!');
            }
        }
    };

    return (
        <div className="p-6 bg-transparent text-white min-h-screen">
            <h1 className="text-2xl font-black mb-8 italic tracking-tighter uppercase text-blue-500">
                 <span className="text-zinc-500">Quản lý lịch chiếu</span>
            </h1>

            <div className="bg-zinc-900/80 border border-zinc-800 p-8 rounded-4xl mb-10 shadow-2xl backdrop-blur-md">
                <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-6 gap-6 items-end">
                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Chọn phim</label>
                        <select className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm outline-none focus:border-blue-500"
                            value={form.movieId} onChange={(e) => setForm({ ...form, movieId: e.target.value })} required>
                            <option value="">-- Chọn phim --</option>
                            {movies.map(m => <option key={m.id} value={m.id}>{m.name}</option>)}
                        </select>
                    </div>

                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Phòng chiếu</label>
                        <select className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm outline-none focus:border-blue-500"
                            value={form.roomId} onChange={(e) => setForm({ ...form, roomId: e.target.value })} required>
                            <option value="">-- Chọn phòng --</option>
                            {rooms.map(r => <option key={r.id} value={r.id}>{r.name}</option>)}
                        </select>
                    </div>

                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Ngày chiếu</label>
                        <input type="date" className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm outline-none focus:border-blue-500"
                            value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} required />
                    </div>

                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Bắt đầu</label>
                        <input type="time" className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm text-blue-400 outline-none focus:border-blue-500"
                            value={form.startTime} onChange={(e) => setForm({ ...form, startTime: e.target.value })} required />
                    </div>

                    <div className="flex flex-col gap-2">
                        <label className="text-[10px] font-bold text-zinc-400 uppercase ml-1">Kết thúc</label>
                        <input type="time" className="bg-zinc-800 border border-zinc-700 p-3 rounded-2xl text-sm text-zinc-400 outline-none focus:border-blue-500"
                            value={form.endTime} onChange={(e) => setForm({ ...form, endTime: e.target.value })} required />
                    </div>

                    <div className="flex gap-2">
                        <button type="submit" className={`flex-1 ${editingId ? 'bg-amber-600 hover:bg-amber-500' : 'bg-blue-600 hover:bg-blue-500'} text-white font-black rounded-2xl py-3 px-4 transition-all text-sm h-11.5`}>
                            {editingId ? 'CẬP NHẬT' : 'LƯU SUẤT'}
                        </button>
                    </div>
                </form>
            </div>

            <div className="bg-zinc-900/50 border border-zinc-800 rounded-4xl overflow-hidden shadow-2xl">
                <table className="w-full text-left">
                    <thead>
                        <tr className="bg-zinc-800/30 text-zinc-500 text-[10px] font-black uppercase tracking-widest border-b border-zinc-800">
                            <th className="p-6">Phim / Phòng</th>
                            <th className="p-6 text-center">Ngày chiếu</th>
                            <th className="p-6 text-center">Khung giờ</th>
                            <th className="p-6 text-center">Trạng thái</th>
                            <th className="p-6 text-right">Hành động</th>
                        </tr>
                    </thead>
                    <tbody className="divide-y divide-zinc-800/50">
                        {showtimes.map((st) => (
                            <tr key={st.id} className="hover:bg-zinc-800/40 transition-colors">
                                <td className="p-6">
                                    <div className="font-bold text-zinc-100 uppercase">{getMovieName(st)}</div>
                                    <div className="text-[10px] text-blue-500 font-bold mt-1 uppercase">Phòng: {getRoomName(st)}</div>
                                </td>
                                <td className="p-6 text-center text-zinc-400 text-sm">
                                    {st.date ? st.date.split('T')[0] : '---'}
                                </td>
                                <td className="p-6 text-center">
                                    <div className="inline-flex items-center gap-2 bg-zinc-950 px-3 py-1.5 rounded-xl border border-zinc-800">
                                        <span className="text-blue-500 font-mono font-bold text-sm">{st.startTime?.substring(0, 5)}</span>
                                        <span className="text-zinc-700 text-xs">→</span>
                                        <span className="text-zinc-500 font-mono text-sm">{st.endTime?.substring(0, 5)}</span>
                                    </div>
                                </td>
                                <td className="p-6 text-center">
                                    <span className={`text-[9px] font-black px-3 py-1 rounded-lg ${st.soldOut ? 'bg-red-500/10 text-red-500' : 'bg-emerald-500/10 text-emerald-500'}`}>
                                        {st.soldOut ? 'HẾT VÉ' : 'ĐANG BÁN'}
                                    </span>
                                </td>
                                <td className="p-6 text-right space-x-2">
                                    <button onClick={() => handleEdit(st)} className="text-[10px] font-black text-blue-400 hover:text-blue-300 px-3 py-2 transition-all">SỬA</button>
                                    <button onClick={() => deleteShowtime(st.id)} className="text-[10px] font-black text-zinc-600 hover:text-red-500 px-3 py-2 transition-all">XÓA</button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default ShowtimeManagement;