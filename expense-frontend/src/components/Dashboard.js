import React, { useEffect, useState, useCallback } from "react";
import API from "../api";
import AddExpense from "./AddExpense";
import { Bar, Pie } from "react-chartjs-2";
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, ArcElement, Tooltip, Legend } from "chart.js";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import "../style/App.css";

ChartJS.register(CategoryScale, LinearScale, BarElement, ArcElement, Tooltip, Legend);

const Dashboard = ({ user }) => {
  const [salary, setSalary] = useState(null);
  const [salaryInput, setSalaryInput] = useState("");
  const [expenses, setExpenses] = useState([]);
  const [monthlyReport, setMonthlyReport] = useState({});
  const [categoryReport, setCategoryReport] = useState({});
  const [budgetUsage, setBudgetUsage] = useState(0);
  const [budgetForecast, setBudgetForecast] = useState(0);
  const [loading, setLoading] = useState(true);
  const [wsConnected, setWsConnected] = useState(false);

  // --- Fetch functions ---
  const fetchSalary = useCallback(async () => {
    try {
      const res = await API.get("/salary/me");
      if (res.data) {
        setSalary(res.data);
        setSalaryInput(res.data);
      }
    } catch (err) {
      console.error("Error fetching salary:", err.response?.data || err.message);
    }
  }, []);

  const fetchExpenses = useCallback(async () => {
    try {
      const res = await API.get("/expenses");
      setExpenses(res.data);
    } catch (err) {
      console.error("Error fetching expenses:", err.response?.data || err.message);
    }
  }, []);

  const fetchReports = useCallback(async () => {
    try {
      const [monthly, category] = await Promise.all([
        API.get("/reports/monthly"),
        API.get("/reports/category"),
      ]);
      setMonthlyReport(monthly.data);
      setCategoryReport(category.data);
    } catch (err) {
      console.error("Error fetching reports:", err.response?.data || err.message);
    }
  }, []);

  const fetchBudget = useCallback(async () => {
    try {
      const res = await API.get("/budget/current");
      setBudgetUsage(res.data.usage);
      setBudgetForecast(res.data.forecast);
    } catch (err) {
      console.error("Error fetching budget:", err.response?.data || err.message);
    }
  }, []);

  // --- Submit salary ---
  const handleSalarySubmit = async (e) => {
    e.preventDefault();
    if (!salaryInput || salaryInput <= 0) return;
    try {
      await API.put("/salary/me", { salary: Number(salaryInput) });
      setSalary(Number(salaryInput));
    } catch (err) {
      console.error("Error updating salary:", err.response?.data || err.message);
      alert("Failed to set salary");
    }
  };

  // --- WebSocket for live budget updates ---
  useEffect(() => {
    if (!salary || !user?.token) return;

    const socket = new SockJS("http://localhost:8080/ws");
    const stompClient = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      connectHeaders: { authorization: `Bearer ${user.token}` },
    });

    stompClient.onConnect = () => {
      setWsConnected(true);
      stompClient.subscribe(`/topic/budget-updates/${user.username}`, (msg) => {
        if (msg.body) {
          const data = JSON.parse(msg.body);
          setBudgetUsage(data.usage);
          setBudgetForecast(data.forecast);
        }
      });
    };

    stompClient.onWebSocketClose = () => setWsConnected(false);
    stompClient.activate();

    return () => {
      if (stompClient.connected) stompClient.deactivate();
    };
  }, [salary, user.username, user.token]);

  // --- Load all dashboard data ---
  useEffect(() => {
    const loadData = async () => {
      setLoading(true);
      await fetchSalary();
      await Promise.all([fetchExpenses(), fetchReports(), fetchBudget()]);
      setLoading(false);
    };
    loadData();
  }, [fetchSalary, fetchExpenses, fetchReports, fetchBudget]);

  // --- Logout ---
  const handleLogout = () => {
    localStorage.removeItem("user");
    window.location.reload();
  };

  // --- Generate chart colors ---
  const generateColors = (count) =>
    Array.from({ length: count }, (_, i) => `hsl(${(i * 360) / count},70%,60%)`);

  return (
    <div className="dashboard-page">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h2>Welcome, {user.username}</h2>
        <button className="btn-dashboard" onClick={handleLogout}>Logout</button>
      </div>

      {/* Salary and AddExpense */}
      <div className="dashboard-row">
        <div className="dashboard-col">
          <div className="dashboard-card">
            <h5>Monthly Salary</h5>
            {!salary ? (
              <form onSubmit={handleSalarySubmit} className="d-flex gap-2">
                <input
                  type="number"
                  step="0.01"
                  className="form-control"
                  placeholder="Enter salary"
                  value={salaryInput}
                  onChange={(e) => setSalaryInput(e.target.value)}
                  required
                />
                <button type="submit" className="btn-dashboard">Save</button>
              </form>
            ) : (
              <div>
                <p><strong>Total:</strong> ₹{salary.toLocaleString()}</p>
                <p><strong>Used:</strong> {budgetUsage.toFixed(2)}%</p>
                <p><strong>Remaining:</strong> ₹{(salary - (budgetUsage / 100) * salary).toLocaleString()}</p>
                <p><strong>Forecast:</strong> <span style={{ color: budgetForecast > 100 ? "red" : "black" }}>{budgetForecast.toFixed(2)}%</span></p>
                {!wsConnected && <p className="text-muted">(Waiting for live updates...)</p>}
              </div>
            )}
          </div>
        </div>

        <div className="dashboard-col">
          <div className="dashboard-card">
            <h5>Add Expense</h5>
            <AddExpense refreshExpenses={async () => { await fetchExpenses(); await fetchReports(); await fetchBudget(); }} />
          </div>
        </div>
      </div>

      {/* Expenses Table */}
      <h4 className="mt-4">All Expenses</h4>
      {loading ? <p>Loading expenses...</p> : (
        <table className="dashboard-table">
          <thead>
            <tr><th>Category</th><th>Description</th><th>Amount</th><th>Date</th></tr>
          </thead>
          <tbody>
            {expenses.map((e) => (
              <tr key={e.id}>
                <td>{e.category}</td>
                <td>{e.description}</td>
                <td>₹{Number(e.amount).toLocaleString()}</td>
                <td>{e.date}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {/* Charts */}
      <div className="dashboard-row mt-5">
        <div className="dashboard-col">
          <div className="dashboard-chart-card">
            <h5>Monthly Report</h5>
            {loading ? <p>Loading chart...</p> :
              <Bar data={{
                labels: Object.keys(monthlyReport),
                datasets: [{ label: "Amount", data: Object.values(monthlyReport), backgroundColor: "rgba(75,192,192,0.6)" }]
              }} />}
          </div>
        </div>

        <div className="dashboard-col">
          <div className="dashboard-chart-card">
            <h5>Category Report</h5>
            {loading ? <p>Loading chart...</p> :
              <Pie data={{
                labels: Object.keys(categoryReport),
                datasets: [{ label: "Amount", data: Object.values(categoryReport), backgroundColor: generateColors(Object.keys(categoryReport).length) }]
              }} />}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
