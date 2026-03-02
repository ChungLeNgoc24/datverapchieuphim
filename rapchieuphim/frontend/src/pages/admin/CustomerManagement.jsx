import React, { useState, useEffect, useMemo, useCallback } from 'react';
import { Search, Mail, Phone, Loader2, Trash2, Edit, User, ShieldCheck } from 'lucide-react';
import axios from 'axios';

const CustomerManagement = () => {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");

  // 1. Cấu hình API
  const api = useMemo(() => axios.create({
    baseURL: 'http://localhost:8080/api/customers',
    headers: {
      'Authorization': `Bearer ${localStorage.getItem('token')}` 
    }
  }), []);

  // 2. Hàm lấy danh sách - Đã bọc useCallback để fix lỗi exhaustive-deps
  const fetchCustomers = useCallback(async () => {
    try {
      setLoading(true);
      const response = await api.get(''); 
      setCustomers(response.data);
    } catch (error) {
      console.error("Lỗi truy cập API Admin:", error);
    } finally {
      setLoading(false);
    }
  }, [api]);

  useEffect(() => {
    fetchCustomers();
  }, [fetchCustomers]); // Đã thêm fetchCustomers vào dependency array

  // 3. Hàm xóa
  const handleDelete = async (id) => {
    if (window.confirm("Hành động này không thể hoàn tác. Xóa khách hàng này?")) {
      try {
        await api.delete(`/${id}`); 
        setCustomers(prev => prev.filter(c => c.id !== id));
        alert("Đã xóa khách hàng thành công!");
      } catch (error) {
        // FIX: Sử dụng biến error để hết lỗi no-unused-vars
        console.error("Lỗi khi xóa khách hàng:", error);
        alert("Bạn không có quyền Admin để thực hiện thao tác này.");
      }
    }
  };

  // 4. Tìm kiếm tại Frontend
  const filteredCustomers = useMemo(() => {
    return customers.filter(customer => 
      customer.fullName?.toLowerCase().includes(searchTerm.toLowerCase()) || 
      customer.id?.toLowerCase().includes(searchTerm.toLowerCase())
    );
  }, [customers, searchTerm]);

  return (
    <div className="p-6 bg-[#09090b] min-h-screen text-zinc-100">
      <div className="flex justify-between items-end mb-8 border-b border-zinc-800 pb-6">
        <div>
          <div className="flex items-center gap-2 text-blue-500 mb-2">
            <ShieldCheck size={18} />
            <span className="text-xs font-bold uppercase tracking-widest">Admin Control Panel</span>
          </div>
          <h1 className="text-3xl font-black uppercase tracking-tight">
            Quản Lý <span className="text-zinc-500">Người Dùng</span>
          </h1>
        </div>
        <div className="text-right">
          <p className="text-zinc-500 text-xs">Tổng cộng: {customers.length} tài khoản</p>
        </div>
      </div>

      <div className="mb-6 relative max-w-md">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" size={18} />
        <input 
          type="text" 
          placeholder="Tìm theo ID hoặc tên khách hàng..." 
          className="w-full bg-zinc-900 border border-zinc-800 rounded-xl py-2.5 pl-10 pr-4 focus:border-blue-500 outline-none transition-all text-sm"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
        />
      </div>

      <div className="bg-zinc-900/50 border border-zinc-800 rounded-2xl overflow-hidden">
        {loading ? (
          <div className="py-20 flex flex-col items-center gap-3">
            <Loader2 className="animate-spin text-blue-500" />
            <span className="text-zinc-500 text-sm italic">Đang tải danh sách từ cơ sở dữ liệu...</span>
          </div>
        ) : (
          <table className="w-full text-left">
            <thead>
              <tr className="bg-zinc-800/50 border-b border-zinc-800">
                <th className="px-6 py-4 text-[11px] font-black uppercase text-zinc-500">ID KHÁCH HÀNG</th>
                <th className="px-6 py-4 text-[11px] font-black uppercase text-zinc-500">THÔNG TIN CHI TIẾT</th>
                <th className="px-6 py-4 text-[11px] font-black uppercase text-zinc-500">LIÊN LẠC</th>
                <th className="px-6 py-4 text-[11px] font-black uppercase text-zinc-500 text-right">THAO TÁC</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-zinc-800">
              {filteredCustomers.map((customer) => (
                <tr key={customer.id} className="hover:bg-zinc-800/30 transition-all group">
                  <td className="px-6 py-4">
                    <span className="font-mono text-blue-500 text-xs font-bold">{customer.id}</span>
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex items-center gap-3">
                      <div className="w-9 h-9 rounded-full bg-zinc-800 flex items-center justify-center text-zinc-400 group-hover:bg-blue-600/20 group-hover:text-blue-500 transition-all">
                        <User size={16} />
                      </div>
                      <span className="font-bold text-sm uppercase">{customer.fullName}</span>
                    </div>
                  </td>
                  <td className="px-6 py-4">
                    <div className="space-y-1">
                      <div className="flex items-center gap-2 text-xs text-zinc-400">
                        <Mail size={12} /> {customer.email}
                      </div>
                      <div className="flex items-center gap-2 text-xs text-zinc-400">
                        <Phone size={12} /> {customer.phone}
                      </div>
                    </div>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex justify-end gap-3">
                      <button className="text-zinc-500 hover:text-white transition-colors">
                        <Edit size={16} />
                      </button>
                      <button 
                        onClick={() => handleDelete(customer.id)}
                        className="text-zinc-500 hover:text-red-500 transition-colors"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default CustomerManagement;