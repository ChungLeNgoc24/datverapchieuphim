import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from '../api/axiosClient';
import { Armchair, Info, ChevronLeft } from 'lucide-react';

const BookingPage = () => {
  const { showtimeId } = useParams();
  const navigate = useNavigate();
  const [seats, setSeats] = useState([]);
  const [selectedSeats, setSelectedSeats] = useState([]);
  const [showtimeData, setShowtimeData] = useState(null);
  const [loading, setLoading] = useState(true);

  const TICKET_PRICES = { NORMAL: 85000, VIP: 110000 };
  const rows = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J'];

  useEffect(() => {
    const fetchInitialData = async () => {
      if (!showtimeId) return;
      try {
        setLoading(true);
        const cleanId = showtimeId.toString().replace(/\D/g, '');
        const res = await axios.get(`/show_times/${cleanId}`);
        const data = res.data ? res.data : res;

        if (data && data.id) {
          setShowtimeData(data);
          const roomId = data.room?.id;
          if (roomId) {
            const seatRes = await axios.get(`/chair-rooms/public/room/${roomId}`);
            const seatData = seatRes.data ? seatRes.data : seatRes;
            setSeats(Array.isArray(seatData) ? seatData : []);
          }
        }
      } catch (error) {
        console.error('LỖI KHI TẢI DỮ LIỆU:', error);
      } finally {
        setLoading(false);
      }
    };
    fetchInitialData();
  }, [showtimeId, navigate]);

  const handleSeatToggle = (seatObj) => {
    if (seatObj.status === 1 || seatObj.isDelete) return;
    const isAlreadySelected = selectedSeats.find(s => s.id === seatObj.id);
    if (isAlreadySelected) {
      setSelectedSeats(selectedSeats.filter((s) => s.id !== seatObj.id));
    } else {
      if (selectedSeats.length >= 8) {
        alert('Tối đa 8 ghế mỗi giao dịch.');
        return;
      }
      setSelectedSeats([...selectedSeats, seatObj]);
    }
  };

  const calculateTotal = () => {
    return selectedSeats.reduce((total, seat) => {
      const typeName = seat.chairTypeName || "NORMAL";
      const price = typeName === 'VIP' ? TICKET_PRICES.VIP : TICKET_PRICES.NORMAL;
      return total + price;
    }, 0);
  };

  const formatTime = (timeStr) => (timeStr ? timeStr.substring(0, 5) : '--:--');
  const formatDate = (dateStr) => (dateStr ? new Date(dateStr).toLocaleDateString('vi-VN') : '');

  if (loading) {
    return (
      <div className="min-h-screen bg-[#09090b] flex items-center justify-center">
        <div className="flex flex-col items-center gap-4">
          <div className="w-12 h-12 border-4 border-blue-600 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-zinc-500 font-bold uppercase tracking-widest text-xs">Đang tải sơ đồ ghế...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#09090b] text-zinc-300 py-10 px-4">
      <div className="max-w-6xl mx-auto">
        <button 
          onClick={() => navigate(-1)} 
          className="flex items-center gap-2 text-zinc-500 hover:text-white mb-6 font-bold uppercase text-[10px] tracking-widest transition-colors"
        >
          <ChevronLeft size={14} /> Quay lại chi tiết phim
        </button>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-10">
          {/* CỘT TRÁI: SƠ ĐỒ GHẾ */}
          <div className="lg:col-span-2 bg-zinc-900/40 border border-zinc-800 rounded-[2.5rem] p-6 md:p-10 backdrop-blur-md">
            <div className="relative mb-20 px-10">
              <div className="h-1.5 w-full bg-blue-600 rounded-full shadow-[0_4px_20px_rgba(37,99,235,0.6)]"></div>
              <p className="text-center text-[10px] uppercase font-black tracking-[1em] text-zinc-600 mt-4">Màn hình</p>
            </div>

            <div className="flex flex-col items-center gap-3 overflow-x-auto pb-6">
              {rows.map((row) => (
                <div key={row} className="flex gap-2 md:gap-3">
                  <span className="w-6 text-[10px] font-black text-zinc-700 flex items-center justify-center">{row}</span>
                  {[...Array(10)].map((_, index) => {
                    const col = index + 1;
                    const seatName = `${row}${col}`;
                    const seatData = seats.find(s => s.chairName === seatName || s.row_name === seatName);
                    
                    if (!seatData) return <div key={seatName} className="w-7 h-7 md:w-9 md:h-9 bg-transparent" />;

                    const isBooked = seatData.status === 1; 
                    const isSelected = selectedSeats.some(s => s.id === seatData.id);
                    const isVip = seatData.chairTypeName === "VIP";

                    return (
                      <button
                        key={seatData.id}
                        disabled={isBooked}
                        onClick={() => handleSeatToggle(seatData)}
                        className={`w-7 h-7 md:w-9 md:h-9 rounded-lg flex items-center justify-center transition-all duration-300 relative group
                          ${isBooked ? "bg-zinc-800 text-zinc-700 cursor-not-allowed" : 
                            isSelected ? "bg-blue-600 text-white shadow-lg scale-110 z-10" : 
                            isVip ? "bg-amber-900/20 text-amber-500 border border-amber-500/30 hover:bg-amber-800/50" :
                            "bg-zinc-800/50 hover:bg-zinc-700 text-zinc-500"}
                        `}
                      >
                        <Armchair size={14} className={isSelected ? "animate-pulse" : ""} />
                        <span className="absolute -top-10 left-1/2 -translate-x-1/2 bg-zinc-800 text-white text-[10px] py-1.5 px-3 rounded-md opacity-0 group-hover:opacity-100 transition-opacity z-50 pointer-events-none border border-zinc-700 whitespace-nowrap shadow-xl">
                          {(seatData.chairName || seatData.row_name)} • {isVip ? 'VIP' : 'Thường'}
                        </span>
                      </button>
                    );
                  })}
                </div>
              ))}
            </div>

            <div className="flex flex-wrap justify-center gap-6 mt-10 border-t border-zinc-800 pt-8">
              <LegendItem color="bg-zinc-800/50 border-zinc-700" label="Thường" />
              <LegendItem color="bg-amber-900/30 border-amber-500/30 text-amber-500" label="VIP" />
              <LegendItem color="bg-blue-600" label="Đang chọn" />
              <LegendItem color="bg-zinc-800" icon label="Đã bán" />
            </div>
          </div>

          {/* CỘT PHẢI: CHI TIẾT ĐẶT VÉ (THEO MẪU ẢNH 1) */}
          <div className="bg-zinc-900 border border-zinc-800 rounded-xl shadow-2xl sticky top-4 h-fit overflow-hidden">
            <div className="h-1.5 bg-orange-500 w-full"></div>
            <div className="p-6">
              <div className="flex gap-4 mb-6 border-b border-zinc-800 pb-6">
                <div className="w-20 aspect-2/3 rounded-lg overflow-hidden bg-zinc-800 shrink-0 border border-zinc-700">
                  <img 
                    src={showtimeData?.movie?.image} 
                    alt="poster" 
                    className="w-full h-full object-cover"
                  />
                </div>
                <div className="flex-1">
                  <h2 className="text-lg font-black text-white leading-tight mb-2 uppercase italic">
                    {showtimeData?.movie?.name || "Đang tải..."}
                  </h2>
                  <div className="flex items-center gap-2">
                    <span className="text-[10px] font-bold text-zinc-500 uppercase">2D Phụ Đề - </span>
                    <span className="bg-orange-500 text-white text-[9px] px-1.5 py-0.5 rounded font-black">T18</span>
                  </div>
                </div>
              </div>

              <div className="space-y-4 mb-8">
                <div>
                  <p className="text-sm font-bold text-zinc-300">
                    ICA Cinema - <span className="text-blue-500 uppercase">{showtimeData?.room?.name || "---"}</span>
                  </p>
                </div>
                <div className="flex items-center gap-2 text-sm">
                  <span className="text-zinc-500 font-bold">Suất: </span>
                  <span className="font-black text-white">{formatTime(showtimeData?.startTime)}</span>
                  <span className="text-zinc-700">-</span>
                  <span className="text-zinc-400 font-bold">{formatDate(showtimeData?.date)}</span>
                </div>
                <div className="pt-3 border-t border-dashed border-zinc-800">
                  <p className="text-[10px] uppercase text-zinc-600 font-black mb-1">Ghế chọn</p>
                  <p className="text-xl font-black text-orange-500 tracking-tighter">
                    {selectedSeats.length > 0 
                      ? selectedSeats.map(s => (s.chairName || s.row_name)).sort().join(", ") 
                      : "Chưa chọn"}
                  </p>
                </div>
              </div>

              <div className="flex justify-between items-end border-t border-zinc-800 pt-6 mb-8">
                <span className="text-sm font-bold text-zinc-400 uppercase">Tổng cộng</span>
                <div className="text-right">
                  <span className="text-3xl font-black text-orange-500 tracking-tighter">
                    {calculateTotal().toLocaleString()}
                  </span>
                  <span className="text-sm font-bold text-orange-500 underline ml-1">đ</span>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <button 
                  onClick={() => navigate(-1)}
                  className="py-3 text-zinc-500 font-black uppercase text-xs hover:text-white transition-colors"
                >
                  Quay lại
                </button>
                <button 
                  disabled={selectedSeats.length === 0}
                  onClick={() => navigate('/payment', { 
                    state: { 
                      selectedSeats, 
                      showtimeId: showtimeData?.id, 
                      totalAmount: calculateTotal(),
                      movieTitle: showtimeData?.movie?.name 
                    } 
                  })}
                  className={`py-3 rounded-xl font-black uppercase text-xs tracking-widest transition-all
                    ${selectedSeats.length > 0 
                      ? "bg-orange-500 text-white shadow-lg shadow-orange-500/20 hover:bg-orange-600 active:scale-95" 
                      : "bg-zinc-800 text-zinc-600 cursor-not-allowed"}
                  `}
                >
                  Tiếp tục
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

const LegendItem = ({ color, label, icon }) => (
  <div className="flex items-center gap-2 text-[10px] font-bold uppercase text-zinc-500">
    <div className={`w-4 h-4 rounded border ${color} flex items-center justify-center`}>
      {icon && <Armchair size={10}/>}
    </div> {label}
  </div>
);

export default BookingPage;