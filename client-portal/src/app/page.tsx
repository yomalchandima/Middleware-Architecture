"use client";

import { useState, useEffect } from "react";
import OrderForm from "@/components/OrderForm";
import TrackingDashboard from "@/components/TrackingDashboard";
import { Package } from "lucide-react";

export default function Home() {
  const [activeOrderId, setActiveOrderId] = useState<string>("");

  return (
    <main className="min-h-screen bg-slate-50 text-slate-800 relative z-0">

      {/* ── Minimal Header ── */}
      <header className="relative z-10 bg-white border-b border-slate-200">
        <div className="max-w-screen-2xl mx-auto px-6 py-4 flex items-center justify-between gap-4">

          {/* Logo */}
          <div className="flex items-center gap-3">
            <div className="relative">
              <div className="w-10 h-10 bg-blue-50 border border-blue-100 rounded-xl flex items-center justify-center">
                <Package className="w-5 h-5 text-blue-600" strokeWidth={2} />
              </div>
              <div className="absolute -bottom-0.5 -right-0.5 w-3 h-3 bg-emerald-500 rounded-full border-[2.5px] border-white live-dot" />
            </div>
            <div>
              <h1 className="text-xl font-extrabold tracking-tight text-slate-900 leading-none">SwiftLogistics</h1>
              <p className="text-[11px] font-semibold text-slate-500 tracking-wider uppercase mt-1">Order Console</p>
            </div>
          </div>



          {/* Right — Clock */}
          <div className="text-right hidden sm:block">
            <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest leading-none">Local Time</p>
            <LiveClock />
          </div>
        </div>
      </header>

      {/* ── Main Layout ── */}
      <div className="max-w-screen-2xl mx-auto px-6 py-8">
        <div className="grid grid-cols-1 xl:grid-cols-[400px_1fr] gap-8 items-start">
          <OrderForm onOrderSubmitted={(id) => setActiveOrderId(id)} />
          <TrackingDashboard activeOrderId={activeOrderId} />
        </div>
      </div>
    </main>
  );
}

function LiveClock() {
  const [time, setTime] = useState("");
  useEffect(() => {
    const fmt = () => new Date().toLocaleTimeString("en-US", { hour12: false });
    setTime(fmt());
    const id = setInterval(() => setTime(fmt()), 1000);
    return () => clearInterval(id);
  }, []);
  return <p className="text-sm font-mono text-slate-700 font-semibold mt-1">{time}</p>;
}
