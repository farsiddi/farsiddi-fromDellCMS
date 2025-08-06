import React, { useState, useEffect } from 'react';
import './App.css';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import LoginService from './Services/LoginService';
import Routing from './components/Routing';

function App() {
  const [logStatus, setLogStatus] = useState(false);

  useEffect(() => {
    const storedLogStatus = localStorage.getItem('logStatus');
    if (storedLogStatus) {
      setLogStatus(JSON.parse(storedLogStatus));
    }
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const userName = e.target.elements.userName.value;
    const password = e.target.elements.password.value;
    const success = await LoginService.validateUser(userName, password);
    setLogStatus(success);
    localStorage.setItem('logStatus', JSON.stringify(success));
  };

  const handleLogout = () => {
    setLogStatus(false);
    localStorage.removeItem('logStatus');
  };

  const renderLoginPage = () => (
    <div className="container login-container">
      <h1 className="text-center">TekGain</h1>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="userName">User Name:</label>
          <input type="text" className="form-control form-control-sm" id="userName" />
        </div>
        <div className="form-group">
          <label htmlFor="password">Password:</label>
          <input type="password" className="form-control form-control-sm" id="password" />
        </div>
        <button type="submit" className="btn btn-primary">
          Login
        </button>
      </form>
    </div>
  );

  const renderInitialPage = () => (
    <Router>
      <nav className="navbar navbar-expand-lg navbar-dark bg-dark">
        <Link to="/" className="navbar-brand">
          TekGain
        </Link>
        <button
          className="navbar-toggler"
          type="button"
          data-toggle="collapse"
          data-target="#navbarNav"
          aria-controls="navbarNav"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon"></span>
        </button>
        <div className="collapse navbar-collapse justify-content-end" id="navbarNav">
          <ul className="navbar-nav">
            <li className="nav-item">
              <Link to="/course" className="nav-link">
                Course
              </Link>
            </li>
            <li className="nav-item">
              <Link to="/associate" className="nav-link">
                Associate
              </Link>
            </li>
            <li className="nav-item">
              <Link to="/admission" className="nav-link">
                Admission
              </Link>
            </li>
            {logStatus && (
              <li className="nav-item">
                <button className="btn btn-danger" onClick={handleLogout}>
                  Logout
                </button>
              </li>
            )}
          </ul>
        </div>
      </nav>
      <Routes>
        <Route path="/*" element={<Routing />} />
      </Routes>
      <footer className="footer">
        <div className="container text-center">
          <span className="text-muted">© 2023 TekGain. All rights reserved.</span>
        </div>
      </footer>
    </Router>
  );

  return <div>{logStatus ? renderInitialPage() : renderLoginPage()}</div>;
}

export default App;
