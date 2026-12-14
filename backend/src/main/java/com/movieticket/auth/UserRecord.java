package com.movieticket.auth;

import java.util.UUID;

public record UserRecord(UUID id, String name, String email, String passwordHash) {}
