package com.onlinebanking.common.exception;

public class DuplicateResourceException extends BusinessException {
    public DuplicateResourceException(String resourceType, String identifier) {
        super("DUPLICATE_RESOURCE", resourceType + " already exists: " + identifier);
    }
}
