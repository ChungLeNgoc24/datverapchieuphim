import React, { useEffect, useState, useCallback } from 'react';
import axios from '../../api/axiosClient';

const MovieManagement = () => {
  const [movies, setMovies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [activeTrailer, setActiveTrailer] = useState(null);
  
  // State xem chi tiết phim
  const [viewingMovie, setViewingMovie] = useState(null);

  // --- THÊM STATE TÌM KIẾM ---
  const [searchTerm, setSearchTerm] = useState('');

  const [formData, setFormData] = useState({
    name: '',
    image: '',
    language: 'Tiếng Việt',
    description: '',
    status: 'Đang chiếu',
    timeAmount: '',
    trailer: '',
    startDay: '',
    movieStudio: '', 
    movieTypes: '',  
    directors: '',   
    actors: ''       
  });

  const getEmbedUrl = (url) => {
    if (!url) return "";
    if (url.includes("embed")) return url;
    const regExp = /^.*(youtu.be\/|v\/|u\/\w\/|embed\/|watch\?v=|&v=)([^#&?]*).*/;
    const match = url.match(regExp);
    return (match && match[2].length === 11) 
      ? `https://www.youtube.com/embed/${match[2]}`
      : url;
  };

  const fetchMovies = useCallback(async () => {
    try {
      setLoading(true);
      const response = await axios.get('/movies/admin/list');
      setMovies(Array.isArray(response) ? response : response.data || []);
    } catch (err) {
      console.error('Lỗi lấy dữ liệu:', err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchMovies();
  }, [fetchMovies]);

  // --- THÊM LOGIC LỌC PHIM ---
  const filteredMovies = movies.filter(movie => 
    movie.name.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const handleDelete = async (id) => {
    if (window.confirm("Bạn có chắc muốn xóa phim này?")) {
      try {
        await axios.delete(`/movies/admin/${id}`);
        fetchMovies();
      } catch (err) {
        console.error(err);
        alert('Lỗi khi xóa!');
      }
    }
  };

  const handleEditClick = (movie) => {
    setEditingId(movie.id);
    setFormData({
      name: movie.name || '',
      image: movie.image || '',
      language: movie.language || 'Tiếng Việt',
      description: movie.description || '',
      status: movie.status || 'Đang chiếu',
      timeAmount: movie.timeAmount || '',
      trailer: movie.trailer || '',
      startDay: movie.startDay ? movie.startDay.substring(0, 16) : '',
      movieStudio: movie.movieStudio?.name || '',
      movieTypes: movie.movieTypes?.map(t => t.name).join(', ') || '',
      directors: movie.directors?.map(d => d.name).join(', ') || '',
      actors: movie.actors?.map(a => a.name).join(', ') || ''
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const processInput = (str) => str ? str.split(',').map(s => s.trim()).filter(s => s !== "") : [];

    const finalPayload = {
      ...formData,
      startDay: formData.startDay ? (formData.startDay.length === 16 ? `${formData.startDay}:00` : formData.startDay) : null,
      timeAmount: Number(formData.timeAmount),
      typeIds: [1], 
      directorIds: [],
      actorIds: [],
      movieStudioName: formData.movieStudio,
      typeNames: processInput(formData.movieTypes),
      directorNames: processInput(formData.directors),
      actorNames: processInput(formData.actors)
    };

    try {
      if (editingId) {
        await axios.put(`/movies/admin/update/${editingId}`, finalPayload);
      } else {
        await axios.post('/movies/admin/save', finalPayload);
      }
      alert("Thành công!");
      handleCloseModal();
      fetchMovies();
    } catch (err) {
      alert('Thất bại: ' + (err.response?.data?.message || "Lỗi hệ thống"));
    }
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setEditingId(null);
    setFormData({ 
      name: '', image: '', language: 'Tiếng Việt', description: '', 
      status: 'Đang chiếu', timeAmount: '', trailer: '', startDay: '',
      movieStudio: '', movieTypes: '', directors: '', actors: ''
    });
  };

  return (
    <div className="p-6 bg-zinc-900/50 rounded-xl border border-zinc-800 text-white relative font-sans">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-2xl font-black text-blue-500 tracking-tight uppercase">Danh Sách Phim</h1>
        
        {/* --- THÊM CỤM TÌM KIẾM Ở ĐÂY --- */}
        <div className="flex items-center gap-3">
          <div className="relative">
            <input 
              type="text"
              placeholder="Tìm kiếm phim..."
              className="bg-zinc-800 border border-zinc-700 px-4 py-2 rounded-lg text-sm focus:outline-none focus:border-blue-500 w-64 transition-all"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
          </div>
          <button 
            onClick={() => { setEditingId(null); setIsModalOpen(true); }}
            className="bg-blue-600 hover:bg-blue-700 px-5 py-2.5 rounded-lg font-bold text-sm transition-all shadow-lg shadow-blue-900/20 whitespace-nowrap"
          >
            + THÊM PHIM MỚI
          </button>
        </div>
      </div>

      {/* MODAL THÊM/SỬA PHIM */}
      {isModalOpen && (
        <div className="fixed inset-0 bg-black/80 backdrop-blur-md flex items-center justify-center z-50 p-4 text-zinc-300">
          <div className="bg-zinc-900 border border-zinc-800 p-8 rounded-2xl w-full max-w-4xl shadow-2xl max-h-[90vh] overflow-y-auto">
            <h2 className="text-2xl font-bold mb-6 text-blue-400 border-b border-zinc-800 pb-4">
              {editingId ? "Cập Nhật Thông Tin Phim" : "Tạo Phim Mới"}
            </h2>
            
            <form onSubmit={handleSubmit} className="grid grid-cols-2 gap-x-6 gap-y-4">
              <div className="col-span-2">
                <label className="label-style">Tên phim</label>
                <input type="text" required className="input-style"
                  value={formData.name} onChange={(e) => setFormData({...formData, name: e.target.value})} />
              </div>
              <div>
                <label className="label-style">Thể loại (Cách nhau bằng dấu phẩy)</label>
                <input type="text" className="input-style" value={formData.movieTypes} onChange={(e) => setFormData({...formData, movieTypes: e.target.value})} placeholder="Hành động, Tâm lý..." />
              </div>
              <div>
                <label className="label-style">Hãng sản xuất</label>
                <input type="text" className="input-style" value={formData.movieStudio} onChange={(e) => setFormData({...formData, movieStudio: e.target.value})} placeholder="Marvel, DC..."/>
              </div>
              <div>
                <label className="label-style">Đạo diễn</label>
                <input type="text" className="input-style" value={formData.directors} onChange={(e) => setFormData({...formData, directors: e.target.value})} placeholder="Tên các đạo diễn..."/>
              </div>
              <div>
                <label className="label-style">Diễn viên</label>
                <input type="text" className="input-style" value={formData.actors} onChange={(e) => setFormData({...formData, actors: e.target.value})} placeholder="Tên các diễn viên..."/>
              </div>
              <div>
                <label className="label-style">Ngôn ngữ</label>
                <input type="text" className="input-style" value={formData.language} onChange={(e) => setFormData({...formData, language: e.target.value})} />
              </div>
              <div>
                <label className="label-style">Trạng thái</label>
                <select className="input-style" value={formData.status} onChange={(e) => setFormData({...formData, status: e.target.value})}>
                  <option value="Đang chiếu">Đang chiếu</option>
                  <option value="Sắp chiếu">Sắp chiếu</option>
                  <option value="Ngừng chiếu">Ngừng chiếu</option>
                </select>
              </div>
              <div>
                <label className="label-style">Thời lượng (phút)</label>
                <input type="number" className="input-style" value={formData.timeAmount} onChange={(e) => setFormData({...formData, timeAmount: e.target.value})} />
              </div>
              <div>
                <label className="label-style">Ngày khởi chiếu</label>
                <input type="datetime-local" className="input-style" value={formData.startDay} onChange={(e) => setFormData({...formData, startDay: e.target.value})} />
              </div>
              <div className="col-span-2">
                <label className="label-style">Link Poster</label>
                <input type="text" className="input-style" value={formData.image} onChange={(e) => setFormData({...formData, image: e.target.value})} />
              </div>
              <div className="col-span-2">
                <label className="label-style">Link Trailer</label>
                <input type="text" className="input-style" value={formData.trailer} onChange={(e) => setFormData({...formData, trailer: e.target.value})} />
              </div>
              <div className="col-span-2 text-white">
                <label className="label-style">Mô tả phim</label>
                <textarea rows="2" className="input-style resize-none" value={formData.description} onChange={(e) => setFormData({...formData, description: e.target.value})}></textarea>
              </div>
              <div className="col-span-2 flex gap-4 mt-4">
                <button type="button" onClick={handleCloseModal} className="flex-1 px-4 py-3 bg-zinc-800 rounded-xl font-bold transition-all hover:bg-zinc-700">Hủy</button>
                <button type="submit" className="flex-1 px-4 py-3 bg-blue-600 rounded-xl font-black transition-all hover:bg-blue-700">LƯU PHIM</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL CHI TIẾT PHIM ĐẦY ĐỦ THÔNG TIN */}
      {viewingMovie && (
        <div className="fixed inset-0 bg-black/95 backdrop-blur-md flex items-center justify-center z-50 p-4">
          <div className="bg-zinc-900 border border-zinc-800 rounded-3xl w-full max-w-5xl overflow-hidden shadow-2xl relative flex flex-col md:flex-row max-h-[90vh]">
            <button onClick={() => setViewingMovie(null)} className="absolute top-6 right-6 w-12 h-12 bg-zinc-800 rounded-full flex items-center justify-center hover:bg-red-600 transition-all z-20 shadow-xl">✕</button>
            
            {/* Ảnh Poster bên trái */}
            <div className="w-full md:w-2/5 relative">
                <img src={viewingMovie.image} className="w-full h-full object-cover" alt={viewingMovie.name} />
                <div className="absolute inset-0 bg-linear-180-to-t from-zinc-900 via-transparent to-transparent md:bg-linear-to-r"></div>
            </div>

            {/* Thông tin bên phải */}
            <div className="p-10 flex-1 overflow-y-auto">
                <span className={`px-3 py-1 text-[10px] font-black rounded uppercase border mb-4 inline-block ${
                    viewingMovie.status === 'Đang chiếu' ? 'text-green-500 border-green-500/20 bg-green-500/5' : 'text-amber-500 border-amber-500/20 bg-amber-500/5'
                }`}>
                    {viewingMovie.status}
                </span>
                
                <h3 className="text-4xl font-black text-white uppercase italic leading-tight mb-6">{viewingMovie.name}</h3>
                
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-6 mb-8">
                    <div>
                        <label className="text-[10px] uppercase text-zinc-500 font-bold tracking-widest block mb-1">Thể loại</label>
                        <p className="text-zinc-200 text-sm font-medium">{viewingMovie.movieTypes?.map(t => t.name).join(', ') || 'Chưa cập nhật'}</p>
                    </div>
                    <div>
                        <label className="text-[10px] uppercase text-zinc-500 font-bold tracking-widest block mb-1">Hãng phim</label>
                        <p className="text-zinc-200 text-sm font-medium">{viewingMovie.movieStudio?.name || 'Chưa cập nhật'}</p>
                    </div>
                    <div>
                        <label className="text-[10px] uppercase text-zinc-500 font-bold tracking-widest block mb-1">Đạo diễn</label>
                        <p className="text-zinc-200 text-sm font-medium">{viewingMovie.directors?.map(d => d.name).join(', ') || 'Chưa cập nhật'}</p>
                    </div>
                    <div>
                        <label className="text-[10px] uppercase text-zinc-500 font-bold tracking-widest block mb-1">Diễn viên</label>
                        <p className="text-zinc-200 text-sm font-medium">{viewingMovie.actors?.map(a => a.name).join(', ') || 'Chưa cập nhật'}</p>
                    </div>
                    <div>
                        <label className="text-[10px] uppercase text-zinc-500 font-bold tracking-widest block mb-1">Thời lượng & Ngôn ngữ</label>
                        <p className="text-zinc-200 text-sm font-medium">{viewingMovie.timeAmount} phút | {viewingMovie.language}</p>
                    </div>
                    <div>
                        <label className="text-[10px] uppercase text-zinc-500 font-bold tracking-widest block mb-1">Khởi chiếu</label>
                        <p className="text-zinc-200 text-sm font-medium">{new Date(viewingMovie.startDay).toLocaleString('vi-VN')}</p>
                    </div>
                </div>

                <div className="mb-8">
                    <label className="text-[10px] uppercase text-zinc-500 font-bold tracking-widest block mb-2">Mô tả nội dung</label>
                    <p className="text-zinc-400 text-sm leading-relaxed italic">{viewingMovie.description || "Không có mô tả cho phim này."}</p>
                </div>

                {viewingMovie.trailer && (
                   <button 
                    onClick={() => setActiveTrailer(getEmbedUrl(viewingMovie.trailer))}
                    className="w-full py-4 bg-white text-black font-black uppercase text-xs rounded-xl hover:bg-blue-500 hover:text-white transition-all tracking-widest shadow-xl"
                   >
                    Xem Trailer Phim
                   </button>
                )}
            </div>
          </div>
        </div>
      )}

      <style dangerouslySetInnerHTML={{ __html: `
        .input-style { width: 100%; background: #27272a; border: 1px solid #3f3f46; padding: 12px; border-radius: 8px; outline: none; color: white; font-size: 14px; transition: all 0.2s; }
        .input-style:focus { border-color: #3b82f6; background: #18181b; }
        .label-style { display: block; font-size: 10px; color: #71717a; margin-bottom: 4px; font-weight: bold; text-transform: uppercase; letter-spacing: 0.1em; }
      `}} />

      <div className="overflow-x-auto shadow-2xl rounded-xl">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="bg-zinc-800/30 border-b border-zinc-800 text-zinc-500 uppercase text-[10px] font-black tracking-[0.2em]">
              <th className="py-5 px-4">Phim</th>
              <th className="py-5 px-4">Thời lượng</th>
              <th className="py-5 px-4 text-center">Trailer</th>
              <th className="py-5 px-4">Trạng thái</th>
              <th className="py-5 px-4 text-center">Xem</th>
              <th className="py-5 px-4 text-center">Hành động</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-zinc-800/50">
            {/* --- ĐỔI movies.map THÀNH filteredMovies.map --- */}
            {!loading && filteredMovies.map(movie => (
              <tr key={movie.id} className="hover:bg-zinc-800/20 transition-colors group">
                <td className="py-4 px-4 flex items-center gap-4">
                  <img src={movie.image || 'https://placehold.co/300x450'} className="w-12 h-16 object-cover rounded bg-zinc-800 shadow-lg" alt="" />
                  <div>
                    <div className="font-bold text-zinc-100">{movie.name}</div>
                    <div className="text-zinc-500 text-[10px] uppercase font-bold">{movie.language}</div>
                  </div>
                </td>
                <td className="py-4 px-4 text-sm font-medium text-zinc-300">{movie.timeAmount} phút</td>
                <td className="py-4 px-4 text-center">
                  <button onClick={() => setActiveTrailer(getEmbedUrl(movie.trailer))} className="mx-auto w-8 h-8 bg-red-600/20 hover:bg-red-600 text-red-600 hover:text-white rounded-full flex items-center justify-center transition-all text-xs shadow-lg">▶</button>
                </td>
                <td className="py-4 px-4">
                    <span className={`px-2 py-0.5 text-[9px] font-black uppercase rounded border ${
                        movie.status === 'Đang chiếu' ? 'text-green-500 border-green-500/20 bg-green-500/5' : 'text-amber-500 border-amber-500/20 bg-amber-500/5'
                    }`}>
                        {movie.status}
                    </span>
                </td>
                
                <td className="py-4 px-4 text-center">
                  <button onClick={() => setViewingMovie(movie)} className="px-3 py-1 bg-zinc-800 hover:bg-blue-600 rounded text-[10px] font-bold transition-all uppercase text-zinc-400 hover:text-white">Chi tiết</button>
                </td>

                <td className="py-4 px-4 text-center">
                  <div className="flex justify-center gap-4">
                    <button onClick={() => handleEditClick(movie)} className="text-blue-500 hover:text-blue-300 font-bold text-xs uppercase transition-colors">Sửa</button>
                    <button onClick={() => handleDelete(movie.id)} className="text-red-500 hover:text-red-300 font-bold text-xs uppercase transition-colors">Xóa</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* TRAILER MODAL */}
      {activeTrailer && (
        <div className="fixed inset-0 bg-black/95 backdrop-blur-sm flex items-center justify-center z-60 p-4">
          <div className="relative w-full max-w-4xl aspect-video bg-black rounded-2xl overflow-hidden shadow-2xl border border-zinc-800">
            <button onClick={() => setActiveTrailer(null)} className="absolute top-4 right-4 z-10 w-10 h-10 bg-black/50 hover:bg-red-600 text-white rounded-full flex items-center justify-center transition-all font-bold">✕</button>
            <iframe width="100%" height="100%" src={`${activeTrailer}?autoplay=1`} frameBorder="0" allowFullScreen allow="autoplay"></iframe>
          </div>
        </div>
      )}
    </div>
  );
};

export default MovieManagement;