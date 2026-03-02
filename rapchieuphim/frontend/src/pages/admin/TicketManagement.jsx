import React, { useState } from 'react';
import { Search, Filter, Download, Ticket as TicketIcon, Eye } from 'lucide-react';

const TicketManagement = () => {
  const [tickets] = useState([
    { id: 'TIC-8821', customer: 'Lê Cao Cường', movie: 'Siêu Chiến Binh 1', showtime: '19:00 - 20/10', seat: 'G12, G13', price: '180.000đ', status: 'Success' },
    { id: 'TIC-8822', customer: 'Nguyễn Văn A', movie: 'Avatar 2', showtime: '20:30 - 20/10', seat: 'A05', price: '90.000đ', status: 'Pending' },
    { id: 'TIC-8823', customer: 'Trần Thị B', movie: 'Conan', showtime: '14:00 - 21/10', seat: 'C01', price: '75.000đ', status: 'Cancelled' },
  ]);

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-black text-white uppercase italic tracking-tighter">
            Quản Lý <span className="text-blue-500">Vé Đã Bán</span>
          </h2>
          <p className="text-zinc-500 text-sm">Theo dõi doanh thu và lịch sử đặt vé của khách hàng.</p>
        </div>
        <button className="flex items-center gap-2 bg-zinc-800 hover:bg-zinc-700 text-white px-4 py-2 rounded-xl transition-all border border-zinc-700 text-sm font-bold">
          <Download className="w-4 h-4 text-blue-500" /> Xuất Excel
        </button>
      </div>

      {/* Stats Bar */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-zinc-900 border border-zinc-800 p-4 rounded-2xl">
          <p className="text-zinc-500 text-xs font-bold uppercase tracking-widest">Tổng doanh thu</p>
          <p className="text-2xl font-black text-white mt-1">12.500.000đ</p>
        </div>
        <div className="bg-zinc-900 border border-zinc-800 p-4 rounded-2xl">
          <p className="text-zinc-500 text-xs font-bold uppercase tracking-widest">Vé hôm nay</p>
          <p className="text-2xl font-black text-blue-500 mt-1">48 vé</p>
        </div>
        <div className="bg-zinc-900 border border-zinc-800 p-4 rounded-2xl">
          <p className="text-zinc-500 text-xs font-bold uppercase tracking-widest">Tỷ lệ lấp đầy</p>
          <p className="text-2xl font-black text-green-500 mt-1">85%</p>
        </div>
      </div>

      {/* Filter & Table */}
      <div className="bg-zinc-900/50 border border-zinc-800 rounded-2xl overflow-hidden">
        <div className="p-4 border-b border-zinc-800 flex flex-col md:flex-row gap-4 justify-between">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-zinc-500" />
            <input 
              type="text" 
              placeholder="Tìm theo mã vé, tên khách..." 
              className="w-full bg-black border border-zinc-800 rounded-xl py-2 pl-10 pr-4 text-sm focus:outline-none focus:border-blue-500 transition-colors"
            />
          </div>
          <div className="flex gap-2">
            <button className="p-2 bg-black border border-zinc-800 rounded-xl text-zinc-400 hover:text-white"><Filter className="w-5 h-5" /></button>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead>
              <tr className="text-zinc-500 border-b border-zinc-800">
                <th className="px-6 py-4 font-bold uppercase text-xs">Mã Vé</th>
                <th className="px-6 py-4 font-bold uppercase text-xs">Khách Hàng</th>
                <th className="px-6 py-4 font-bold uppercase text-xs">Phim</th>
                <th className="px-6 py-4 font-bold uppercase text-xs">Suất Chiếu</th>
                <th className="px-6 py-4 font-bold uppercase text-xs">Ghế</th>
                <th className="px-6 py-4 font-bold uppercase text-xs">Trạng Thái</th>
                <th className="px-6 py-4 font-bold uppercase text-xs">Thao Tác</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-zinc-800/50">
              {tickets.map((ticket) => (
                <tr key={ticket.id} className="hover:bg-zinc-800/30 transition-colors group">
                  <td className="px-6 py-4 font-mono text-blue-500 font-bold">{ticket.id}</td>
                  <td className="px-6 py-4 font-bold text-white">{ticket.customer}</td>
                  <td className="px-6 py-4">{ticket.movie}</td>
                  <td className="px-6 py-4 text-zinc-400">{ticket.showtime}</td>
                  <td className="px-6 py-4 font-bold">{ticket.seat}</td>
                  <td className="px-6 py-4">
                    <span className={`px-3 py-1 rounded-full text-[10px] font-black uppercase tracking-tighter ${
                      ticket.status === 'Success' ? 'bg-green-500/10 text-green-500' :
                      ticket.status === 'Pending' ? 'bg-yellow-500/10 text-yellow-500' :
                      'bg-red-500/10 text-red-500'
                    }`}>
                      {ticket.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="p-2 hover:bg-blue-500/20 rounded-lg transition-colors group">
                      <Eye className="w-4 h-4 text-zinc-500 group-hover:text-blue-500" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default TicketManagement;