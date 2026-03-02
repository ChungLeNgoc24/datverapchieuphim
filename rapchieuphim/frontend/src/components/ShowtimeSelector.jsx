import React from 'react';

const ShowtimeSelector = ({ showtimes, onShowtimeClick }) => {
  // Nhóm suất chiếu theo ngày
  const groupedShowtimes = showtimes.reduce((groups, showtime) => {
    // Sửa thành showtime.date hoặc showtime.start_time tùy theo API trả về
    const date = new Date(showtime.date || showtime.start_time).toLocaleDateString('vi-VN');
    if (!groups[date]) {
      groups[date] = [];
    }
    groups[date].push(showtime);
    return groups;
  }, {});

  return (
    <div className="space-y-6">
      {Object.entries(groupedShowtimes).map(([date, times]) => (
        <div key={date} className="animate-fadeIn">
          <h3 className="text-zinc-400 text-sm font-medium mb-3 flex items-center gap-2">
            <span className="w-2 h-2 bg-blue-500 rounded-full"></span>
            Ngày: {date}
          </h3>
          <div className="flex flex-wrap gap-3">
            {times.map((showtime) => (
              <button
                key={showtime.id}
                // Quan trọng: Đảm bảo showtime.id tồn tại (ví dụ: 2, 3, 4, 5, 6)
                onClick={() => onShowtimeClick(showtime.id)}
                className="px-5 py-2.5 bg-zinc-800 hover:bg-blue-600 border border-zinc-700 hover:border-blue-400 text-white rounded-xl transition-all duration-200 font-bold shadow-lg active:scale-95"
              >
                {/* Sửa thành showtime.start_time để khớp với Database */}
                {showtime.start_time ? showtime.start_time.substring(0, 5) : "N/A"}
              </button>
            ))}
          </div>
        </div>
      ))}
    </div>
  );
};

export default ShowtimeSelector;