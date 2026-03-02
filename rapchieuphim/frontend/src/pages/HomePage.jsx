import React, { useState, useEffect } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom"; // Import để điều hướng
import { Ticket, Play, Smartphone, QrCode, Facebook, Youtube, Instagram, Loader2, X } from "lucide-react";
import { useTheme } from "../context/ThemeContext";

// --- COMPONENT FOOTER ---
const Footer = () => {
  const { isDarkMode } = useTheme();
  return (
    <footer className={`mt-auto border-t transition-colors duration-500 ${
      isDarkMode ? "bg-[#020202] border-zinc-800 text-zinc-400" : "bg-white border-zinc-200 text-zinc-600"
    }`}>
      <div className="max-w-7xl mx-auto px-4 py-12">
        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-8 mb-12">
          <div>
            <h4 className={`font-bold mb-6 uppercase text-sm tracking-widest ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Giới Thiệu</h4>
            <ul className="space-y-3 text-sm">
              <li><a href="#" className="hover:text-blue-500 transition-colors">Về Chúng Tôi</a></li>
              <li><a href="#" className="hover:text-blue-500 transition-colors">Thỏa Thuận Sử Dụng</a></li>
              <li><a href="#" className="hover:text-blue-500 transition-colors">Quy Chế Hoạt Động</a></li>
              <li><a href="#" className="hover:text-blue-500 transition-colors">Chính Sách Bảo Mật</a></li>
            </ul>
          </div>
          <div>
            <h4 className={`font-bold mb-6 uppercase text-sm tracking-widest ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Góc Điện Ảnh</h4>
            <ul className="space-y-3 text-sm">
              <li><a href="#" className="hover:text-blue-500 transition-colors">Thể Loại Phim</a></li>
              <li><a href="#" className="hover:text-blue-500 transition-colors">Bình Luận Phim</a></li>
            </ul>
          </div>
          <div>
            <h4 className={`font-bold mb-6 uppercase text-sm tracking-widest ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Hỗ Trợ</h4>
            <ul className="space-y-3 text-sm">
              <li><a href="#" className="hover:text-blue-500 transition-colors">Góp Ý</a></li>
              <li><a href="#" className="hover:text-blue-500 transition-colors">Rạp / Giá Vé</a></li>
            </ul>
          </div>
          <div>
            <h4 className={`font-bold mb-6 uppercase text-sm tracking-widest ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Kết Nối</h4>
            <div className="flex gap-4">
              <a href="#" className="w-10 h-10 rounded-full bg-zinc-800 flex items-center justify-center text-white hover:bg-blue-600 transition-all"><Facebook size={20}/></a>
              <a href="#" className="w-10 h-10 rounded-full bg-zinc-800 flex items-center justify-center text-white hover:bg-red-600 transition-all"><Youtube size={20}/></a>
              <a href="#" className="w-10 h-10 rounded-full bg-zinc-800 flex items-center justify-center text-white hover:bg-pink-600 transition-all"><Instagram size={20}/></a>
            </div>
          </div>
        </div>
        
        <div className="flex flex-col md:flex-row items-center gap-8 pt-8 border-t border-zinc-800/20">
          <div className="w-16 h-16 bg-blue-600 rounded-2xl flex items-center justify-center shadow-xl shadow-blue-500/20">
            <Ticket className="text-white w-8 h-8" />
          </div>
          <div className="flex-1 text-center md:text-left">
            <p className={`font-black text-lg mb-1 tracking-tighter uppercase italic ${isDarkMode ? "text-white" : "text-zinc-900"}`}>ICA Cinema</p>
            <div className="text-[11px] space-y-1 opacity-70">
              <p className="font-bold uppercase">CÔNG TY CỔ PHẦN PHIM ICA VIỆT NAM</p>
              <p>Địa chỉ: 459 Tôn Đức Thắng, Phường Hòa Khánh, TP. Đà Nẵng</p>
            </div>
          </div>
        </div>
      </div>
    </footer>
  );
};

// --- TRANG CHỦ ---
const Home = () => {
  const { isDarkMode } = useTheme();
  const navigate = useNavigate();
  const [movies, setMovies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTrailer, setActiveTrailer] = useState(null);

  useEffect(() => {
    const fetchMovies = async () => {
      try {
        const res = await axios.get("http://localhost:8080/api/movies");
        if (Array.isArray(res.data)) {
          const activeMovies = res.data.filter(m => m.isDelete === false || m.isDelete === 0);
          setMovies(activeMovies);
        }
      } catch (err) {
        console.error("Lỗi fetch phim:", err);
      } finally {
        setLoading(false);
      }
    };
    fetchMovies();
  }, []);

  const getEmbedUrl = (url) => {
    if (!url) return null;
    let videoId = "";
    if (url.includes("v=")) videoId = url.split("v=")[1].split("&")[0];
    else if (url.includes("youtu.be/")) videoId = url.split("youtu.be/")[1].split("?")[0];
    return videoId ? `https://www.youtube.com/embed/${videoId}?autoplay=1` : url;
  };

  return (
    <div className={`min-h-screen transition-colors duration-500 ${isDarkMode ? "bg-[#020202]" : "bg-white"}`}>
      <div className="space-y-24 pb-10">
        
        {/* 3. PHẦN DANH SÁCH PHIM */}
        <section className="max-w-7xl mx-auto px-4 pt-16">
          <div className="flex justify-between items-end mb-10 border-l-4 border-blue-600 pl-4">
            <div>
              <h2 className={`text-3xl font-black uppercase italic tracking-tighter ${isDarkMode ? "text-white" : "text-zinc-900"}`}>
                Phim <span className="text-blue-500">Tại Rạp</span>
              </h2>
              <p className="text-xs text-zinc-500 uppercase tracking-widest mt-1">Danh sách phim mới nhất</p>
            </div>
            <button className="text-blue-500 text-sm font-bold hover:underline">Xem tất cả →</button>
          </div>
          
          {loading ? (
            <div className="flex justify-center py-20">
              <Loader2 className="animate-spin text-blue-500" size={40} />
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-8">
              {movies.length > 0 ? (
                movies.map((movie) => (
                  <div key={movie.id} className="group cursor-pointer" onClick={() => navigate(`/movie/${movie.id}`)}>
                    {/* FIX: aspect-[2/3] -> aspect-2/3 */}
                    <div className={`aspect-2/3 rounded-2xl mb-4 overflow-hidden relative border shadow-lg transition-all duration-300 group-hover:-translate-y-2 ${
                      isDarkMode ? "bg-zinc-900 border-zinc-800" : "bg-zinc-100 border-zinc-200"
                    }`}>
                      <img 
                        src={movie.image || "https://via.placeholder.com/400x600?text=No+Image"} 
                        alt={movie.name} 
                        className="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110" 
                      />
                      
                      <div className="absolute inset-0 bg-black/70 opacity-0 group-hover:opacity-100 transition-all duration-300 flex flex-col items-center justify-center p-6 backdrop-blur-[2px] gap-3">
                        <button 
                          onClick={(e) => { 
                            e.stopPropagation(); 
                            navigate(`/movie/${movie.id}`); 
                          }}
                          /* FIX: max-w-[130px] -> max-w-32.5 */
                          className="w-full max-w-32.5 bg-blue-600 text-white py-2.5 rounded-xl font-bold text-[11px] uppercase tracking-widest flex items-center justify-center gap-2 hover:bg-blue-700 transition-all active:scale-95 shadow-lg shadow-blue-500/20"
                        >
                          <Ticket size={14} /> Đặt vé
                        </button>
                        
                        <button 
                          onClick={(e) => {
                            e.stopPropagation();
                            setActiveTrailer(movie.trailer);
                          }}
                          /* FIX: max-w-[130px] -> max-w-32.5 */
                          className="w-full max-w-32.5 bg-white/10 hover:bg-white text-white hover:text-black py-2.5 rounded-xl font-bold text-[11px] uppercase tracking-widest flex items-center justify-center gap-2 border border-white/20 transition-all active:scale-95"
                        >
                          <Play size={14} fill="currentColor" /> Trailer
                        </button>
                      </div>

                      {movie.status === "Sắp chiếu" && (
                        <div className="absolute top-4 left-4 bg-orange-500 text-white text-[10px] font-bold px-3 py-1 rounded-full uppercase">
                          Sắp chiếu
                        </div>
                      )}
                    </div>
                    
                    <h3 className={`font-bold text-sm uppercase leading-tight ${isDarkMode ? "text-white" : "text-zinc-900"} mt-2 line-clamp-2 group-hover:text-blue-500 transition-colors`}>
                      {movie.name}
                    </h3>
                    <p className="text-[11px] text-zinc-500 mt-1">{movie.duration ? `${movie.duration} phút` : "Đang cập nhật"}</p>
                  </div>
                ))
              ) : (
                <div className="col-span-full text-center py-10">
                  <p className="text-zinc-500 italic">Hiện không có dữ liệu phim.</p>
                </div>
              )}
            </div>
          )}
        </section>

        {/* 4. GÓC ĐIỆN ẢNH */}
        <section className={`py-16 ${isDarkMode ? "bg-zinc-900/40" : "bg-zinc-50"}`}>
          <div className="max-w-7xl mx-auto px-4">
            <h2 className={`text-2xl font-black mb-8 uppercase italic ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Góc <span className="text-blue-600">Điện Ảnh</span></h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
              {[1, 2].map((i) => (
                <div key={i} className="flex gap-4 group cursor-pointer">
                  <div className="w-32 h-20 bg-zinc-800 rounded-lg shrink-0 flex items-center justify-center overflow-hidden">
                    <Play size={20} className="text-blue-500 group-hover:scale-125 transition-transform" />
                  </div>
                  <div>
                    <h4 className={`font-bold text-sm line-clamp-2 transition-colors ${isDarkMode ? "text-zinc-300 group-hover:text-blue-400" : "text-zinc-800 group-hover:text-blue-600"}`}>
                      Phân tích trailer: Những chi tiết bạn đã bỏ lỡ trong phim mới...
                    </h4>
                    <p className="text-[10px] text-zinc-500 mt-1 uppercase font-bold">Bình luận phim</p>
                  </div>
                </div>
              ))}
              <div className="bg-blue-600 rounded-2xl p-6 text-white flex flex-col justify-center relative overflow-hidden group cursor-pointer shadow-lg shadow-blue-500/20">
                <div className="relative z-10">
                  <h4 className="font-black text-xl mb-1 italic">PHIM HAY THÁNG</h4>
                  <p className="text-[10px] opacity-80 uppercase tracking-widest font-bold">Cập nhật xu hướng tại ICA</p>
                </div>
                <div className="absolute -right-4 -bottom-4 opacity-20 rotate-12 group-hover:rotate-0 transition-transform duration-500">
                  <Play size={100} />
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* 5. KHUYẾN MÃI */}
        <section className="max-w-7xl mx-auto px-4">
          <h2 className={`text-2xl font-black mb-8 uppercase italic ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Tin <span className="text-blue-600">Khuyến Mãi</span></h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            {/* FIX: bg-gradient-to-r -> bg-linear-to-r */}
            <div className="h-44 rounded-3xl bg-linear-to-r from-rose-500 to-pink-500 p-8 text-white flex flex-col justify-between italic hover:scale-[1.01] transition-all cursor-pointer shadow-xl shadow-rose-500/10">
              <div className="text-2xl font-black uppercase leading-tight">Thứ 2 Vui Vẻ<br/>Đồng giá 45k</div>
              <button className="w-fit px-6 py-2 bg-white text-rose-600 rounded-xl font-bold text-xs uppercase shadow-md active:scale-95">Chi tiết</button>
            </div>
            {/* FIX: bg-gradient-to-r -> bg-linear-to-r */}
            <div className="h-44 rounded-3xl bg-linear-to-r from-blue-600 to-cyan-500 p-8 text-white flex flex-col justify-between italic hover:scale-[1.01] transition-all cursor-pointer shadow-xl shadow-blue-500/10">
              <div className="text-2xl font-black uppercase leading-tight">Combo Solo<br/>Tiết Kiệm</div>
              <button className="w-fit px-6 py-2 bg-white text-blue-600 rounded-xl font-bold text-xs uppercase shadow-md active:scale-95">Chi tiết</button>
            </div>
          </div>
        </section>

        {/* 6. MOBILE APP */}
        <section className="max-w-7xl mx-auto px-4">
          <div className={`rounded-[3rem] p-10 md:p-14 flex flex-col md:flex-row items-center gap-12 border ${isDarkMode ? "bg-zinc-900/50 border-zinc-800" : "bg-white border-zinc-100 shadow-2xl shadow-zinc-200/50"}`}>
            <div className="flex-1 space-y-6 text-center md:text-left">
              <h2 className={`text-4xl md:text-5xl font-black italic leading-[0.9] tracking-tighter ${isDarkMode ? "text-white" : "text-zinc-900"}`}>ĐẶT VÉ ONLINE<br/><span className="text-blue-600">NHẬN NGAY</span> ƯU ĐÃI</h2>
              <p className="text-zinc-500 max-w-sm mx-auto md:mx-0 text-sm leading-relaxed font-medium">Tải ứng dụng ICA Cinema ngay hôm nay để không bỏ lỡ những suất chiếu sớm nhất.</p>
              <div className="flex flex-wrap justify-center md:justify-start gap-4 pt-2">
                <div className="flex items-center gap-3 bg-zinc-950 text-white px-6 py-3 rounded-2xl cursor-pointer hover:bg-blue-600 transition-colors shadow-lg">
                  <Smartphone size={24} />
                  <div className="text-left"><p className="text-[9px] opacity-60 uppercase font-bold">Download on</p><p className="font-bold text-sm">App Store</p></div>
                </div>
                <div className="flex items-center gap-3 bg-zinc-950 text-white px-6 py-3 rounded-2xl cursor-pointer hover:bg-blue-600 transition-colors shadow-lg">
                  <QrCode size={24} />
                  <div className="text-left"><p className="text-[9px] opacity-60 uppercase font-bold">Get it on</p><p className="font-bold text-sm">Google Play</p></div>
                </div>
              </div>
            </div>
            <div className={`p-8 rounded-[2.5rem] border-2 border-dashed ${isDarkMode ? "bg-black border-zinc-800" : "bg-zinc-50 border-zinc-200"}`}>
              <div className="bg-white p-3 rounded-2xl mb-4 shadow-xl"><QrCode size={140} className="text-black" /></div>
              <p className="text-center text-[10px] font-black uppercase tracking-[0.2em] text-zinc-400 italic">Quét để tải App</p>
            </div>
          </div>
        </section>

        {/* 7. ABOUT SECTION */}
        <section className={`py-24 ${isDarkMode ? "bg-[#050505]" : "bg-zinc-50/50"}`}>
          <div className="max-w-7xl mx-auto px-4">
            <div className="flex flex-col md:flex-row items-center gap-16">
              <div className="w-full md:w-1/3 flex justify-center">
                <div className="relative">
                  <div className="w-48 h-48 bg-blue-600 rounded-[3rem] flex items-center justify-center text-white shadow-2xl shadow-blue-500/30 rotate-3 transition-transform hover:rotate-0">
                    <Ticket size={80} strokeWidth={1.5} />
                  </div>
                  <div className="absolute -bottom-4 -right-4 w-24 h-24 bg-zinc-900 rounded-3xl border border-zinc-800 flex items-center justify-center text-blue-500 shadow-2xl">
                    <Play size={40} fill="currentColor" />
                  </div>
                </div>
              </div>

              <div className="w-full md:w-2/3 space-y-6 text-center md:text-left">
                <div className="inline-block px-4 py-1 rounded-full bg-blue-500/10 text-blue-500 text-[10px] font-black uppercase tracking-widest">About ICA Cinema</div>
                <h2 className={`text-4xl font-black uppercase italic tracking-tighter ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Hành Trình <span className="text-blue-600">Điện Ảnh</span></h2>
                <p className={`text-sm leading-relaxed font-medium max-w-2xl ${isDarkMode ? "text-zinc-400" : "text-zinc-600"}`}>
                  Chào mừng bạn đến với ICA Cinema – hệ thống rạp chiếu phim hiện đại hàng đầu Việt Nam. Chúng tôi tự hào mang đến trải nghiệm âm thanh Dolby Atmos và màn hình IMAX sắc nét, giúp mọi khoảnh khắc trên màn ảnh trở nên sống động hơn bao giờ hết.
                </p>
              </div>
            </div>
          </div>
        </section>

        <Footer />
      </div>

      {/* PHẦN MODAL TRAILER */}
      {activeTrailer && (
        /* FIX: z-[100] -> z-100 */
        <div 
          className="fixed inset-0 z-100 flex items-center justify-center bg-black/90 backdrop-blur-md p-4 animate-in fade-in duration-300"
          onClick={() => setActiveTrailer(null)}
        >
          <div 
            className="relative w-full max-w-5xl aspect-video bg-black rounded-3xl overflow-hidden shadow-2xl border border-white/10"
            onClick={(e) => e.stopPropagation()}
          >
            {/* Nút đóng */}
            <button 
              onClick={() => setActiveTrailer(null)}
              className="absolute top-4 right-4 z-10 p-2 bg-black/50 hover:bg-white hover:text-black text-white rounded-full transition-all"
            >
              <X size={24} />
            </button>
            
            {/* Iframe Video */}
            <iframe
              className="w-full h-full"
              src={getEmbedUrl(activeTrailer)}
              title="Movie Trailer"
              frameBorder="0"
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
              allowFullScreen
            ></iframe>
          </div>
        </div>
      )}
    </div>
  );
};

export default Home;