package com.campus.volunteer.common.constants;

public interface ErrorCode {
    int SUCCESS = 200;
    int FAIL = 500;
    int UNAUTHORIZED = 401;
    int FORBIDDEN = 403;
    int NOT_FOUND = 404;
    int PARAM_ERROR = 400;

    interface User {
        int USER_NOT_FOUND = 1001;
        int USER_EXISTS = 1002;
        int PASSWORD_ERROR = 1003;
        int ACCOUNT_DISABLED = 1004;
    }

    interface Activity {
        int ACTIVITY_NOT_FOUND = 2001;
        int ACTIVITY_ENDED = 2002;
        int ACTIVITY_FULL = 2003;
        int ENROLLMENT_EXISTS = 2004;
        int NOT_ENROLLED = 2005;
    }

    interface Attendance {
        int SIGN_IN_TIME_INVALID = 3001;
        int ALREADY_SIGNED_IN = 3002;
        int NOT_SIGN_IN_YET = 3003;
        int ALREADY_SIGNED_OUT = 3004;
        int LOCATION_OUT_OF_RANGE = 3005;
    }
}