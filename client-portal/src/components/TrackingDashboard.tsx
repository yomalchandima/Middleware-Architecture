"use client";

import { useEffect, useState, useRef } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { Inbox, Building2, Map as MapIcon, PackageCheck, Rocket, Search } from "lucide-react";

interface TrackingEvent {
    orderId: string;
    status: string;
    description: string;
    location: string;
    timestamp: string;
    cmsReference?: string;
    rosRouteId?: string;
    wmsTrackingId?: string;
}

interface OrderPipeline {
    orderId: string;
    receivedAt: string;
    events: TrackingEvent[];
    latest: TrackingEvent;
}

interface TrackingDashboardProps {
    activeOrderId?: string;
}

// ── Pipeline stage configuration ──────────────────────────────────────────────
const STAGES = [
    {
        id: "received",
        label: "Order Received",
        sublabel: "ESB intake",
        icon: <Inbox size={16} strokeWidth={2} />,
        colorClass: {
            bg: "bg-blue-50",
            border: "border-blue-200",
            text: "text-blue-700",
            glow: "shadow-[0_0_12px_rgba(59,130,246,0.15)] ring-2 ring-blue-100",
            bar: "bg-blue-500",
            iconColor: "text-blue-600"
        },
    },
    {
        id: "cms",
        label: "CMS Registered",
        sublabel: "SOAP/XML",
        icon: <Building2 size={16} strokeWidth={2} />,
        colorClass: {
            bg: "bg-violet-50",
            border: "border-violet-200",
            text: "text-violet-700",
            glow: "shadow-[0_0_12px_rgba(139,92,246,0.15)] ring-2 ring-violet-100",
            bar: "bg-violet-500",
            iconColor: "text-violet-600"
        },
    },
    {
        id: "ros",
        label: "Route Optimised",
        sublabel: "REST/JSON",
        icon: <MapIcon size={16} strokeWidth={2} />,
        colorClass: {
            bg: "bg-cyan-50",
            border: "border-cyan-200",
            text: "text-cyan-700",
            glow: "shadow-[0_0_12px_rgba(6,182,212,0.15)] ring-2 ring-cyan-100",
            bar: "bg-cyan-500",
            iconColor: "text-cyan-600"
        },
    },
    {
        id: "wms",
        label: "Warehouse Confirmed",
        sublabel: "TCP/IP",
        icon: <PackageCheck size={16} strokeWidth={2} />,
        colorClass: {
            bg: "bg-orange-50",
            border: "border-orange-200",
            text: "text-orange-700",
            glow: "shadow-[0_0_12px_rgba(249,115,22,0.15)] ring-2 ring-orange-100",
            bar: "bg-orange-500",
            iconColor: "text-orange-600"
        },
    },
    {
        id: "ready",
        label: "Ready to Deliver",
        sublabel: "All systems confirmed",
        icon: <Rocket size={16} strokeWidth={2} />,
        colorClass: {
            bg: "bg-emerald-50",
            border: "border-emerald-200",
            text: "text-emerald-700",
            glow: "shadow-[0_0_12px_rgba(16,185,129,0.15)] ring-2 ring-emerald-100",
            bar: "bg-emerald-500",
            iconColor: "text-emerald-600"
        },
    },
];

function getStageProgress(pipeline: OrderPipeline): number {
    const ev = pipeline.latest;
    const hasCms = !!ev.cmsReference;
    const hasRos = !!ev.rosRouteId;
    const hasWms = !!ev.wmsTrackingId;
    if (hasCms && hasRos && hasWms) return 4;
    if (hasCms && hasRos) return 3;
    if (hasCms) return 2;
    return 1;
}

