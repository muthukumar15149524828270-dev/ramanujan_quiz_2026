import React from 'react';
import { Navigate } from 'react-router-dom';
import { getAdminToken } from '../api/client';

export default function ProtectedAdminRoute({ children }) {
  const token = getAdminToken();
  if (!token) {
    return <Navigate to="/admin/login" replace />;
  }
  return children;
}
