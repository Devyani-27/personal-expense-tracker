import React, { useState } from "react";
import API from "../api";

const AddExpense = ({ refreshExpenses }) => {
  const [category, setCategory] = useState("");
  const [description, setDescription] = useState("");
  const [amount, setAmount] = useState("");
  const user = JSON.parse(localStorage.getItem("user")); // get JWT from localStorage

  const handleAdd = async (e) => {
    e.preventDefault();
    if (!category || !description || !amount) return;

    try {
      await API.post(
        "/expenses",
        { category, description, amount: parseFloat(amount) },
        {
          headers: {
            Authorization: `Bearer ${user?.token}`,
            "Content-Type": "application/json",
          },
        }
      );

      // Clear input fields
      setCategory("");
      setDescription("");
      setAmount("");

      // Refresh dashboard data (expenses + reports + budget)
      if (refreshExpenses) await refreshExpenses(); 
    } catch (err) {
      console.error("Add expense failed:", err);
      alert(err.response?.data?.error || "Failed to add expense");
    }
  };

  return (
    <form onSubmit={handleAdd} className="mb-3">
      <input
        className="form-control mb-2"
        placeholder="Category"
        value={category}
        onChange={(e) => setCategory(e.target.value)}
        required
      />
      <input
        className="form-control mb-2"
        placeholder="Description"
        value={description}
        onChange={(e) => setDescription(e.target.value)}
        required
      />
      <input
        className="form-control mb-2"
        placeholder="Amount"
        type="number"
        step="0.01"
        value={amount}
        onChange={(e) => setAmount(e.target.value)}
        required
      />
      <button className="btn btn-success" type="submit">
        Add Expense
      </button>
    </form>
  );
};

export default AddExpense;
