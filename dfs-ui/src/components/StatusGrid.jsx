import React from 'react';

export const StatusGrid = ({ requests, limit = 16, onClick }) => {
    const gridItems = [...requests, ...Array(limit - requests.length).fill(null)].slice(0, limit);

    return (
        <div className="grid grid-cols-4 gap-1 w-32 h-32">
            {gridItems.map((req, idx) => {
                let colorClass = "bg-gray-200 cursor-default";
                let title = "No Data";

                if (req) {
                    const isSuccess = req.statusCode >= 200 && req.statusCode < 300;
                    colorClass = isSuccess
                        ? "bg-green-500 shadow-[0_0_8px_rgba(34,197,94,0.6)] cursor-pointer hover:bg-green-600"
                        : "bg-red-500 shadow-[0_0_8px_rgba(239,68,68,0.6)] cursor-pointer hover:bg-red-600";
                    title = `${new Date(req.timestamp + 'Z').toLocaleString()} - Status: ${req.statusCode}`;
                }

                return (
                    <div
                        key={idx}
                        className={`w-full h-full rounded-sm ${colorClass} transition-all duration-300`}
                        title={title}
                        onClick={() => req && onClick(req)}
                    ></div>
                );
            })}
        </div>
    );
};
