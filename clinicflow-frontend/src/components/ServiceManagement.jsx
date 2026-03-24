import React, { useEffect, useState } from 'react';
import axios from 'axios';
import './AdminPanel.css';

const ServiceManagement = () => {
  const [services, setServices] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [editId, setEditId] = useState(null);
  const [newService, setNewService] = useState({ name: "", durationMinutes: 15, preparationTime: 5, category: "General" });

  const fetchServices = async () => {
    const res = await axios.get('http://localhost:9090/admin/services/all');
    setServices(res.data);
  };

  useEffect(() => { fetchServices(); }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (isEditing) {
      await axios.put(`http://localhost:9090/admin/services/update/${editId}`, newService);
    } else {
      await axios.post('http://localhost:9090/admin/services/add', newService);
    }
    closeModal();
    fetchServices();
  };

  const handleDelete = async (id) => {
    if (window.confirm("Delete this service?")) {
      await axios.delete(`http://localhost:9090/admin/services/delete/${id}`);
      fetchServices();
    }
  };

  const toggleStatus = async (id) => {
    await axios.put(`http://localhost:9090/admin/services/toggle/${id}`);
    fetchServices();
  };

  const openEditModal = (s) => {
    setIsEditing(true); setEditId(s.serviceId); setNewService(s); setShowModal(true);
  };

  const closeModal = () => { setShowModal(false); setIsEditing(false); setEditId(null); };

  return (
    <div className="admin-page-layout">
      <header className="admin-dashboard-header">
        <h2 className="gradient-title">Service Catalog ({services.length})</h2>
        <button className="admin-command-btn" onClick={() => { setIsEditing(false); setShowModal(true); }}>+ Add Service</button>
      </header>

      <div className="main-content-area">
        <table className="user-table">
          <thead>
            <tr><th>Name</th><th>Category</th><th>Duration</th><th>PrepTime</th><th>Status</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {services.map(s => (
              <tr key={s.serviceId}>
                <td><strong>{s.name}</strong></td>
                <td><span className="role-tag">{s.category}</span></td>
                <td>{s.durationMinutes}m</td>
                <td>{s.preparationTime} min</td>
                <td><span className={`status-badge status-${s.status.toLowerCase()}`}>{s.status}</span></td>
                <td>
                  <div className="action-group">
                    <button className="status-btn" onClick={() => toggleStatus(s.serviceId)}>Toggle</button>
                    <button className="icon-btn edit-btn" onClick={() => openEditModal(s)}>✏️</button>
                    <button className="icon-btn delete-btn" onClick={() => handleDelete(s.serviceId)}>🗑️</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal-overlay">
          <div className="details-modal">
            <h2>{isEditing ? "Edit Service" : "New Service"}</h2>
            <form onSubmit={handleSubmit}>
              <div className="detail-item-group">
                <label>Service Name</label>
                <input type="text" value={newService.name} required onChange={e => setNewService({...newService, name: e.target.value})} />
              </div>
              <div className="modal-flex-row">
                <div className="detail-item-group"><label>Duration</label><input type="number" value={newService.durationMinutes} onChange={e => setNewService({...newService, durationMinutes: e.target.value})} /></div>
                <div className="detail-item-group"><label>Prep</label><input type="number" value={newService.preparationTime} onChange={e => setNewService({...newService, preparationTime: e.target.value})} /></div>
              </div>
              <div className="modal-actions">
                <button type="submit" className="btn-save">Save</button>
                <button type="button" className="btn-cancel" onClick={closeModal}>Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
export default ServiceManagement;