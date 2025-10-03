import React, { useState } from "react";
import API from "../api";
import { useNavigate, Link } from "react-router-dom";
import "../style/App.css";

const Register = ({ setUser }) => {
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const navigate = useNavigate();

  const handleRegister = async (e) => {
    e.preventDefault();
    try {
      const res = await API.post("/auth/register", { username, email, password });
      const token = res.data?.token || null;
      const userData = {
        username: res.data?.username || username,
        email: res.data?.email || email,
        token,
      };
      localStorage.setItem("user", JSON.stringify(userData));
      setUser(userData);
      navigate("/");
    } catch (err) {
      console.error("Register error:", err);
      alert(err.response?.data?.error || "Registration failed");
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <h2 className="text-center mb-4">Create Account</h2>
        <form onSubmit={handleRegister}>
          <input
            className="form-control mb-3"
            placeholder="Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
          <input
            className="form-control mb-3"
            placeholder="Email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            className="form-control mb-3"
            placeholder="Password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <button className="btn-gradient w-100 mb-3" type="submit">
            Register
          </button>
        </form>

        <div className="text-center">
          <span>Already have an account? </span>
          <Link to="/login" className="register-link">
            Login
          </Link>
        </div>
      </div>
    </div>
  );
};

export default Register;
