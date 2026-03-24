import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { motion, AnimatePresence } from 'framer-motion';
import './AdminPanel.css';

// Import sub-components
import BookingRules from './BookingRules';
import NotificationTemplateManager from './NotificationTemplateManager';
import ServiceManagement from './ServiceManagement'; // Added this

const AdminDashboard = () => {
  const [allUsers, setAllUsers] = useState([]);
  const [selectedUser, setSelectedUser] = useState(null);
  const [searchTerm, setSearchTerm] = useState("");
  const [activeTab, setActiveTab] = useState("users");

  const fetchData = async () => {
    try {
      const response = await axios.get('http://localhost:9090/admin/users/all');
      setAllUsers(response.data);
    } catch (err) {
      console.error("Fetch error:", err);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleStatusChange = async (userId, action) => {
    if (!action) return;
    if (action === 'reject' && !window.confirm("Banish this user?")) return;
    try {
      const endpoint = action === 'activate' ? 'approve' : 
                       action === 'deactivate' ? 'toggle-status' : 'reject';
      await axios.put(`http://localhost:9090/admin/${endpoint}/${userId}`);
      fetchData();
    } catch (err) {
      alert("Action failed: " + (err.response?.data || "Check Connection"));
    }
  };

  const filteredUsers = allUsers?.filter(user => 
    user.name?.toLowerCase().includes(searchTerm.toLowerCase()) || 
    user.email?.toLowerCase().includes(searchTerm.toLowerCase())
  ) || [];

  return (
    <div className="admin-page-layout">
      
      {/* --- SIDEBAR --- */}
      <aside className="admin-sidebar">
        <div className="sidebar-brand">COMMAND CENTER</div>
        <nav className="sidebar-nav">
          <button 
            className={activeTab === 'users' ? 'active' : ''} 
            onClick={() => setActiveTab('users')}
          >
            👥 User Directory
          </button>
          <button 
            className={activeTab === 'services' ? 'active' : ''} 
            onClick={() => setActiveTab('services')}
          >
            🏥 Service Catalog
          </button>
          <button 
            className={activeTab === 'rules' ? 'active' : ''} 
            onClick={() => setActiveTab('rules')}
          >
            ⚙️ Booking Policies
          </button>
          <button 
            className={activeTab === 'notifications' ? 'active' : ''} 
            onClick={() => setActiveTab('notifications')}
          >
            ✉️ Message Templates
          </button>
        </nav>
      </aside>

      <div className="admin-main-wrapper">
        {/* --- DYNAMIC HEADER --- */}
        <header className="admin-dashboard-header">
          <div className="header-left">
            <h2 className="gradient-title">
                {activeTab === 'users' && "User Management"}
                {activeTab === 'services' && "Service Management"}
                {activeTab === 'rules' && "Global Booking Rules"}
                {activeTab === 'notifications' && "Communication Center"}
            </h2>
          </div>
          
          {/* Search bar specifically for the user list */}
          {activeTab === 'users' && (
            <div className="header-right">
              <div className="search-wrapper">
                <span className="search-icon-fixed">🔍</span>
                <input 
                  type="text" 
                  placeholder="Search database..." 
                  className="modern-search-input"
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </div>
            </div>
          )}
        </header>

        {/* --- MAIN CONTENT SWITCHER --- */}
        <main className="main-content-area">
          <AnimatePresence mode="wait">
            
            {/* TAB: USERS */}
            {activeTab === 'users' && (
              <motion.div 
                key="users"
                initial={{ opacity: 0, y: 10 }} 
                animate={{ opacity: 1, y: 0 }} 
                exit={{ opacity: 0, y: -10 }}
              >
                <table className="user-table">
                  <thead>
                    <tr>
                      <th>User Details</th>
                      <th>Role</th>
                      <th>Status</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredUsers.map(user => (
                      <tr key={user.userId}>
                        <td>
                          <div className="table-user-cell">
                            <div className="mini-avatar">{user.name?.charAt(0)}</div>
                            <div>
                                <span className="user-table-name" onClick={() => setSelectedUser(user)}>{user.name}</span><br/>
                                <small className="user-table-email">{user.email}</small>
                            </div>
                          </div>
                        </td>
                        <td><span className="role-tag">{user.role}</span></td>
                        <td><span className={`status-badge status-${user.status?.toLowerCase()}`}>{user.status}</span></td>
                        <td>
                          {user.role !== 'ADMIN' ? (
                            <select 
                                className="status-select-dropdown" 
                                value="" 
                                onChange={(e) => handleStatusChange(user.userId, e.target.value)}
                            >
                              <option value="" disabled>Action...</option>
                              <option value="activate">✅ Activate</option>
                              <option value="deactivate">🚫 Deactivate</option>
                              <option value="reject">❌ Banish</option>
                            </select>
                          ) : <span className="protected-text">Immutable</span>}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </motion.div>
            )}

            {/* TAB: SERVICE CATALOG */}
            {activeTab === 'services' && (
              <motion.div 
                key="services"
                initial={{ opacity: 0, x: 20 }} 
                animate={{ opacity: 1, x: 0 }}
                exit={{ opacity: 0, x: -20 }}
              >
                <ServiceManagement />
              </motion.div>
            )}

            {/* TAB: BOOKING RULES */}
            {activeTab === 'rules' && (
              <motion.div 
                key="rules"
                initial={{ opacity: 0, x: 20 }} 
                animate={{ opacity: 1, x: 0 }}
                exit={{ opacity: 0, x: -20 }}
              >
                <BookingRules />
              </motion.div>
            )}

            {/* TAB: NOTIFICATION MANAGER */}
            {activeTab === 'notifications' && (
              <motion.div 
                key="notifications"
                initial={{ opacity: 0, x: 20 }} 
                animate={{ opacity: 1, x: 0 }}
                exit={{ opacity: 0, x: -20 }}
              >
                <NotificationTemplateManager />
              </motion.div>
            )}

          </AnimatePresence>
        </main>
      </div>

      {/* Profile Detail Modal Logic goes here */}
    </div>
  );
};

export default AdminDashboard;