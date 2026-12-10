package com.nexora.backend.entity;

/**
 * The two kinds of people who use NEXORA.
 * An enum is a fixed list of allowed values, so a typo like "ADMN" is
 * impossible: the compiler would reject it.
 */
public enum Role {
    USER,   // a normal customer
    ADMIN   // the shop owner: will manage products in the admin dashboard
}
