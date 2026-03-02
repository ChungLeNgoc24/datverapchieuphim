import React, { useEffect, useState, useRef } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import axios from '../api/axiosClient';
import { CheckCircle2, XCircle, Loader2 } from 'lucide-react';

const PaymentReturn = () => {
    const location = useLocation();
    const navigate = useNavigate();
    const [status, setStatus] = useState('loading'); // Trạng thái mặc định là đang xử lý
    const [msg, setMsg] = useState('');
    
    // Sử dụng useRef để chặn Strict Mode gọi API 2 lần gây lỗi logic/deadlock
    const hasCalledConfirm = useRef(false);

    useEffect(() => {
        const verifyAndConfirm = async () => {
            if (hasCalledConfirm.current) return;

            try {
                // 1. Lấy dữ liệu tạm thời
                const pendingData = sessionStorage.getItem('pendingBooking');
                if (!pendingData) {
                    setStatus('fail');
                    setMsg('Không tìm thấy thông tin đặt vé tạm thời. Phiên làm việc đã hết hạn.');
                    return;
                }

                const pendingBooking = JSON.parse(pendingData);
                const params = new URLSearchParams(location.search);
                const vnpResponseCode = params.get('vnp_ResponseCode');
                const vnpTransactionNo = params.get('vnp_TransactionNo');

                // 2. Kiểm tra mã phản hồi từ VNPAY TRƯỚC
                if (vnpResponseCode !== '00') {
                    setStatus('fail');
                    setMsg('Giao dịch VNPAY không thành công hoặc đã bị người dùng hủy.');
                    return;
                }

                // 3. Đánh dấu bắt đầu gọi API để tránh gọi trùng lặp
                hasCalledConfirm.current = true;

                // 4. Gọi API xác thực chữ ký tại Backend
                // Lưu ý: Chỉ khi Backend báo 'success' thì mới tiến hành bước tiếp theo
                const res = await axios.get(`/payment/vnpay-callback${location.search}`);
                
                const isVerified = res?.status?.toLowerCase() === 'success' || res.data?.status?.toLowerCase() === 'success';

                if (isVerified) {
                    // 5. Chuẩn hóa dữ liệu gửi lên Confirm (Đảm bảo đúng kiểu dữ liệu Backend cần)
                    const finalData = {
                        showtimeId: Number(pendingBooking.showtimeId),
                        customerId: String(pendingBooking.customerId),
                        chairRoomIds: (pendingBooking.chairRoomIds || []).map(id => Number(id)),
                        totalPrice: Number(pendingBooking.totalPrice),
                        paymentMethod: 'VNPAY', 
                        transactionId: vnpTransactionNo,
                        note: pendingBooking.note || "Thanh toán qua VNPAY"
                    };

                    // 6. GỌI API CONFIRM CHỐT ĐƠN
                    // Nếu Backend quăng lỗi 500 (Deadlock), nó sẽ nhảy xuống khối catch
                    await axios.post('/bookings/confirm', finalData);

                    // CHỈ SET SUCCESS KHI API CONFIRM ĐÃ CHẠY XONG KHÔNG LỖI
                    setStatus('success');
                    setMsg('Thanh toán thành công! Chỗ ngồi của bạn đã được xác nhận chính thức.');
                    sessionStorage.removeItem('pendingBooking');
                } else {
                    setStatus('fail');
                    setMsg(res?.message || res.data?.message || 'Xác thực chữ ký VNPAY thất bại.');
                }
            } catch (error) {
                console.error("Lỗi xác thực & khóa ghế:", error);
                setStatus('fail');
                
                const backendErrorMsg = error.response?.data?.message || error.response?.data;
                
                if (error.response?.status === 403) {
                    setMsg("Lỗi phân quyền (403). Vui lòng đăng nhập lại.");
                } else if (error.response?.status === 500) {
                    // Thông báo lỗi Deadlock hoặc lỗi hệ thống
                    setMsg("Hệ thống đang bận xử lý giao dịch khác. Vui lòng kiểm tra lịch sử đặt vé hoặc liên hệ hỗ trợ.");
                } else {
                    setMsg(typeof backendErrorMsg === 'string' ? backendErrorMsg : "Lỗi hệ thống khi cập nhật vé.");
                }
            }
        };

        verifyAndConfirm();
    }, [location.search]); // Chỉ phụ thuộc vào URL search params

    return (
        <div className="min-h-screen bg-[#09090b] flex items-center justify-center p-4 text-white">
            <div className="bg-zinc-900 border border-zinc-800 p-10 rounded-[2.5rem] shadow-2xl max-w-md w-full text-center">
                {status === 'loading' ? (
                    <div className="flex flex-col items-center gap-4">
                        <Loader2 className="animate-spin text-blue-500" size={48} />
                        <p className="text-zinc-500 font-black uppercase text-[10px] tracking-widest">
                            Đang xác thực giao dịch & khóa ghế...
                        </p>
                    </div>
                ) : status === 'success' ? (
                    <>
                        <div className="w-20 h-20 bg-emerald-500/10 rounded-full flex items-center justify-center mx-auto mb-6">
                            <CheckCircle2 className="text-emerald-500" size={40} />
                        </div>
                        <h2 className="text-2xl font-black text-white uppercase italic mb-2 tracking-tighter">
                            Đặt vé thành công!
                        </h2>
                        <p className="text-zinc-400 text-sm mb-8 leading-relaxed">{msg}</p>
                        <button 
                            onClick={() => navigate('/history')} 
                            className="w-full bg-blue-600 hover:bg-blue-500 text-white py-4 rounded-2xl font-black uppercase text-[10px] tracking-widest transition-all shadow-xl shadow-blue-500/20"
                        >
                            Xem lịch sử đặt vé
                        </button>
                    </>
                ) : (
                    <>
                        <div className="w-20 h-20 bg-red-500/10 rounded-full flex items-center justify-center mx-auto mb-6">
                            <XCircle className="text-red-500" size={40} />
                        </div>
                        <h2 className="text-2xl font-black text-white uppercase italic mb-2 tracking-tighter">
                            Thanh toán thất bại
                        </h2>
                        <p className="text-zinc-400 text-sm mb-8 leading-relaxed">{msg}</p>
                        <div className="flex flex-col gap-3">
                            <button 
                                onClick={() => navigate('/history')} 
                                className="w-full bg-zinc-800 hover:bg-zinc-700 text-white py-4 rounded-2xl font-black uppercase text-[10px] tracking-widest transition-all"
                            >
                                Kiểm tra lại lịch sử
                            </button>
                            <button 
                                onClick={() => navigate('/')} 
                                className="w-full text-zinc-500 hover:text-white text-[10px] font-black uppercase tracking-widest transition-all"
                            >
                                Quay lại trang chủ
                            </button>
                        </div>
                    </>
                )}
            </div>
        </div>
    );
};

export default PaymentReturn;