export default function TrackingDashboard({ activeOrderId }: TrackingDashboardProps) {
    const [pipelines, setPipelines] = useState<Map<string, OrderPipeline>>(new Map());
    const [connected, setConnected] = useState(false);
    const [searchQuery, setSearchQuery] = useState("");
    const [selectedOrder, setSelectedOrder] = useState<string | null>(null);
    const stompClientRef = useRef<Client | null>(null);
    const [msgCount, setMsgCount] = useState(0);

    useEffect(() => {
        if (activeOrderId) setSelectedOrder(activeOrderId);
    }, [activeOrderId]);

    useEffect(() => {
        const socket = new SockJS("http://localhost:8088/ws");
        const client = new Client({
            webSocketFactory: () => socket,
            reconnectDelay: 5000,
            onConnect: () => {
                setConnected(true);
                client.subscribe("/topic/tracking", (message) => {
                    if (!message.body) return;
                    const event: TrackingEvent = JSON.parse(message.body);
                    setMsgCount((c) => c + 1);
                    setPipelines((prev) => {
                        const next = new Map(prev);
                        const existing = next.get(event.orderId);
                        if (existing) {
                            next.set(event.orderId, {
                                ...existing,
                                events: [event, ...existing.events],
                                latest: event,
                            });
                        } else {
                            next.set(event.orderId, {
                                orderId: event.orderId,
                                receivedAt: event.timestamp,
                                events: [event],
                                latest: event,
                            });
                        }
                        return next;
                    });
                });
            },
            onDisconnect: () => setConnected(false),
            onStompError: (f) => console.error("STOMP error", f),
        });

        client.activate();
        stompClientRef.current = client;
        return () => { client.deactivate(); };
    }, []);

    const allPipelines = Array.from(pipelines.values()).reverse();
    const filtered = searchQuery
        ? allPipelines.filter((p) => p.orderId.toLowerCase().includes(searchQuery.toLowerCase()))
        : allPipelines;

    const selected = selectedOrder ? pipelines.get(selectedOrder) : null;
    const displayPipelines = selected ? [selected, ...filtered.filter((p) => p.orderId !== selectedOrder)] : filtered;

    return (
        <div className="flex flex-col gap-6">

            {/* ── Top status bar ── */}
            <div className="flex items-center gap-4 px-5 py-3.5 rounded-2xl border border-slate-200 bg-white shadow-sm">
                <div className="flex items-center gap-2">
                    <div className={`relative w-2.5 h-2.5 rounded-full ${connected ? "bg-emerald-500 live-dot border border-white" : "bg-red-500"}`} />
                    <span className={`text-xs font-bold font-mono ${connected ? "text-emerald-700" : "text-red-700"}`}>
                        {connected ? "WebSocket Connected" : "Reconnecting..."}
                    </span>
                </div>
                <div className="h-4 w-px bg-slate-200" />
                <span className="text-xs font-semibold text-slate-500">
                    {msgCount} <span className="font-normal text-slate-400">msgs received</span>
                </span>
                <div className="h-4 w-px bg-slate-200" />
                <span className="text-xs font-semibold text-slate-500">
                    {pipelines.size} <span className="font-normal text-slate-400">orders tracked</span>
                </span>
                <div className="ml-auto">
                    <div className="relative">
                        <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 w-4 h-4" />
                        <input
                            type="text"
                            value={searchQuery}
                            onChange={(e) => setSearchQuery(e.target.value)}
                            placeholder="Filter by Order ID..."
                            className="bg-slate-50 border border-slate-200 rounded-lg pl-9 pr-4 py-2 text-[13px] font-medium text-slate-900 placeholder-slate-400 focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 transition-all w-56 shadow-sm focus:bg-white"
                        />
                    </div>
                </div>
            </div>

            {/* ── Empty state ── */}
            {displayPipelines.length === 0 && (
                <div className="rounded-2xl border border-slate-200 bg-white shadow-sm p-24 flex flex-col items-center gap-5">
                    <div className="relative">
                        <div className="w-20 h-20 rounded-3xl bg-slate-50 border border-slate-100 flex items-center justify-center text-slate-300">
                            <Inbox size={40} strokeWidth={1.5} />
                        </div>
                        <div className="absolute inset-0 rounded-3xl border-2 border-slate-200 animate-ping opacity-20" />
                    </div>
                    <div className="text-center">
                        <h3 className="text-slate-800 font-extrabold text-lg mb-1.5">No active orders</h3>
                        <p className="text-slate-500 text-sm">Submit an order using the form to begin tracking ESB pipeline stages.</p>
                    </div>
                </div>
            )}

            {/* ── Order pipeline cards ── */}
            <div className="space-y-6">
                {displayPipelines.map((pipeline, cardIdx) => {
                    const stageIdx = getStageProgress(pipeline);
                    const isActive = pipeline.orderId === selectedOrder;
                    const progressPct = (stageIdx / (STAGES.length - 1)) * 100;

                    return (
                        <div
                            key={pipeline.orderId}
                            onClick={() => setSelectedOrder(pipeline.orderId === selectedOrder ? null : pipeline.orderId)}
                            className={`rounded-2xl border bg-white overflow-hidden cursor-pointer
                transition-all duration-300 transform-gpu
                ${isActive ? "border-blue-300 shadow-lg ring-4 ring-blue-50 scale-[1.01]" : "border-slate-200 shadow-sm hover:border-blue-200 hover:shadow-md"}
                ${cardIdx === 0 ? "slide-in" : ""}`}
                        >
                            {/* Card top bar */}
                            <div className="h-1 w-full bg-slate-100">
                                <div
                                    className={`h-full transition-all duration-1000 ease-out ${stageIdx >= STAGES.length - 1 ? "bg-emerald-500" : "bg-blue-500"
                                        }`}
                                    style={{ width: `${progressPct}%` }}
                                />
                            </div>

                            <div className="p-6">
                                {/* Order header */}
                                <div className="flex items-start justify-between mb-8">
                                    <div className="flex items-center gap-4">
                                        <div className={`w-12 h-12 rounded-xl flex items-center justify-center border-2
                      ${stageIdx >= STAGES.length - 1
                                                ? "bg-emerald-50 border-emerald-100 text-emerald-600"
                                                : "bg-blue-50 border-blue-100 text-blue-600"}`}>
                                            {STAGES[stageIdx].icon}
                                        </div>
                                        <div>
                                            <div className="flex items-center gap-3">
                                                <span className="text-lg font-extrabold text-slate-900 tracking-tight">{pipeline.orderId}</span>
                                                <span className={`text-[10px] uppercase font-bold px-2 py-0.5 rounded-full border
                          ${stageIdx >= STAGES.length - 1
                                                        ? "bg-emerald-50 border-emerald-200 text-emerald-700"
                                                        : "bg-blue-50 border-blue-200 text-blue-700"}`}>
                                                    {stageIdx >= STAGES.length - 1 ? "READY" : "PROCESSING"}
                                                </span>
                                            </div>
                                            <p className="text-xs font-semibold text-slate-400 mt-1">
                                                {new Date(pipeline.receivedAt).toLocaleTimeString()} <span className="mx-1 text-slate-300">·</span> {STAGES[stageIdx].label}
                                            </p>
                                        </div>
                                    </div>
                                    <div className="text-right">
                                        <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest leading-none mb-1">Progress</p>
                                        <p className={`text-xl font-black ${stageIdx >= STAGES.length - 1 ? "text-emerald-500" : "text-blue-500"}`}>
                                            {stageIdx}/{STAGES.length - 1}
                                        </p>
                                    </div>
                                </div>

                                {/* ── Pipeline steps ── */}
                                <div className="flex items-start justify-between relative px-2">
                                    {/* Connector lines behind nodes */}
                                    <div className="absolute top-5 left-10 right-10 h-[3px] bg-slate-100 rounded-full" />

                                    {/* Active progress bar behind nodes */}
                                    <div
                                        className={`absolute top-5 left-10 h-[3px] transition-all duration-1000 rounded-full
                      ${stageIdx >= STAGES.length - 1 ? "bg-emerald-400" : "bg-blue-400"}`}
                                        style={{ width: `calc(${(progressPct / 100) * 100}% - 5rem)` }}
                                    />

                                    {STAGES.map((stage, idx) => {
                                        const done = idx <= stageIdx;
                                        const active = idx === stageIdx;
                                        const c = stage.colorClass;

                                        return (
                                            <div key={stage.id} className="flex flex-col items-center relative z-10 w-20">
                                                {/* Stage node */}
                                                <div className={`w-10 h-10 rounded-full border-[3px] flex items-center justify-center bg-white
                          transition-all duration-500 text-sm relative
                          ${done
                                                        ? `${c.border} ${active ? c.glow : ""}`
                                                        : "border-slate-200"
                                                    }`}>
                                                    {done ? (
                                                        <span className={c.iconColor}>{stage.icon}</span>
                                                    ) : (
                                                        <span className="text-[11px] font-black text-slate-300">{idx + 1}</span>
                                                    )}
                                                    {active && (
                                                        <div className={`absolute inset-[-6px] rounded-full border-2 ${c.border} animate-ping opacity-30`} />
                                                    )}
                                                </div>

                                                {/* Stage label */}
                                                <div className="mt-3 text-center">
                                                    <p className={`text-[11px] font-bold leading-tight ${done ? "text-slate-800" : "text-slate-400"}`}>
                                                        {stage.label}
                                                    </p>
                                                    <p className={`text-[10px] font-semibold mt-0.5 leading-tight ${done ? "text-slate-500" : "text-slate-300"} hidden xl:block`}>
                                                        {stage.sublabel}
                                                    </p>
                                                </div>
                                            </div>
                                        );
                                    })}
                                </div>

                                {/* ── Mock system reference IDs ── */}
                                {(pipeline.latest.cmsReference || pipeline.latest.rosRouteId || pipeline.latest.wmsTrackingId) && (
                                    <div className="mt-8 pt-5 border-t border-slate-100 grid grid-cols-3 gap-4">
                                        {/* CMS */}
                                        <div className={`rounded-xl px-4 py-3 border ${pipeline.latest.cmsReference ? "bg-violet-50 border-violet-100" : "bg-slate-50 border-slate-100"}`}>
                                            <div className="flex items-center gap-1.5 mb-1">
                                                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">CMS Reg</span>
                                            </div>
                                            <p className={`text-[13px] font-bold font-mono truncate ${pipeline.latest.cmsReference ? "text-violet-700" : "text-slate-400 font-normal"}`}>
                                                {pipeline.latest.cmsReference || "Pending..."}
                                            </p>
                                        </div>

                                        {/* ROS */}
                                        <div className={`rounded-xl px-4 py-3 border ${pipeline.latest.rosRouteId ? "bg-cyan-50 border-cyan-100" : "bg-slate-50 border-slate-100"}`}>
                                            <div className="flex items-center gap-1.5 mb-1">
                                                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">ROS Route</span>
                                            </div>
                                            <p className={`text-[13px] font-bold font-mono truncate ${pipeline.latest.rosRouteId ? "text-cyan-700" : "text-slate-400 font-normal"}`}>
                                                {pipeline.latest.rosRouteId || "Pending..."}
                                            </p>
                                        </div>

                                        {/* WMS */}
                                        <div className={`rounded-xl px-4 py-3 border ${pipeline.latest.wmsTrackingId ? "bg-orange-50 border-orange-100" : "bg-slate-50 border-slate-100"}`}>
                                            <div className="flex items-center gap-1.5 mb-1">
                                                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">WMS ID</span>
                                            </div>
                                            <p className={`text-[13px] font-bold font-mono truncate ${pipeline.latest.wmsTrackingId ? "text-orange-700" : "text-slate-400 font-normal"}`}>
                                                {pipeline.latest.wmsTrackingId || "Pending..."}
                                            </p>
                                        </div>
                                    </div>
                                )}

                                {/* Expandable event log */}
                                {isActive && pipeline.events.length > 0 && (
                                    <div className="mt-5 pt-4 border-t border-slate-100">
                                        <div className="flex items-center justify-between mb-3">
                                            <p className="text-[11px] font-bold uppercase tracking-widest text-slate-500 flex items-center gap-2">
                                                <span className="w-2 h-2 rounded-full bg-slate-300" /> RabbitMQ Message Log
                                            </p>
                                            <span className="text-xs font-bold text-slate-400">{pipeline.events.length} messages</span>
                                        </div>
                                        <div className="space-y-2 max-h-40 overflow-y-auto pr-2">
                                            {pipeline.events.map((ev, i) => (
                                                <div key={i} className="flex items-start gap-3 text-xs bg-slate-50 rounded-lg p-2.5 border border-slate-100">
                                                    <span className="text-slate-400 font-mono font-bold flex-shrink-0 tabular-nums">
                                                        {new Date(ev.timestamp).toLocaleTimeString()}
                                                    </span>
                                                    <span className="text-slate-300">›</span>
                                                    <span className="text-slate-700 font-medium">{ev.description || ev.status}</span>
                                                </div>
                                            ))}
                                        </div>
                                    </div>
                                )}
                            </div>
                        </div>
                    );
                })}
            </div>
        </div>
    );
}
