import React, { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Ticket, Sun, Moon, LogOut, ChevronDown } from "lucide-react"; 
import { useTheme } from "../../context/ThemeContext";
import { useAuth } from "../../context/AuthContext";
import axios from "axios"; 

const UserLayout = ({ children }) => {
  const { isDarkMode, toggleTheme } = useTheme();
  const { user, logout, loading } = useAuth();
  const [isMovieMenuOpen, setIsMovieMenuOpen] = useState(false);
  const [movies, setMovies] = useState([]);
  const navigate = useNavigate();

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
      }
    };
    fetchMovies();
  }, []);

  const getFilteredMovies = (statusName) => {
    return movies
      .filter(m => (m.status || "").includes(statusName))
      .slice(0, 4);
  };

  const showingMovies = getFilteredMovies("Đang chiếu");
  const upcomingMovies = getFilteredMovies("Sắp chiếu");

  const navLinks = [
    { name: "Mua Vé", path: "/booking", highlight: true },
    { name: "Phim", path: "/movies", hasDropdown: true },
    { name: "Star Shop", path: "/shop", hasDropdown: true },
    { name: "Góc Điện Ảnh", path: "/cinema-corner", hasDropdown: true },
    { name: "Sự Kiện", path: "/events", hasDropdown: true },
    { name: "Rạp/Giá Vé", path: "/theaters" },
  ];

  return (
    <div className={`min-h-screen transition-colors duration-500 font-sans flex flex-col ${
      isDarkMode ? "bg-[#09090b] text-zinc-300" : "bg-zinc-50 text-zinc-800"
    }`}>
      {/* SỬA TẠI ĐÂY: 
          Xóa 'sticky top-0' và thay bằng 'relative' để Header trôi theo trang 
      */}
      <nav className={`border-b backdrop-blur-md relative z-50 transition-colors ${
        isDarkMode ? "border-zinc-800 bg-black/50" : "border-zinc-200 bg-white/80"
      }`}>
        <div className="max-w-7xl mx-auto px-4 h-20 flex items-center justify-between gap-4">
          
          {/* Logo */}
          <Link to="/" className="flex items-center gap-2 group shrink-0">
            <div className="w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center shadow-lg shadow-blue-500/20">
              <Ticket className="text-white w-6 h-6" />
            </div>
            <span className={`text-xl font-black tracking-tighter uppercase italic hidden lg:block ${isDarkMode ? "text-white" : "text-zinc-900"}`}>
              ICA CINEMA
            </span>
          </Link>

          {/* Navigation Bar */}
          <div className="hidden lg:flex items-center gap-1 xl:gap-4 h-full">
            {navLinks.map((link) => (
              <div 
                key={link.name} 
                className="relative h-full flex items-center"
                onMouseEnter={() => link.name === "Phim" && setIsMovieMenuOpen(true)}
                onMouseLeave={() => link.name === "Phim" && setIsMovieMenuOpen(false)}
              >
                {link.name === "Phim" ? (
                  <span className={`flex items-center gap-1 px-3 py-2 rounded-xl text-sm font-bold transition-all uppercase tracking-tight cursor-default
                    ${isDarkMode ? "text-zinc-400 hover:text-white" : "text-zinc-600 hover:text-zinc-900"}`}
                  >
                    {link.name}
                    <ChevronDown size={14} className={`opacity-50 transition-transform ${isMovieMenuOpen ? "rotate-180" : ""}`} />
                  </span>
                ) : (
                  <Link
                    to={link.path}
                    className={`flex items-center gap-1 px-3 py-2 rounded-xl text-sm font-bold transition-all uppercase tracking-tight
                      ${link.highlight 
                        ? "bg-orange-500 text-white hover:bg-orange-600 shadow-md shadow-orange-500/20" 
                        : isDarkMode ? "hover:bg-zinc-800 text-zinc-400 hover:text-white" : "hover:bg-zinc-100 text-zinc-600 hover:text-zinc-900"}
                    `}
                  >
                    {link.name}
                  </Link>
                )}

                {/* MEGA MENU */}
                {link.name === "Phim" && isMovieMenuOpen && (
                  /* Đã điều chỉnh top-[80%] để menu đổ xuống khớp với thanh nav relative 
                  */
                  <div className={`absolute top-[80%] left-0 w-180 p-5 rounded-2xl shadow-[0_20px_50px_rgba(0,0,0,0.6)] border animate-in fade-in slide-in-from-top-1 duration-200 z-00 ${
                    isDarkMode ? "bg-[#121214] border-zinc-800" : "bg-white border-zinc-100"
                  }`}>
                    <div className="flex flex-col gap-5">
                      <div>
                        <div className="flex items-center mb-3">
                          <div className="w-1 h-4 bg-blue-600 mr-2 rounded-full"></div>
                          <h3 className={`text-[11px] font-black uppercase italic ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Phim Đang Chiếu</h3>
                        </div>
                        <div className="grid grid-cols-4 gap-4">
                          {showingMovies.map(movie => (
                            <div key={movie.id} className="group relative">
                              <Link to={`/movie/${movie.id}`} className="block">
                                <div className="relative aspect-[2/2.8] rounded-xl overflow-hidden shadow-md">
                                  <img src={movie.image} alt={movie.name} className="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" />
                                </div>
                                <h4 className={`mt-2 text-[10px] font-bold line-clamp-1 uppercase text-center group-hover:text-blue-500 transition-colors ${isDarkMode ? "text-zinc-400" : "text-zinc-800"}`}>
                                  {movie.name}
                                </h4>
                              </Link>
                              <div className="absolute inset-0 h-[calc(100%-25px)] bg-black/60 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center p-3 pointer-events-none group-hover:pointer-events-auto">
                                <button 
                                  onClick={(e) => {
                                    e.preventDefault();
                                    e.stopPropagation();
                                    navigate(`/movie/${movie.id}`); 
                                  }}
                                  className="w-full py-2 bg-orange-500 text-white text-[9px] font-black uppercase rounded-md shadow-lg hover:bg-orange-600 text-center cursor-pointer"
                                >
                                  Đặt vé
                                </button>
                              </div>
                            </div>
                          ))}
                        </div>
                      </div>
                      <div className="border-t border-zinc-800/50 pt-4">
                        <div className="flex items-center mb-3">
                          <div className="w-1 h-4 bg-blue-600 mr-2 rounded-full"></div>
                          <h3 className={`text-[11px] font-black uppercase italic ${isDarkMode ? "text-white" : "text-zinc-900"}`}>Phim Sắp Chiếu</h3>
                        </div>
                        <div className="grid grid-cols-4 gap-4">
                          {upcomingMovies.map(movie => (
                            <div key={movie.id} className="group relative">
                              <Link to={`/movie/${movie.id}`} className="block">
                                <div className="relative aspect-[2/2.8] rounded-xl overflow-hidden shadow-md">
                                  <img src={movie.image} alt={movie.name} className="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" />
                                </div>
                                <h4 className={`mt-2 text-[10px] font-bold line-clamp-1 uppercase text-center group-hover:text-blue-500 transition-colors ${isDarkMode ? "text-zinc-400" : "text-zinc-800"}`}>
                                  {movie.name}
                                </h4>
                              </Link>
                              <div className="absolute inset-0 h-[calc(100%-25px)] bg-black/60 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center p-3 pointer-events-none group-hover:pointer-events-auto">
                                <button 
                                  onClick={(e) => {
                                    e.preventDefault();
                                    e.stopPropagation();
                                    navigate(`/movie/${movie.id}`); 
                                  }}
                                  className="w-full py-2 bg-orange-500 text-white text-[9px] font-black uppercase rounded-md shadow-lg hover:bg-orange-600 text-center cursor-pointer"
                                >
                                  Đặt vé
                                </button>
                              </div>
                            </div>
                          ))}
                        </div>
                      </div>
                    </div>
                  </div>
                )}
              </div>
            ))}
          </div>

          {/* Right Menu: Theme & Auth */}
          <div className="flex items-center gap-3">
            <button onClick={toggleTheme} className="p-2 rounded-full border border-zinc-500/20 hover:bg-zinc-500/10 transition-colors">
              {isDarkMode ? <Sun size={18} /> : <Moon size={18} />}
            </button>
            {!loading && user ? (
              <div className="flex items-center gap-3 border-l border-zinc-500/20 pl-3">
                <div className="w-9 h-9 bg-blue-600 rounded-full flex items-center justify-center text-xs text-white font-bold">
                  {user.name?.charAt(0).toUpperCase()}
                </div>
                <button onClick={logout} className="text-zinc-500 hover:text-red-500 transition-colors">
                  <LogOut size={20} />
                </button>
              </div>
            ) : !loading && (
              <Link to="/login" className="px-5 py-2.5 bg-blue-600 text-white rounded-xl font-bold text-sm hover:bg-blue-700 transition-all active:scale-95 shadow-lg shadow-blue-500/20">
                Đăng nhập
              </Link>
            )}
          </div>
        </div>
      </nav>

      <main className="grow w-full">{children}</main>
    </div>
  );
};

export default UserLayout;