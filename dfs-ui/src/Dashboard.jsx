import React, { useState, useEffect } from 'react';
import { ToastProvider } from './context/ToastContext';
import { InventoryPanel } from './features/dashboard/InventoryPanel';
import { EnvironmentPanel } from './features/dashboard/EnvironmentPanel';

function DashboardLayout() {
    const [activeTab, setActiveTab] = useState(() => {
        return localStorage.getItem('dfs_dashboard_active_tab') || 'inventory';
    });

    useEffect(() => {
        localStorage.setItem('dfs_dashboard_active_tab', activeTab);
    }, [activeTab]);

    return (
        <div className="min-h-screen bg-gray-100 font-sans text-gray-900">
            <nav className="bg-white shadow-md p-4 mb-6">
                <div className="max-w-7xl mx-auto flex justify-between items-center">
                    <h1 className="text-2xl font-bold text-blue-600">DFS Dashboard</h1>
                    <div className="space-x-4">
                        <button
                            onClick={() => setActiveTab('inventory')}
                            className={`px-4 py-2 rounded-md transition-colors ${activeTab === 'inventory' ? 'bg-blue-600 text-white' : 'bg-gray-200 hover:bg-gray-300'
                                }`}
                        >
                            Inventory Management
                        </button>
                        <button
                            onClick={() => setActiveTab('environment')}
                            className={`px-4 py-2 rounded-md transition-colors ${activeTab === 'environment' ? 'bg-blue-600 text-white' : 'bg-gray-200 hover:bg-gray-300'
                                }`}
                        >
                            Environment Dashboard
                        </button>
                    </div>
                </div>
            </nav>

            <main className="max-w-7xl mx-auto p-4">
                {activeTab === 'inventory' ? <InventoryPanel /> : <EnvironmentPanel />}
            </main>
        </div>
    );
}

export default function Dashboard() {
    return (
        <ToastProvider>
            <DashboardLayout />
        </ToastProvider>
    );
}
