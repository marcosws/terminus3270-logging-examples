package com.github.marcosws.terminus3270logexamples.loggerimpl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.github.marcosws.terminus3270.logger.TerminusLogger;

public class Log4j2TerminusLogger implements TerminusLogger {
	
	private final Logger logger;

    public Log4j2TerminusLogger(Class<?> sourceClass) {
        this.logger = LogManager.getLogger(sourceClass);
    }

	@Override
	public boolean isDebugEnabled() {
		 return logger.isDebugEnabled();
	}

	@Override
	public void trace(String message, Object... args) {
		logger.trace(message, args);
		
	}

    @Override
    public void debug(String message, Object... args) {
        logger.debug(message, args);
    }

    @Override
    public void info(String message, Object... args) {
        logger.info(message, args);
    }

    @Override
    public void warn(String message, Object... args) {
        logger.warn(message, args);
    }

    @Override
    public void error(String message, Object... args) {
        logger.error(message, args);
    }

    @Override
    public void error(String message, Throwable throwable, Object... args) {
        if (throwable != null && args != null && args.length > 0) {
            logger.error(message, throwable);
        } else if (throwable != null) {
            logger.error(message, throwable);
        } else {
            logger.error(message, args);
        }
    }

}
