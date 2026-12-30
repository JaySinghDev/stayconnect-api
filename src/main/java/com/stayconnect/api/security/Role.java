package com.stayconnect.api.security;

public enum Role {

    /** The owner: sees and changes everything. */
    SUPERADMIN,

    /** A hotel manager: sees their own hotel and its customers. */
    ADMIN,

    /** A customer: sees their own details and their hotel. */
    USER
}
