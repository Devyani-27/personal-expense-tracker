// src/components/SalaryForm.js
import React, { useState, useEffect } from "react";
import API from "../api";

const SalaryForm = ({ token, salary, setSalary }) => {
  const [salaryInput, setSalaryInput] = useState("");

  // Initialize input if salary already exists
  useEffect(() => {
    if (salary) {
      setSalaryInput(salary);
    }
  }, [salary]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!salaryInput || salaryInput <= 0) return;

    try {
      await API.put(
        "/salary/me",
        { salary: Number(salaryInput) }, // ✅ send JSON body
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setSalary(Number(salaryInput));
    } catch (err) {
      console.error("Failed to set salary:", err);
      alert("Failed to set salary");
    }
  };

  return (
    <div style={{ minWidth: "250px" }}>
      {!salary ? (
        <form className="d-flex" onSubmit={handleSubmit}>
          <input
            type="number"
            step="0.01"
            className="form-control me-2"
            placeholder="Enter salary"
            value={salaryInput}
            onChange={(e) => setSalaryInput(e.target.value)}
            required
          />
          <button type="submit" className="btn btn-primary">
            Save
          </button>
        </form>
      ) : (
        <p><strong>Salary:</strong> ₹{salary.toLocaleString()}</p>
      )}
    </div>
  );
};

export default SalaryForm;
