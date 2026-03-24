import React, { useState, useEffect } from 'react';
import './NotificationBell.css';

const NotificationBell = ({ userId }) => {
  const [notifications, setNotifications] = useState([]);
  const [showDropdown, setShowDropdown] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:9090';

  // Fetch notifications for the logged-in user
  useEffect(() => {
    if (userId) {
      fetchNotifications();
      // Poll for new notifications every 10 seconds
      const interval = setInterval(fetchNotifications, 10000);
      return () => clearInterval(interval);
    }
  }, [userId]);

  const fetchNotifications = async () => {
    try {
      const response = await fetch(`${apiUrl}/api/notifications/user/${userId}`);
      if (response.ok) {
        const data = await response.json();
        setNotifications(data);
        // Count unread notifications (status === 'SENT')
        const unread = data.filter(n => n.status === 'SENT').length;
        setUnreadCount(unread);
        console.log('Fetched notifications:', data);
        if (data.length > 0) {
          console.log('First notification details:', {
            id: data[0].notificationId,
            subject: data[0].subject,
            message: data[0].message,
            status: data[0].status,
            sentAt: data[0].sentAt,
            template: data[0].template
          });
        }
      }
    } catch (error) {
      console.error('Error fetching notifications:', error);
    }
  };

  const markAsRead = async (notificationId) => {
    try {
      const notification = notifications.find(n => n.notificationId === notificationId);
      if (notification) {
        const response = await fetch(`${apiUrl}/api/notifications/${notificationId}`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            ...notification,
            status: 'READ',
          }),
        });
        if (response.ok) {
          fetchNotifications();
        }
      }
    } catch (error) {
      console.error('Error marking notification as read:', error);
    }
  };

  const deleteNotification = async (notificationId) => {
    try {
      const response = await fetch(`${apiUrl}/api/notifications/${notificationId}`, {
        method: 'DELETE',
      });
      if (response.ok) {
        fetchNotifications();
      }
    } catch (error) {
      console.error('Error deleting notification:', error);
    }
  };

  return (
    <div className="notification-bell-container">
      <div className="notification-bell" onClick={() => setShowDropdown(!showDropdown)}>
        <svg
          width="24"
          height="24"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
        >
          <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
          <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
        </svg>
        {unreadCount > 0 && (
          <span className="notification-badge">{unreadCount}</span>
        )}
      </div>

      {showDropdown && (
        <div className="notification-dropdown">
          <div className="notification-header">
            <h3>Notifications</h3>
            <button
              className="close-btn"
              onClick={() => setShowDropdown(false)}
            >
              ✕
            </button>
          </div>

          <div className="notification-list">
            {notifications.length === 0 ? (
              <div className="empty-notification">
                <p>No notifications yet</p>
              </div>
            ) : (
              notifications.map((notification) => (
                <div
                  key={notification.notificationId}
                  className={`notification-item ${notification.status === 'SENT' ? 'unread' : ''}`}
                >
                  <div className="notification-content">
                    <p className="notification-title">
                      {notification.subject || 'Notification'}
                    </p>
                    <p className="notification-message">
                      {notification.message || notification.template?.subject || 'No message'}
                    </p>
                    <small className="notification-time">
                      {new Date(notification.sentAt).toLocaleDateString()} at{' '}
                      {new Date(notification.sentAt).toLocaleTimeString()}
                    </small>
                  </div>

                  <div className="notification-actions">
                    {notification.status === 'SENT' && (
                      <button
                        className="mark-read-btn"
                        onClick={() => markAsRead(notification.notificationId)}
                        title="Mark as read"
                      >
                        ✓
                      </button>
                    )}
                    <button
                      className="delete-btn"
                      onClick={() => deleteNotification(notification.notificationId)}
                      title="Delete"
                    >
                      🗑
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default NotificationBell;
