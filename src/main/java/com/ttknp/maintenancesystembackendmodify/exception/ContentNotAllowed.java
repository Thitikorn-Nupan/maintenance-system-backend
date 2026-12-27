package com.ttknp.maintenancesystembackendmodify.exception;


public class ContentNotAllowed extends RuntimeException {

    public ContentNotAllowed(Exception exception) {
        super(exception.getMessage(), exception);
    }


}