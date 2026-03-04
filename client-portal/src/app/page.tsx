"use client";

import { useState } from "react";
import OrderForm from "@/components/OrderForm";
import TrackingDashboard from "@/components/TrackingDashboard";
import { Zap } from "lucide-react";

export default function Home() {
  const [activeOrderId, setActiveOrderId] = useState<string>("");

  return (
    <main className="min-h-screen bg-slate-950 text-slate-200 selection:bg-indigo-500/30 font-sans relative">
      <div className="absolute inset-0 bg-[url('https://grainy-gradients.vercel.app/noise.svg')] opacity-20 pointer-events-none mix-blend-overlay" />
      <div className="absolute top-[-10%] left-[-10%] w-[40%] h-[40%] bg-indigo-600/20 blur-[120px] rounded-full pointer-events-none" />
      <div className="absolute bottom-[-10%] right-[-10%] w-[40%] h-[40%] bg-purple-600/20 blur-[120px] rounded-full pointer-events-none" />

      <div className="max-w-7xl mx-auto px-4 py-12 relative z-10">
        <header className="mb-12 text-center md:text-left">
          <h1 className="text-4xl md:text-5xl font-extrabold tracking-tight text-transparent bg-clip-text bg-gradient-to-r from-indigo-400 to-purple-400 flex items-center justify-center md:justify-start gap-3">
            <Zap className="text-indigo-400" size={40} />
            SwiftLogistics Portal
          </h1>
          <p className="mt-4 text-slate-400 text-lg max-w-2xl">
            Real-time delivery orchestration powered by Apache Camel, RabbitMQ, and React WebSockets.
          </p>
        </header>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-stretch h-[calc(100vh-12rem)] min-h-[600px]">
          <div className="lg:col-span-5 h-full">
            <OrderForm onOrderSubmitted={(id) => setActiveOrderId(id)} />
          </div>
          <div className="lg:col-span-7 h-full">
            <TrackingDashboard activeOrderId={activeOrderId} />
          </div>
        </div>
      </div>
    </main>
  );
}
