"use client";

import { useEffect, useState, useRef } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { Activity, CheckCircle2, Clock, Truck, MapPin, Search } from "lucide-react";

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

interface TrackingDashboardProps {
    activeOrderId?: string;
}

export default function TrackingDashboard({ activeOrderId }: TrackingDashboardProps) {
    const [events, setEvents] = useState<TrackingEvent[]>([]);
    const [connected, setConnected] = useState(false);
    const [searchId, setSearchId] = useState(activeOrderId || "");
    const stompClientRef = useRef<Client | null>(null);

    // Auto-fill search when a new order is submitted via the form
    useEffect(() => {
        if (activeOrderId) {
            setSearchId(activeOrderId);
        }
    }, [activeOrderId]);

    useEffect(() => {
        // Phase 3 Requirement: Connect to the Spring Boot WebSocket endpoint
        const socket = new SockJS("http://localhost:8088/ws");
        const stompClient = new Client({
            webSocketFactory: () => socket,
            reconnectDelay: 5000,
            onConnect: () => {
                setConnected(true);
                console.log("Connected to ESB WebSocket");

                // Subscribe to the unified tracking exchange
                stompClient.subscribe("/topic/tracking", (message) => {
                    if (message.body) {
                        const newEvent: TrackingEvent = JSON.parse(message.body);
                        console.log("New tracking event:", newEvent);
                        setEvents((prev) => [newEvent, ...prev]);
                    }
                });
            },
            onDisconnect: () => {
                setConnected(false);
                console.log("Disconnected from ESB WebSocket");
            },
            onStompError: (frame) => {
                console.error("Broker reported error: " + frame.headers["message"]);
                console.error("Additional details: " + frame.body);
            },
        });

        stompClient.activate();
        stompClientRef.current = stompClient;

        return () => {
            stompClient.deactivate();
        };
    }, []);

    // Filter events based on search order ID
    const filteredEvents = searchId
        ? events.filter(e => e.orderId.toLowerCase().includes(searchId.toLowerCase()))
        : events;

    // Visual helper to pick icons and colors based on phase
    const getStatusIcon = (status: string) => {
        switch (status) {
            case "PROCESSING": return <Clock className="text-yellow-400" />;
            case "ROUTED": return <MapPin className="text-indigo-400" />;
            case "DISPATCHED": return <Truck className="text-blue-400" />;
            case "DELIVERED": return <CheckCircle2 className="text-green-400" />;
            default: return <Activity className="text-slate-400" />;
        }
    };

    const getStatusColor = (status: string) => {
        switch (status) {
            case "PROCESSING": return "bg-yellow-400/20 border-yellow-400/50";
            case "ROUTED": return "bg-indigo-400/20 border-indigo-400/50";
            case "DISPATCHED": return "bg-blue-400/20 border-blue-400/50";
            case "DELIVERED": return "bg-green-400/20 border-green-400/50";
            default: return "bg-slate-700/50 border-slate-600";
        }
    };

    return (
        <div className="bg-slate-900/50 backdrop-blur-md rounded-2xl border border-slate-700/50 p-6 shadow-2xl h-full flex flex-col">
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-2xl font-semibold text-slate-100 flex items-center gap-2">
                    <Activity className="text-indigo-400" />
                    Live Tracking
                </h2>
                <div className="flex items-center gap-2 text-sm">
                    <div className={`w-2 h-2 rounded-full ${connected ? 'bg-green-500 animate-pulse' : 'bg-red-500'}`} />
                    <span className="text-slate-400">{connected ? 'Live (STOMP connected)' : 'Disconnected'}</span>
                </div>
            </div>

            <div className="relative mb-6">
                <input
                    type="text"
                    value={searchId}
                    onChange={(e) => setSearchId(e.target.value)}
                    placeholder="Filter by Order ID (e.g. ORD-777)"
                    className="w-full bg-slate-800/50 border border-slate-700 rounded-lg pl-10 pr-4 py-2 text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 transition-all placeholder-slate-500"
                />
                <Search className="absolute left-3 top-2.5 text-slate-500" size={18} />
            </div>

            <div className="flex-1 overflow-y-auto pr-2 space-y-4 custom-scrollbar">
                {filteredEvents.length === 0 ? (
                    <div className="h-full flex flex-col items-center justify-center text-slate-500 space-y-4">
                        <Activity size={48} className="opacity-20 animate-pulse" />
                        <p className="text-sm">Waiting for real-time tracking events from the ESB...</p>
                    </div>
                ) : (
                    filteredEvents.map((event, i) => (
                        <div
                            key={`${event.orderId}-${event.timestamp}-${i}`}
                            className={`p-4 rounded-xl border ${getStatusColor(event.status)} transition-all hover:scale-[1.02] cursor-default animate-in slide-in-from-bottom-4 fade-in duration-500`}
                        >
                            <div className="flex justify-between items-start mb-2">
                                <div className="flex items-center gap-2">
                                    {getStatusIcon(event.status)}
                                    <span className="font-bold text-slate-200">{event.orderId}</span>
                                    <span className="px-2 py-0.5 rounded text-xs font-medium bg-slate-950/50 text-slate-300">
                                        {event.status}
                                    </span>
                                </div>
                                <span className="text-xs text-slate-400 font-mono">
                                    {new Date(event.timestamp).toLocaleTimeString()}
                                </span>
                            </div>

                            <p className="text-sm text-slate-300 mb-3">{event.description}</p>

                            {/* Show associated mock-system IDs if they exist in the payload */}
                            {(event.cmsReference || event.rosRouteId || event.wmsTrackingId) && (
                                <div className="flex flex-wrap gap-2 mt-3 pt-3 border-t border-slate-700/50">
                                    {event.cmsReference && (
                                        <span className="text-xs px-2 py-1 rounded bg-indigo-950/40 text-indigo-300 border border-indigo-500/20">
                                            CMS: {event.cmsReference}
                                        </span>
                                    )}
                                    {event.rosRouteId && (
                                        <span className="text-xs px-2 py-1 rounded bg-teal-950/40 text-teal-300 border border-teal-500/20">
                                            ROS: {event.rosRouteId}
                                        </span>
                                    )}
                                    {event.wmsTrackingId && (
                                        <span className="text-xs px-2 py-1 rounded bg-fuchsia-950/40 text-fuchsia-300 border border-fuchsia-500/20">
                                            WMS: {event.wmsTrackingId}
                                        </span>
                                    )}
                                </div>
                            )}
                        </div>
                    ))
                )}
            </div>
        </div>
    );
}
