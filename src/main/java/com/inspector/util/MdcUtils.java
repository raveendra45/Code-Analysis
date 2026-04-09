package com.inspector.util;

import org.slf4j.MDC;

public class MdcUtils {
    public static final String TRACE_ID = "traceId";
    public static final String USER_ID = "userId";

    public static void setTraceId(String traceId) {
        MDC.put(TRACE_ID, traceId);
    }

    public static void setUserId(String userId) {
        MDC.put(USER_ID, userId);
    }

    public static void clear() {
        MDC.clear();
    }
}
