import React from 'react';

const SeatMap = ({ seats, selectedSeats, onSeatToggle }) => {
  const getSeatClass = (seat) => {
    if (seat.is_booked) return 'bg-gray-700 cursor-not-allowed';
    if (selectedSeats.includes(seat.id)) return 'bg-green-500';
    return seat.seat_type === 'VIP' ? 'bg-yellow-500' : 'bg-gray-500';
  };

  return (
    <div className="grid grid-cols-10 gap-2 p-4 bg-gray-800 rounded">
      <div className="col-span-10 text-center text-white mb-2">SCREEN</div>
      {seats.map((seat) => (
        <div
          key={seat.id}
          className={`w-10 h-10 flex items-center justify-center text-white rounded ${getSeatClass(seat)}`}
          onClick={() => onSeatToggle(seat)}
        >
          {seat.seat_number}
        </div>
      ))}
    </div>
  );
};

export default SeatMap;