import React, { useEffect, useState } from 'react';
import axios from 'axios';
import './AdminPanel.css';

const PendingRequests = () => {
  const [requests, setRequests] = useState([]);

  const fetchRequests = async () => {
    try {
      const res = await axios.get('http://localhost:9090/admin/pending');
      setRequests(res.data);
    } catch (err) { console.error(err); }
  };

  useEffect(() => { fetchRequests(); }, []);

  const handleAction = async (id, action) => {
    try {
      await axios.put(`http://localhost:9090/admin/${action}/${id}`);
      fetchRequests();
    } catch (err) { alert("Action failed"); }
  };

  return (
    <div className="admin-page-layout">
      <nav className="admin-internal-nav">
        <h2>Staff Registration Queue</h2>
        <div className="nav-actions">
           <span className="status-badge status-pending">{requests.length} Pending</span>
        </div>
      </nav>

      <div className="main-content-area">
        <table className="user-table">
          <thead>
            <tr>
              <th>Applicant</th>
              <th>Role</th>
              <th>Phone</th>
              <th>Decision</th>
            </tr>
          </thead>
          <tbody>
            {requests.length > 0 ? requests.map(user => (
              <tr key={user.userId}>
                <td><strong>{user.name}</strong><br/><small>{user.email}</small></td>
                <td><span className="role-tag">{user.role}</span></td>
                <td>{user.phone || 'N/A'}</td>
                <td>
                  <div style={{display:'flex', gap:'10px'}}>
                    <button className="btn-toggle activate" onClick={() => handleAction(user.userId, 'approve')}>Approve</button>
                    <button className="btn-toggle deactivate" onClick={() => handleAction(user.userId, 'reject')}>Reject</button>
                  </div>
                </td>
              </tr>
            )) : (
              <tr><td colSpan="4" style={{textAlign:'center', padding:'50px'}}>All requests handled! You can close this tab.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default PendingRequests;