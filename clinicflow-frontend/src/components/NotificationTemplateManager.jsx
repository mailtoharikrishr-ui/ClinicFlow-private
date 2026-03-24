import React, { useState, useEffect } from 'react';
import './NotificationTemplateManager.css';

const NotificationTemplateManager = () => {
  const [templates, setTemplates] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [messageType, setMessageType] = useState('');

  const [formData, setFormData] = useState({
    channel: '',
    subject: '',
    bodyTemplate: '',
    variablesJson: '',
    active: true,
  });

  useEffect(() => {
    fetchTemplates();
  }, []);

  const fetchTemplates = async () => {
    try {
      const response = await fetch('http://localhost:9090/api/admin/notification-templates');
      if (response.ok) {
        const data = await response.json();
        setTemplates(data);
      }
    } catch (error) {
      console.error('Error fetching templates:', error);
      setMessageType('error');
      setMessage('Failed to fetch templates');
    }
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const url = editingId
        ? `http://localhost:9090/api/admin/notification-templates/${editingId}`
        : 'http://localhost:9090/api/admin/notification-templates';

      const method = editingId ? 'PUT' : 'POST';

      const response = await fetch(url, {
        method,
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          ...formData,
          variablesJson: formData.variablesJson ? JSON.parse(formData.variablesJson) : null,
        }),
      });

      if (!response.ok) {
        throw new Error('Failed to save template');
      }

      setMessageType('success');
      setMessage(editingId ? 'Template updated successfully!' : 'Template created successfully!');

      setFormData({
        channel: '',
        subject: '',
        bodyTemplate: '',
        variablesJson: '',
        active: true,
      });
      setEditingId(null);
      setShowForm(false);

      fetchTemplates();
      setTimeout(() => setMessage(''), 3000);
    } catch (error) {
      console.error('Error saving template:', error);
      setMessageType('error');
      setMessage('Error saving template. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (template) => {
    setFormData({
      channel: template.channel,
      subject: template.subject,
      bodyTemplate: template.bodyTemplate,
      variablesJson: template.variablesJson ? JSON.stringify(template.variablesJson) : '',
      active: template.active,
    });
    setEditingId(template.templateId);
    setShowForm(true);
  };

  const handleDelete = async (templateId) => {
    if (window.confirm('Are you sure you want to delete this template?')) {
      try {
        const response = await fetch(
          `http://localhost:9090/api/admin/notification-templates/${templateId}`,
          { method: 'DELETE' }
        );

        if (response.ok) {
          setMessageType('success');
          setMessage('Template deleted successfully!');
          fetchTemplates();
          setTimeout(() => setMessage(''), 3000);
        }
      } catch (error) {
        console.error('Error deleting template:', error);
        setMessageType('error');
        setMessage('Error deleting template');
      }
    }
  };

  const handleCancel = () => {
    setShowForm(false);
    setEditingId(null);
    setFormData({
      channel: '',
      subject: '',
      bodyTemplate: '',
      variablesJson: '',
      active: true,
    });
  };

  return (
    <div className="template-manager-container">
      <h2>Notification Template Manager</h2>

      {message && (
        <div className={`alert alert-${messageType}`}>
          {message}
        </div>
      )}

      <button
        className="create-btn"
        onClick={() => setShowForm(!showForm)}
      >
        {showForm ? 'Cancel' : '+ Create New Template'}
      </button>

      {showForm && (
        <form onSubmit={handleSubmit} className="template-form">
          <div className="form-group">
            <label htmlFor="channel">Channel</label>
            <select
              id="channel"
              name="channel"
              value={formData.channel}
              onChange={handleChange}
              required
            >
              <option value="">Select Channel</option>
              <option value="EMAIL">Email</option>
              <option value="SMS">SMS</option>
              <option value="IN_APP">In-App</option>
              <option value="PUSH">Push Notification</option>
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="subject">Subject</label>
            <input
              type="text"
              id="subject"
              name="subject"
              value={formData.subject}
              onChange={handleChange}
              placeholder="e.g., Appointment Confirmation"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="bodyTemplate">Body Template</label>
            <textarea
              id="bodyTemplate"
              name="bodyTemplate"
              value={formData.bodyTemplate}
              onChange={handleChange}
              placeholder="Use {variable} syntax for placeholders&#10;e.g., Hello {patientName}, your appointment is on {appointmentDate}"
              rows="6"
              required
            />
            <small className="hint">Use {'{variableName}'} for dynamic content</small>
          </div>

          <div className="form-group">
            <label htmlFor="variablesJson">Variables (JSON)</label>
            <textarea
              id="variablesJson"
              name="variablesJson"
              value={formData.variablesJson}
              onChange={handleChange}
              placeholder='{"patientName": "string", "appointmentDate": "date", "doctorName": "string"}'
              rows="4"
            />
            <small className="hint">Define all variables used in the template</small>
          </div>

          <div className="form-group checkbox">
            <input
              type="checkbox"
              id="active"
              name="active"
              checked={formData.active}
              onChange={handleChange}
            />
            <label htmlFor="active">Active</label>
          </div>

          <div className="form-actions">
            <button type="submit" className="submit-btn" disabled={loading}>
              {loading ? 'Saving...' : editingId ? 'Update Template' : 'Create Template'}
            </button>
            <button type="button" className="cancel-btn" onClick={handleCancel}>
              Cancel
            </button>
          </div>
        </form>
      )}

      <div className="templates-grid">
        {templates.length === 0 ? (
          <p className="no-templates">No templates created yet</p>
        ) : (
          templates.map(template => (
            <div key={template.templateId} className="template-card">
              <div className="template-header">
                <h3>{template.subject}</h3>
                <span className={`channel-badge channel-${template.channel.toLowerCase()}`}>
                  {template.channel}
                </span>
              </div>

              <div className="template-body">
                <p>{template.bodyTemplate}</p>
              </div>

              <div className="template-footer">
                <span className={`status-badge ${template.active ? 'active' : 'inactive'}`}>
                  {template.active ? 'Active' : 'Inactive'}
                </span>

                <div className="template-actions">
                  <button
                    className="edit-btn"
                    onClick={() => handleEdit(template)}
                    title="Edit template"
                  >
                    Edit
                  </button>
                  <button
                    className="delete-btn"
                    onClick={() => handleDelete(template.templateId)}
                    title="Delete template"
                  >
                    Delete
                  </button>
                </div>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default NotificationTemplateManager;
