package com.library.common;

public class Constants {
    public static final String READER_NORMAL = "NORMAL";
    public static final String READER_LOST = "LOST";
    public static final String READER_FROZEN = "FROZEN";
    public static final String READER_CANCELLED = "CANCELLED";
    public static final String READER_OWED = "OWED";

    public static final String ROLE_HR = "HR";
    public static final String ROLE_STAFF = "STAFF";
    public static final String ROLE_READER = "READER";

    public static final String SKU_AVAILABLE = "AVAILABLE";
    public static final String SKU_REFERENCE_ONLY = "REFERENCE_ONLY";
    public static final String SKU_BORROWED = "BORROWED";
    public static final String SKU_RESERVED = "RESERVED";
    public static final String SKU_LOST_COMPENSATED = "LOST_COMPENSATED";
    public static final String SKU_DAMAGED_PENDING = "DAMAGED_PENDING";
    public static final String SKU_WITHDRAWN = "WITHDRAWN";

    public static final String BORROW_BORROWED = "BORROWED";
    public static final String BORROW_RETURNED = "RETURNED";
    public static final String BORROW_OVERDUE = "OVERDUE";
    public static final String BORROW_LOST = "LOST";

    public static final String ANNOUNCEMENT_DRAFT = "DRAFT";
    public static final String ANNOUNCEMENT_PUBLISHED = "PUBLISHED";
    public static final String ANNOUNCEMENT_WITHDRAWN = "WITHDRAWN";

    public static final String STAFF_ACTIVE = "ACTIVE";
    public static final String STAFF_DISABLED = "DISABLED";
    public static final String STAFF_CANCELLED = "CANCELLED";

    public static final String RULE_MAX_BORROW_DAYS = "MAX_BORROW_DAYS";
    public static final String RULE_MAX_BORROW_COUNT = "MAX_BORROW_COUNT";
    public static final String RULE_OVERDUE_FINE_PER_DAY = "OVERDUE_FINE_PER_DAY";
    public static final String RULE_MAX_RENEW_COUNT = "MAX_RENEW_COUNT";
    public static final String RULE_DEFAULT_READER_QUOTA = "DEFAULT_READER_QUOTA";
}
