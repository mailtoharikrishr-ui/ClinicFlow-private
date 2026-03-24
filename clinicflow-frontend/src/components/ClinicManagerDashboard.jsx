import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { motion, AnimatePresence } from 'framer-motion';
import './ClinicManagerDashboard.css';

const ClinicManagerDashboard = () => {
  const [clinicians, setClinicians] = useState([]);
  const [selectedClinician, setSelectedClinician] = useState(null);
  const [shifts, setShifts] = useState([]);
  const [searchTerm, setSearchTerm] = useState("");
  const [activeTab, setActiveTab] = useState("clinicians");
  const [showShiftModal, setShowShiftModal] = useState(false);
  const [editingShift, setEditingShift] = useState(null);
  const [formData, setFormData] = useState({
    date: '',
    startTime: '',
    endTime: '',
    location: ''
  });

  // Fetch all clinicians from provider table
  const fetchClinicians = async () => {
    try {
      const response = await axios.get('http://localhost:9090/providers');
      // Filter only CLINICIAN and CLINIC_MANAGER roles
      const filteredClinicians = response.data.filter(p => p.status === 'ACTIVE');
      setClinicians(filteredClinicians);
    } catch (err) {
      console.error("Error fetching clinicians:", err);
      alert("Failed to fetch clinicians");
    }
  };

  // Fetch shifts for selected clinician
  const fetchShifts = async (providerId) => {
    try {
      const response = await axios.get(`http://localhost:9090/rostering/shifts/${providerId}`);
      setShifts(response.data);
    } catch (err) {
      console.error("Error fetching shifts:", err);
      alert("Failed to fetch shifts");
    }
  };

  useEffect(() => {
    fetchClinicians();
  }, []);

  const handleSelectClinician = (clinician) => {
    setSelectedClinician(clinician);
    fetchShifts(clinician.providerId);
  };

  const handleOpenShiftModal = (shift = null) => {
    if (shift) {
      setEditingShift(shift);
      setFormData({
        date: shift.date,
        startTime: shift.startTime,
        endTime: shift.endTime,
        location: shift.location
      });
    } else {
      setEditingShift(null);
      setFormData({
        date: '',
        startTime: '',
        endTime: '',
        location: ''
      });
    }
    setShowShiftModal(true);
  };

  const handleCloseShiftModal = () => {
    setShowShiftModal(false);
    setEditingShift(null);
    setFormData({
      date: '',
      startTime: '',
      endTime: '',
      location: ''
    });
  };

  const handleFormChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSaveShift = async (e) => {
    e.preventDefault();

    if (!selectedClinician) {
      alert("Please select a clinician first");
      return;
    }

    if (!formData.date || !formData.startTime || !formData.endTime || !formData.location) {
      alert("Please fill all required fields");
      return;
    }

    try {
      const shiftData = {
        provider: {
          providerId: selectedClinician.providerId
        },
        date: formData.date,
        startTime: formData.startTime,
        endTime: formData.endTime,
        location: formData.location,
        status: "ACTIVE"
      };

      if (editingShift) {
        // Update existing shift (would need an update endpoint)
        shiftData.rosterId = editingShift.rosterId;
      }

      await axios.post('http://localhost:9090/rostering/shifts', shiftData);
      
      alert(editingShift ? "Shift updated successfully" : "Shift created successfully");
      handleCloseShiftModal();
      fetchShifts(selectedClinician.providerId);
    } catch (err) {
      console.error("Error saving shift:", err);
      alert("Failed to save shift: " + (err.response?.data || "Check console"));
    }
  };

  const handleDeleteShift = async (rosterId) => {
    if (!window.confirm("Are you sure you want to delete this shift?")) {
      return;
    }

    try {
      await axios.delete(`http://localhost:9090/rostering/shifts/${rosterId}`);
      alert("Shift deleted successfully");
      if (selectedClinician) {
        fetchShifts(selectedClinician.providerId);
      }
    } catch (err) {
      console.error("Error deleting shift:", err);
      alert("Failed to delete shift");
    }
  };

  const filteredClinicians = clinicians.filter(clinician =>
    clinician.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    clinician.specialty?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="clinic-manager-page-layout">
      
      {/* --- SIDEBAR --- */}
      <aside className="clinic-manager-sidebar">
        <div className="sidebar-brand">SHIFT CONTROL</div>
        <nav className="sidebar-nav">
          <button 
            className={activeTab === 'clinicians' ? 'active' : ''} 
            onClick={() => setActiveTab('clinicians')}
          >
            👥 Clinician Roster
          </button>
          {selectedClinician && (
            <button 
              className={activeTab === 'shifts' ? 'active' : ''} 
              onClick={() => setActiveTab('shifts')}
            >
              📅 Manage Shifts
            </button>
          )}
        </nav>
      </aside>

      <div className="clinic-manager-main-wrapper">
        {/* --- DYNAMIC HEADER --- */}
        <header className="clinic-manager-dashboard-header">
          <div className="header-left">
            <h2 className="gradient-title">
              {activeTab === 'clinicians' && "Clinician Management"}
              {activeTab === 'shifts' && selectedClinician && `Shifts for ${selectedClinician.name}`}
            </h2>
          </div>
          
          {/* Search bar for clinicians */}
          {activeTab === 'clinicians' && (
            <div className="header-right">
              <div className="search-wrapper">
                <span className="search-icon-fixed">🔍</span>
                <input 
                  type="text" 
                  placeholder="Search clinicians..." 
                  className="modern-search-input"
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </div>
            </div>
          )}

          {/* Add Shift button for shifts tab */}
          {activeTab === 'shifts' && selectedClinician && (
            <button className="add-shift-btn" onClick={() => handleOpenShiftModal()}>
              ➕ Add Shift
            </button>
          )}
        </header>

        {/* --- MAIN CONTENT SWITCHER --- */}
        <main className="main-content-area">
          <AnimatePresence mode="wait">
            
            {/* TAB: CLINICIANS */}
            {activeTab === 'clinicians' && (
              <motion.div 
                key="clinicians"
                initial={{ opacity: 0, y: 10 }} 
                animate={{ opacity: 1, y: 0 }} 
                exit={{ opacity: 0, y: -10 }}
              >
                <table className="clinician-table">
                  <thead>
                    <tr>
                      <th>Clinician Details</th>
                      <th>Specialty</th>
                      <th>Qualifications</th>
                      <th>Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredClinicians.length > 0 ? (
                      filteredClinicians.map(clinician => (
                        <tr key={clinician.providerId}>
                          <td>
                            <div className="table-clinician-cell">
                              <div className="mini-avatar">{clinician.name?.charAt(0)}</div>
                              <div>
                                <span className="clinician-table-name">{clinician.name}</span><br/>
                                <small className="clinician-table-info">ID: {clinician.providerId}</small>
                              </div>
                            </div>
                          </td>
                          <td><span className="specialty-tag">{clinician.specialty || 'Not specified'}</span></td>
                          <td><span className="qualifications-text">{clinician.qualifications || 'Not specified'}</span></td>
                          <td><span className="status-badge-active">{clinician.status}</span></td>
                          <td>
                            <button 
                              className="select-btn"
                              onClick={() => {
                                handleSelectClinician(clinician);
                                setActiveTab('shifts');
                              }}
                            >
                              Manage Shifts
                            </button>
                          </td>
                        </tr>
                      ))
                    ) : (
                      <tr>
                        <td colSpan="5" className="no-data">No clinicians found</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </motion.div>
            )}

            {/* TAB: SHIFTS */}
            {activeTab === 'shifts' && selectedClinician && (
              <motion.div 
                key="shifts"
                initial={{ opacity: 0, x: 20 }} 
                animate={{ opacity: 1, x: 0 }}
                exit={{ opacity: 0, x: -20 }}
              >
                <div className="shifts-container">
                  {shifts.length > 0 ? (
                    <table className="shifts-table">
                      <thead>
                        <tr>
                          <th>Date</th>
                          <th>Start Time</th>
                          <th>End Time</th>
                          <th>Location</th>
                          <th>Status</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {shifts.map(shift => (
                          <tr key={shift.rosterId}>
                            <td><span className="date-cell">{new Date(shift.date).toLocaleDateString()}</span></td>
                            <td><span className="time-cell">{shift.startTime}</span></td>
                            <td><span className="time-cell">{shift.endTime}</span></td>
                            <td><span className="location-cell">{shift.location}</span></td>
                            <td><span className="status-badge-shift">{shift.status}</span></td>
                            <td>
                              <div className="action-buttons">
                                <button 
                                  className="edit-btn"
                                  onClick={() => handleOpenShiftModal(shift)}
                                >
                                  ✏️
                                </button>
                                <button 
                                  className="delete-btn"
                                  onClick={() => handleDeleteShift(shift.rosterId)}
                                >
                                  🗑️
                                </button>
                              </div>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  ) : (
                    <div className="no-shifts-message">
                      <p>No shifts assigned yet. Click "Add Shift" to create one.</p>
                    </div>
                  )}
                </div>
              </motion.div>
            )}

          </AnimatePresence>
        </main>
      </div>

      {/* --- SHIFT MODAL --- */}
      {showShiftModal && (
        <div className="modal-overlay" onClick={handleCloseShiftModal}>
          <motion.div 
            className="shift-modal"
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            exit={{ opacity: 0, scale: 0.9 }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="modal-header">
              <h3 className="modal-title">
                {editingShift ? "Edit Shift" : "Add New Shift"}
              </h3>
              <button className="modal-close" onClick={handleCloseShiftModal}>✕</button>
            </div>

            <form className="shift-form" onSubmit={handleSaveShift}>
              <div className="form-group">
                <label htmlFor="date">Date *</label>
                <input
                  type="date"
                  id="date"
                  name="date"
                  value={formData.date}
                  onChange={handleFormChange}
                  required
                  className="form-input"
                />
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label htmlFor="startTime">Start Time *</label>
                  <input
                    type="time"
                    id="startTime"
                    name="startTime"
                    value={formData.startTime}
                    onChange={handleFormChange}
                    required
                    className="form-input"
                  />
                </div>

                <div className="form-group">
                  <label htmlFor="endTime">End Time *</label>
                  <input
                    type="time"
                    id="endTime"
                    name="endTime"
                    value={formData.endTime}
                    onChange={handleFormChange}
                    required
                    className="form-input"
                  />
                </div>
              </div>

              <div className="form-group">
                <label htmlFor="location">Location *</label>
                <input
                  type="text"
                  id="location"
                  name="location"
                  placeholder="e.g., Room 101, Main Clinic"
                  value={formData.location}
                  onChange={handleFormChange}
                  required
                  className="form-input"
                />
              </div>

              <div className="form-actions">
                <button type="button" className="cancel-btn" onClick={handleCloseShiftModal}>
                  Cancel
                </button>
                <button type="submit" className="submit-btn">
                  {editingShift ? "Update Shift" : "Create Shift"}
                </button>
              </div>
            </form>
          </motion.div>
        </div>
      )}
    </div>
  );
};

export default ClinicManagerDashboard;
