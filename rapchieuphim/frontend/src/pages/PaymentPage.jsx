import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import axios from '../api/axiosClient'; 
import { CreditCard, Banknote, ShieldCheck, Loader2, ChevronLeft } from 'lucide-react';

const PaymentPage = () => {
    const navigate = useNavigate();
    const location = useLocation();
    
    // 1. Giải nén dữ liệu từ BookingPage truyền sang
    const { 
        showtimeId, 
        selectedSeats, 
        totalAmount, 
        movieName, 
        showtimeDateTime 
    } = location.state || {};

    const [paymentMethod, setPaymentMethod] = useState('VNPAY');
    const [isSubmitting, setIsSubmitting] = useState(false);

    // 2. Lấy thông tin User đã đăng nhập (Chứa cả ID và Username)
    const customerInfo = JSON.parse(localStorage.getItem('user')) || {};

    // 3. Kiểm tra tính hợp lệ của dữ liệu đầu vào
    useEffect(() => {
        if (!showtimeId || !selectedSeats || selectedSeats.length === 0) {
            alert("Dữ liệu đặt vé không hợp lệ. Vui lòng chọn ghế lại!");
            navigate('/');
        }
    }, [showtimeId, selectedSeats, navigate]);

    const handlePayment = async () => {
        if (isSubmitting) return;
        setIsSubmitting(true);
        
        try {
            if (paymentMethod === 'VNPAY') {
                // Bước A: Tạo yêu cầu thanh toán sang VNPAY
                const res = await axios.get('/payment/create-payment', {
                    params: {
                        amount: totalAmount,
                        orderInfo: `ICA_Cinema_Payment_Showtime_${showtimeId}`
                    }
                });

                // Xử lý dữ liệu trả về từ axiosClient (Fix trường hợp axios tự bóc data hoặc không)
                const finalData = res.data ? res.data : res;

                if (finalData && finalData.status === 'OK' && finalData.url) {
                    
                    // Bước B: LƯU DỮ LIỆU TẠM THỜI CHUẨN DTO (QUAN TRỌNG)
                    // Chú ý: customerId phải là ID thực của bảng Customer trong DB
                    const bookingToSave = {
                        showtimeId: Number(showtimeId),
                        customerId: customerInfo.id || customerInfo.username, 
                        chairRoomIds: selectedSeats.map(seat => Number(seat.id)), // Đổi từ seatIds thành chairRoomIds
                        totalPrice: Number(totalAmount),
                        movieName: movieName,
                        showtimeDateTime: showtimeDateTime,
                        note: `Thanh toán: ${movieName}`
                    };

                    sessionStorage.setItem('pendingBooking', JSON.stringify(bookingToSave));

                    // Bước C: Chuyển hướng sang trang cổng thanh toán VNPAY
                    window.location.assign(finalData.url);
                } else {
                    console.error("Lỗi cấu trúc phản hồi VNPAY:", finalData);
                    alert("Máy chủ không trả về liên kết thanh toán hợp lệ!");
                }
            } else {
                // Logic cho thanh toán tiền mặt (Nếu cần triển khai sau)
                alert("Phương thức thanh toán này hiện đang được tích hợp!");
            }
        } catch (error) {
            console.error("Lỗi quy trình thanh toán:", error);
            const errorMsg = error.response?.data?.message || "Lỗi kết nối hệ thống thanh toán!";
            alert(errorMsg);
        } finally {
            setIsSubmitting(false);
        }
    };

    if (!showtimeId) return null;

    return (
        <div className="min-h-screen bg-[#09090b] text-white p-4 md:p-8 font-sans selection:bg-blue-500/30">
            <div className="max-w-5xl mx-auto">
                <button 
                    onClick={() => navigate(-1)}
                    className="flex items-center gap-2 text-zinc-500 hover:text-white mb-8 transition-all uppercase text-[10px] font-black tracking-[0.2em] group"
                >
                    <ChevronLeft size={16} className="group-hover:-translate-x-1 transition-transform"/> Quay lại chọn ghế
                </button>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-8 items-start">
                    {/* BÊN TRÁI: THÔNG TIN KHÁCH & PHƯƠNG THỨC */}
                    <div className="lg:col-span-2 space-y-6">
                        <div className="bg-zinc-900/50 border border-zinc-800 p-8 rounded-[2.5rem] shadow-2xl backdrop-blur-md">
                            <div className="flex items-center gap-3 mb-8 text-blue-500">
                                <ShieldCheck size={28} />
                                <h2 className="text-2xl font-black uppercase italic tracking-tighter">Xác nhận thanh toán</h2>
                            </div>

                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6 p-6 bg-black/40 rounded-3xl border border-zinc-800/50 mb-10">
                                <div>
                                    <p className="text-[10px] uppercase font-black text-zinc-500 mb-1 tracking-widest">Chủ tài khoản</p>
                                    <p className="font-bold text-zinc-200 text-lg uppercase">{customerInfo.name || customerInfo.username || 'Khách vãng lai'}</p>
                                </div>
                                <div>
                                    <p className="text-[10px] uppercase font-black text-zinc-500 mb-1 tracking-widest">Email đăng ký</p>
                                    <p className="font-bold text-zinc-400 truncate">{customerInfo.email || 'N/A'}</p>
                                </div>
                            </div>

                            <h3 className="text-xs font-black uppercase text-zinc-500 mb-5 tracking-[0.3em] ml-2">Chọn phương thức</h3>
                            <div className="space-y-4">
                                <PaymentOption 
                                    id="VNPAY" 
                                    label="Cổng thanh toán VNPAY" 
                                    subLabel="Hỗ trợ Thẻ nội địa, Visa, Master, QR Pay"
                                    icon={<CreditCard size={24} className="text-blue-500" />} 
                                    selected={paymentMethod} 
                                    onSelect={setPaymentMethod} 
                                />
                                <PaymentOption 
                                    id="CASH" 
                                    label="Tiền mặt tại quầy" 
                                    subLabel="Vui lòng thanh toán 15 phút trước giờ chiếu"
                                    icon={<Banknote size={24} className="text-emerald-500" />} 
                                    selected={paymentMethod} 
                                    onSelect={setPaymentMethod} 
                                />
                            </div>
                        </div>
                    </div>

                    {/* BÊN PHẢI: TÓM TẮT HÓA ĐƠN */}
                    <div className="sticky top-8 space-y-6">
                        <div className="bg-zinc-900 border border-zinc-800 p-8 rounded-[2.5rem] shadow-2xl relative overflow-hidden">
                            <div className="absolute top-0 left-0 w-full h-1.5 bg-linear-to-r from-blue-600 to-indigo-600"></div>
                            
                            <h2 className="text-sm font-black uppercase italic text-zinc-500 mb-8 tracking-widest">Chi tiết giao dịch</h2>
                            
                            <div className="space-y-6 mb-10">
                                <div>
                                    <p className="text-[10px] uppercase font-bold text-zinc-600 tracking-widest mb-1">Phim đã chọn</p>
                                    <p className="font-black text-white text-xl leading-tight uppercase italic">{movieName}</p>
                                </div>
                                
                                <div className="space-y-3 p-4 bg-black/30 rounded-2xl border border-zinc-800/50">
                                    <div className="flex justify-between text-xs">
                                        <span className="text-zinc-500 uppercase font-bold">Suất chiếu:</span>
                                        <span className="text-zinc-200 font-black">{showtimeDateTime}</span>
                                    </div>
                                    <div className="flex justify-between text-xs">
                                        <span className="text-zinc-500 uppercase font-bold">Vị trí ghế:</span>
                                        <span className="text-blue-500 font-black tracking-widest">
                                            {selectedSeats?.map(s => s.chairName || s.number || s.id).join(', ')}
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <div className="pt-6 border-t border-dashed border-zinc-800 mb-10">
                                <div className="flex justify-between items-end">
                                    <span className="text-[10px] font-black text-zinc-500 uppercase tracking-widest">Tổng thanh toán</span>
                                    <span className="text-4xl font-black text-blue-500 tracking-tighter drop-shadow-[0_0_15px_rgba(59,130,246,0.3)]">
                                        {totalAmount?.toLocaleString()}đ
                                    </span>
                                </div>
                            </div>

                            <button
                                onClick={handlePayment}
                                disabled={isSubmitting}
                                className="w-full bg-blue-600 hover:bg-blue-500 disabled:bg-zinc-800 text-white py-5 rounded-2xl font-black uppercase text-xs tracking-[0.2em] transition-all shadow-xl shadow-blue-500/20 active:scale-95 flex items-center justify-center gap-3 group"
                            >
                                {isSubmitting ? (
                                    <Loader2 className="animate-spin" size={20} />
                                ) : (
                                    <>
                                        {paymentMethod === 'VNPAY' ? 'Tiến hành thanh toán' : 'Xác nhận đặt vé'}
                                        <ChevronLeft size={16} className="rotate-180 group-hover:translate-x-1 transition-transform" />
                                    </>
                                )}
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

const PaymentOption = ({ id, label, subLabel, icon, selected, onSelect }) => {
    const isSelected = selected === id;
    return (
        <label 
            className={`flex items-center gap-5 p-6 rounded-[1.5rem] border-2 cursor-pointer transition-all duration-300 ${
                isSelected 
                ? 'border-blue-600 bg-blue-600/5 shadow-[0_0_20px_rgba(37,99,235,0.1)]' 
                : 'border-zinc-800 bg-black/20 hover:border-zinc-700 hover:bg-zinc-800/30'
            }`}
        >
            <input type="radio" className="hidden" name="method" checked={isSelected} onChange={() => onSelect(id)} />
            <div className={`p-4 rounded-2xl transition-colors ${isSelected ? 'bg-blue-600 text-white' : 'bg-zinc-800 text-zinc-400'}`}>
                {icon}
            </div>
            <div>
                <p className={`font-black uppercase text-sm tracking-widest ${isSelected ? 'text-white' : 'text-zinc-400'}`}>{label}</p>
                <p className="text-[10px] text-zinc-500 font-bold mt-0.5">{subLabel}</p>
            </div>
            <div className={`ml-auto w-5 h-5 rounded-full border-2 flex items-center justify-center transition-all ${isSelected ? 'border-blue-600 bg-blue-600' : 'border-zinc-700'}`}>
                {isSelected && <div className="w-2 h-2 bg-white rounded-full"></div>}
            </div>
        </label>
    );
};

export default PaymentPage;