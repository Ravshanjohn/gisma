package com.app.backend.service;

import com.app.backend.util.ApplicationLogger;

/**
 * Demonstrates ABSTRACT CLASSES: common log helpers shared by all service implementations.
 * Template-method pattern — subclasses call log* helpers but do not duplicate log setup.
 */
public abstract class AbstractBaseService {

    protected final ApplicationLogger logger;

    protected AbstractBaseService(Class<?> serviceClass) {
        this.logger = new ApplicationLogger(serviceClass);
    }

    protected void logInfo(String msg)  { logger.info(msg); }
    protected void logWarn(String msg)  { logger.warn(msg); }
    protected void logDebug(String msg) { logger.debug(msg); }
    protected void logError(String msg, Throwable t) { logger.error(msg, t); }
}
