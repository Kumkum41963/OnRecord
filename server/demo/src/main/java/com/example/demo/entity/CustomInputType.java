package com.example.demo.entity;

// This helps distinguish properly when a percent is being worked on or fixed amount, frontend could send it and we could have done a simple if else check however with this the sanity remains consistent no matter where it goes
public enum CustomInputType {
    PERCENTAGE,
    FIXED
}
