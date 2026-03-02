import React from 'react';

const BookingSummary = ({ seats, selectedSeats }) => {
  const NORMAL_PRICE = 10;
  const VIP_PRICE = 15;

  const selectedSeatDetails = seats.filter((seat) => selectedSeats.includes(seat.id));
  const totalPrice = selectedSeatDetails.reduce((total, seat) => {
    return total + (seat.seat_type === 'VIP' ? VIP_PRICE : NORMAL_PRICE);
  }, 0);

  return (
    <div className="mt-4 p-4 bg-gray-800 rounded text-white">
      <h2 className="text-xl font-bold mb-2">Booking Summary</h2>
      <p>Selected Seats: {selectedSeatDetails.map((seat) => seat.seat_number).join(', ') || 'None'}</p>
      <p>Total Price: ${totalPrice}</p>
    </div>
  );
};

export default BookingSummary;