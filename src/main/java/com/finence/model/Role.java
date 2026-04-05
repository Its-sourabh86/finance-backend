package com.finence.model;

public enum Role {
    VIEWER,   // Can only view dashboard data
    ANALYST,  // Can view records and access insights
    ADMIN     // Can create, update, delete records and manage users
}
