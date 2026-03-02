import React from 'react';
import { Clock, Ticket } from 'lucide-react';
import { useNavigate } from 'react-router-dom'; // 1. Import useNavigate

const MovieCard = ({ movie }) => {
  const navigate = useNavigate(); // 2. Khởi tạo navigate

  const handleGoToDetail = () => {
    // 3. Điều hướng đến Route /movie/:id đã khai báo trong AppRoutes
    navigate(`/movie/${movie.id}`);
  };

  return (
    <div 
      onClick={handleGoToDetail} // Click vào cả card cũng vào chi tiết
      className="group bg-zinc-900 border border-zinc-800 rounded-2xl overflow-hidden shadow-lg hover:shadow-2xl hover:border-blue-500/50 transition-all duration-300 cursor-pointer relative"
    >
      {/* Poster */}
      <div className="relative aspect-2/3 overflow-hidden">
        <img
          src={movie.posterUrl || movie.image} // Tương thích với cả posterUrl hoặc image từ API
          alt={movie.name}
          className="w-full h-full object-cover transform group-hover:scale-110 transition-transform duration-500"
        />
        <div className="absolute inset-0 bg-linear-to-t from-zinc-950 via-transparent to-transparent opacity-60"></div>
      </div>

      {/* Thông tin phim */}
      <div className="p-5">
        <h2 className="text-lg font-bold text-white mb-2 line-clamp-1 group-hover:text-blue-400 transition-colors">
          {movie.name}
        </h2>
        
        <div className="flex items-center justify-between">
          <div className="flex items-center text-zinc-400 text-xs font-medium">
            <Clock className="w-3.5 h-3.5 mr-1.5 text-blue-500" />
            <span>{movie.duration || 120} phút</span>
          </div>

          {/* Nút giả để kích thích người dùng click */}
          <button 
            className="bg-blue-600/10 text-blue-500 p-2 rounded-lg group-hover:bg-blue-600 group-hover:text-white transition-all duration-300"
          >
            <Ticket size={16} />
          </button>
        </div>
      </div>
    </div>
  );
};

export default MovieCard;