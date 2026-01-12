import React, { useState, useEffect } from 'react';
import { config } from '../../config';
import { fetchJson } from '../../services/api';
import { DASHBOARD_CONFIG } from '../../dashboardConfig';
import { StatusGrid } from '../../components/StatusGrid';

export function EnvironmentPanel() {
    const [dashboardStats, setDashboardStats] = useState([]);
    const [selectedRequest, setSelectedRequest] = useState(null);

    const fetchDashboardStats = async () => {
        try {
            const rawData = await fetchJson(`${config.apiBaseUrls.audit}/dashboard`);

            // Aggregation Logic
            const aggregatedMap = {};

            rawData.forEach(item => {
                let alias = item.targetUrl;
                let matched = false;

                // Check if URL matches any configured pattern
                for (const conf of DASHBOARD_CONFIG) {
                    try {
                        const regex = new RegExp(conf.pattern);
                        if (regex.test(item.targetUrl)) {
                            alias = conf.alias;
                            matched = true;
                            break;
                        }
                    } catch (e) {
                        console.warn("Invalid regex pattern:", conf.pattern);
                    }
                }

                // Normalize URL if not matched
                if (!matched) {
                    alias = item.targetUrl.replace('http://', '').replace('https://', '');
                }

                if (!aggregatedMap[alias]) {
                    aggregatedMap[alias] = {
                        alias: alias,
                        requests: []
                    };
                }
                // Combine requests
                aggregatedMap[alias].requests = [...aggregatedMap[alias].requests, ...item.requests];
            });

            // Convert map to array and limit to 16
            const processedStats = Object.values(aggregatedMap).map(group => ({
                targetUrl: group.alias,
                requests: group.requests.sort((a, b) => new Date(b.timestamp + 'Z') - new Date(a.timestamp + 'Z')).slice(0, 16)
            }));

            setDashboardStats(processedStats);

        } catch (e) {
            console.error("Failed to fetch dashboard stats", e);
        }
    }

    useEffect(() => {
        fetchDashboardStats();
        const interval = setInterval(() => {
            fetchDashboardStats();
        }, config.pollingInterval);
        return () => clearInterval(interval);
    }, []);

    return (
        <div className="space-y-6">
            <div className="bg-white p-6 rounded-lg shadow-md relative">
                <h2 className="text-xl font-semibold mb-6 flex items-center gap-2">
                    <span className="w-3 h-3 rounded-full bg-blue-500 animate-pulse"></span>
                    Service Health (Last 16 Requests)
                </h2>
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {dashboardStats.length === 0 ? <p className="text-gray-400 italic">No health data available yet...</p> :
                        dashboardStats.map((stat, idx) => (
                            <div key={idx} className="border border-gray-200 rounded-xl p-4 hover:shadow-lg transition-shadow bg-gray-50 flex flex-col items-center">
                                <h3 className="font-bold text-gray-700 text-sm mb-3 truncate w-full text-center" title={stat.targetUrl}>
                                    {stat.targetUrl}
                                </h3>
                                <StatusGrid requests={stat.requests} onClick={setSelectedRequest} />
                                <div className="mt-3 text-xs text-gray-400">
                                    {stat.requests.length} events logged
                                </div>
                            </div>
                        ))}
                </div>

                {/* Request Details Modal */}
                {selectedRequest && (
                    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4" onClick={() => setSelectedRequest(null)}>
                        <div className="bg-white rounded-lg shadow-2xl max-w-lg w-full p-6 animate-fade-in" onClick={e => e.stopPropagation()}>
                            <div className="flex justify-between items-center mb-4 border-b pb-2">
                                <h3 className="text-lg font-bold text-gray-800">Request Details</h3>
                                <button onClick={() => setSelectedRequest(null)} className="text-gray-500 hover:text-gray-700 text-xl font-bold">&times;</button>
                            </div>

                            <div className="space-y-3">
                                <div>
                                    <span className="block text-xs text-gray-500 uppercase font-bold">Timestamp</span>
                                    <span className="text-sm text-gray-800">{new Date(selectedRequest.timestamp + 'Z').toLocaleString()}</span>
                                </div>
                                <div>
                                    <span className="block text-xs text-gray-500 uppercase font-bold">Status Code</span>
                                    <span className={`text-sm font-bold ${selectedRequest.statusCode >= 200 && selectedRequest.statusCode < 300 ? 'text-green-600' : 'text-red-600'}`}>
                                        {selectedRequest.statusCode}
                                    </span>
                                </div>
                                {selectedRequest.errorBody && (
                                    <div>
                                        <span className="block text-xs text-gray-500 uppercase font-bold mb-1">Error Body</span>
                                        <div className="bg-gray-100 p-3 rounded text-xs font-mono text-red-700 overflow-x-auto border border-gray-200">
                                            {selectedRequest.errorBody}
                                        </div>
                                    </div>
                                )}
                            </div>

                            <div className="mt-6 flex justify-end">
                                <button
                                    onClick={() => setSelectedRequest(null)}
                                    className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 transition-colors text-sm"
                                >
                                    Close
                                </button>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}
