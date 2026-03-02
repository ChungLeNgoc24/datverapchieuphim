import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios'; 
import ShowtimeSelector from '../components/ShowtimeSelector';

const MovieDetail = () => {
  const { id } = useParams(); 
  const navigate = useNavigate();
  const [movie, setMovie] = useState(null);
  const [showtimes, setShowtimes] = useState([]);
  const [loading, setLoading] = useState(true);

  const getYouTubeEmbedUrl = (url) => {
    if (!url) return "";
    const regExp = /^.*(youtu.be\/|v\/|u\/\w\/|embed\/|watch\?v=|&v=)([^#&?]*).*/;
    const match = url.match(regExp);
    const videoId = (match && match[2].length === 11) ? match[2] : null;
    
    // FIX: Thêm tham số rel=0 (không hiện video liên quan), 
    // modestbranding=1 (ẩn logo YouTube lớn), 
    // controls=1 (giữ thanh điều khiển nhưng tối giản)
    return videoId ? `https://www.youtube.com/embed/${videoId}?rel=0&modestbranding=1&autohide=1&showinfo=0` : "";
  };

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      try {
        const movieRes = await axios.get(`http://localhost:8080/api/movies/${id}`);
        setMovie(movieRes.data);

        try {
          const showtimesRes = await axios.get(`http://localhost:8080/api/show_times`);
          let allData = Array.isArray(showtimesRes.data) ? showtimesRes.data : (showtimesRes.data.content || []);
          const filtered = allData.filter(st => String(st.movie?.id || st.movieId) === String(id) && !st.isDelete);
          setShowtimes(filtered);
        } catch (err) { 
          console.error("Lỗi lấy suất chiếu:", err);
          setShowtimes([]); 
        }
      } catch (error) { 
        console.error("Lỗi lấy thông tin phim:", error); 
      } finally { 
        setLoading(false); 
      }
    };
    if (id) fetchData();
    window.scrollTo(0, 0);
  }, [id]);

  if (loading || !movie) return <div className="min-h-screen bg-[#09090b]"></div>;

  return (
    <div className="bg-[#09090b] text-zinc-300 min-h-screen pb-20">
      {/* PHẦN THÔNG TIN CHÍNH */}
      <div className="relative w-full border-b border-zinc-800/50 overflow-hidden">
        <div className="absolute inset-0 z-0">
          <img src={movie.image} alt="bg" className="w-full h-full object-cover blur-3xl opacity-10" />
        </div>

        <div className="relative z-10 max-w-6xl mx-auto px-4 py-12">
          <div className="flex flex-col md:flex-row gap-8 items-end">
            
            {/* Poster - Đẩy sát trái và hạ thấp xuống sát lề dưới */}
            <div className="w-full md:w-64 shrink-0 rounded-2xl overflow-hidden shadow-2xl border border-zinc-700/50 transform translate-y-8">
              <img src={movie.image} alt={movie.name} className="w-full h-auto object-cover" />
            </div>

            {/* Content */}
            <div className="flex-1 space-y-6">
              
              {/* 1. Trailer lên trên cùng - ĐÃ BỎ chữ "Trailer chính thức" */}
              {movie.trailer && (
                <div className="w-full max-w-150">
                  <div className="aspect-video rounded-xl overflow-hidden border border-zinc-800 bg-black shadow-xl">
                    <iframe
                      className="w-full h-full"
                      src={getYouTubeEmbedUrl(movie.trailer)}
                      title="Trailer"
                      frameBorder="0"
                      allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                      allowFullScreen
                    ></iframe>
                  </div>
                </div>
              )}

              {/* 2. Tên phim và thông tin xuống dưới */}
              <div className="space-y-3">
                <h1 className="text-3xl md:text-5xl font-black text-white leading-tight uppercase italic tracking-tighter">
                  {movie.name}
                </h1>
                
                <div className="flex flex-wrap gap-4 items-center">
                  <span className="bg-orange-500 text-white text-[10px] px-2 py-0.5 rounded font-black shadow-lg shadow-orange-500/20">T18</span>
                  <p className="text-xs font-bold text-zinc-400">Thời lượng: <span className="text-zinc-100">{movie.timeAmount} phút</span></p>
                  <p className="text-xs font-bold text-zinc-400">Ngôn ngữ: <span className="text-zinc-100">{movie.language}</span></p>
                </div>
              </div>

            </div>
          </div>
        </div>
      </div>

      {/* LỊCH CHIẾU */}
      <div className="max-w-6xl mx-auto px-6 mt-24"> {/* Tăng mt để poster hạ thấp không bị đè */}
        <div className="flex items-center gap-3 mb-6">
          <div className="w-1 h-5 bg-blue-600 rounded-full shadow-[0_0_15px_rgba(37,99,235,0.4)]"></div>
          <h2 className="text-xl font-bold uppercase tracking-tight text-white">Lịch chiếu phim</h2>
        </div>
        
        <div className="bg-zinc-900/30 border border-zinc-800/50 rounded-3xl p-6 backdrop-blur-sm">
          {showtimes.length > 0 ? (
            <ShowtimeSelector showtimes={showtimes} onShowtimeClick={(id) => navigate(`/booking/${id}`)} />
          ) : (
            <p className="py-10 text-center text-zinc-600 text-sm italic">Hiện chưa có lịch chiếu cho phim này.</p>
          )}
        </div>
      </div>
    </div>
  );
};

export default MovieDetail;