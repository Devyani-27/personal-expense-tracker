// src/components/BudgetUpdates.js
import React, { useEffect, useState } from "react";
import SockJS from "sockjs-client";
import { over } from "stompjs";

const BudgetUpdates = ({ username }) => {
  const [updates, setUpdates] = useState({ usage: 0, forecast: 0 });

  useEffect(() => {
    if (!username) return;

    const socket = new SockJS("http://localhost:8080/ws");
    const stompClient = over(socket);

    stompClient.connect({}, () => {
      stompClient.subscribe(`/topic/budget-updates/${username}`, (msg) => {
        if (msg.body) {
          setUpdates(JSON.parse(msg.body));
        }
      });
    });

    // Cleanup on unmount
    return () => {
      if (stompClient.connected) {
        stompClient.disconnect();
      }
    };
  }, [username]);

  return (
    <div className="p-4 bg-white shadow-md rounded">
      <h3 className="font-bold">Budget Updates</h3>
      <p>Current usage: {updates.usage.toFixed(2)}%</p>
      <p>Forecast risk: {updates.forecast.toFixed(2)}%</p>
    </div>
  );
};

export default BudgetUpdates;
