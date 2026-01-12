import React, { useState, useEffect } from 'react';
import { config } from '../../config';
import { fetchJson } from '../../services/api';
import { useToast } from '../../context/ToastContext';

export function InventoryPanel() {
    const [stats, setStats] = useState([]);
    const [retrievedRecords, setRetrievedRecords] = useState({});
    const { addToast } = useToast();

    const fetchStats = async () => {
        try {
            const data = await fetchJson(config.apiBaseUrls.inventory);
            setStats(data);
        } catch (e) {
            console.error("Failed to fetch inventory", e);
            // Optional: addToast("Failed to update inventory", "error"); 
            // Commented out to avoid spamming toast on polling errors
        }
    };

    useEffect(() => {
        fetchStats();
        const interval = setInterval(fetchStats, config.pollingInterval);
        return () => clearInterval(interval);
    }, []);

    const handleGetRecord = async (category) => {
        const url = category === 'CHQ_SAV_CIF' ? config.apiBaseUrls.chqSavRecord : config.apiBaseUrls.ccRecord;
        try {
            const data = await fetchJson(url);
            setRetrievedRecords(prev => ({ ...prev, [category]: data }));
            fetchStats(); // Refresh stats immediately
            addToast(`Successfully consumed ${category} record`, "success");
        } catch (e) {
            console.error("Failed to retrieve record", e);
            setRetrievedRecords(prev => ({
                ...prev,
                [category]: { error: `Failed to retrieve ${category} record` }
            }));
            addToast(`Failed to consume ${category} record`, "error");
        }
    };

    return (
        <div className="space-y-6">
            <div className="bg-white p-6 rounded-lg shadow-md">
                <h2 className="text-xl font-semibold mb-4 border-b pb-2">Data Inventory</h2>
                <div className="space-y-4">
                    {stats.map(stat => (
                        <div key={stat.category} className="border rounded-lg p-4 bg-gray-50">
                            <div className="flex items-center justify-between mb-2">
                                <div>
                                    <h3 className="font-bold text-lg">{stat.category}</h3>
                                    <div className="text-sm text-gray-500">
                                        Threshold: <span className="font-mono">{stat.threshold}</span> |
                                        Actual: <span className={`font-mono font-bold ${stat.status === 'LOW' ? 'text-red-500' : 'text-green-500'}`}>{stat.currentCount}</span>
                                    </div>
                                </div>
                                <button
                                    onClick={() => handleGetRecord(stat.category)}
                                    className="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded shadow transition"
                                >
                                    Consume Record
                                </button>
                            </div>

                            {retrievedRecords[stat.category] && (
                                <div className="mt-4 bg-gray-900 rounded p-4 overflow-x-auto">
                                    <div className="flex justify-between items-center mb-2">
                                        <span className="text-xs text-gray-400 uppercase tracking-wider">Retrieved Record</span>
                                        <button
                                            onClick={() => setRetrievedRecords(prev => {
                                                const newState = { ...prev };
                                                delete newState[stat.category];
                                                return newState;
                                            })}
                                            className="text-gray-400 hover:text-white text-xs"
                                        >
                                            Dismiss
                                        </button>
                                    </div>
                                    <pre className="text-sm font-mono text-green-400">
                                        {JSON.stringify(retrievedRecords[stat.category], null, 2)}
                                    </pre>
                                </div>
                            )}
                        </div>
                    ))}
                    {stats.length === 0 && <p className="text-gray-500">Loading stats...</p>}
                </div>
            </div>
        </div>
    );
}
