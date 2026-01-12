import React from 'react';

export const Toast = ({ message, type, onClose }) => {
    const bgColors = {
        success: 'bg-green-600',
        error: 'bg-red-600',
        info: 'bg-blue-600',
        warning: 'bg-yellow-600'
    };

    return (
        <div className={`${bgColors[type] || bgColors.info} text-white px-4 py-3 rounded shadow-lg flex items-center justify-between min-w-[300px] animate-fade-in`}>
            <span>{message}</span>
            <button onClick={onClose} className="ml-4 text-white hover:text-gray-200 font-bold">
                &times;
            </button>
        </div>
    );
};
